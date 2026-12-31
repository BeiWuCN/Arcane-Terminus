#version 150
uniform sampler2D SceneColor;
uniform sampler2D SceneDepth;
uniform sampler2D Orbits;
uniform sampler2D CameraOrbit;
uniform sampler2D ColorField;
uniform mat4 InverseProjection;
uniform mat4 InverseView;
uniform mat4 ViewProjection;
uniform vec3 CameraOffset;
uniform vec3 OpticalOrigin;
uniform vec2 OrbitSize;
uniform vec2 ImpactLog;
uniform float Time;
uniform float DiskRadius;
uniform float SchwarzschildRadius;
uniform float ObserverRadius;
uniform float InfluenceRadius;
uniform float CloseFade;
uniform int RenderMode;
in vec2 texCoord;
out vec4 fragColor;
const float PI = 3.141592653589793;
const float PHI_MAX = 12.56637061435917;
const float CRITICAL = 2.598076211353316;

vec3 toLinear(vec3 c) {
    return mix(c / 12.92, pow((c + 0.055) / 1.055, vec3(2.4)), step(vec3(0.04045), c));
}
vec3 toSrgb(vec3 c) {
    c = max(c, vec3(0.0));
    return mix(c * 12.92, 1.055 * pow(c, vec3(1.0 / 2.4)) - 0.055, step(vec3(0.0031308), c));
}
vec3 compressLight(vec3 c) {
    c *= 0.9;
    return c / (1.0 + max(c.r, max(c.g, c.b)));
}
vec4 orbitAt(float column, float phi) {
    float y = (clamp(phi / PHI_MAX, 0.0, 1.0) * (OrbitSize.y - 1.0) + 0.5) / OrbitSize.y;
    return texture(Orbits, vec2(column, y));
}
void unchanged(vec3 original) {
    fragColor = RenderMode == 0 ? vec4(original, 1.0) : vec4(0.0);
}

void main() {
    vec2 uv = texCoord;
    vec2 ndc = uv * 2.0 - 1.0;
    vec3 original = texture(SceneColor, uv).rgb;
    vec4 viewRay = InverseProjection * vec4(ndc, 1.0, 1.0);
    vec3 ray = normalize((InverseView * vec4(viewRay.xyz / viewRay.w - OpticalOrigin, 0.0)).xyz);
    vec3 ro = CameraOffset + (InverseView * vec4(OpticalOrigin, 1.0)).xyz;
    vec3 er = normalize(ro);
    float inward = -dot(ray, er);
    float impactWorld = length(ro - dot(ro, ray) * ray);
    if (inward <= 0.0 || impactWorld >= InfluenceRadius) { unchanged(original); return; }
    float lensWeight = (1.0 - smoothstep(DiskRadius * 1.2, InfluenceRadius, impactWorld)) * CloseFade;
    float distanceToHole = length(ro);
    float depth = texture(SceneDepth, uv).r;
    float sceneT = 10000.0;
    bool nearbySurface = false;
    if (depth < 0.999999) {
        vec4 vp = InverseProjection * vec4(ndc, depth * 2.0 - 1.0, 1.0);
        vec3 wp = CameraOffset + (InverseView * vec4(vp.xyz / vp.w, 1.0)).xyz;
        sceneT = length(wp - ro);
        if (dot(wp, er) > SchwarzschildRadius * 0.25) { unchanged(original); return; }
        nearbySurface = length(wp) < InfluenceRadius * 1.2;
    }
    vec3 tangent = ray + inward * er;
    float sinAlpha = length(tangent);
    vec3 et = sinAlpha > 0.00001 ? tangent / sinAlpha : normalize(cross(er, vec3(0.23, 0.91, 0.17)));
    float b = ObserverRadius * sinAlpha / sqrt(1.0 - 1.0 / ObserverRadius);
    float x = clamp((log(max(b, 0.025)) - ImpactLog.x) / ImpactLog.y, 0.0, 1.0);
    float column = (x * (OrbitSize.x - 1.0) + 0.5) / OrbitSize.x;
    float startPhi = texture(CameraOrbit, vec2(column, 0.5)).r;
    float endPhi = orbitAt(column, 0.0).b;
    bool captured = b < CRITICAL;
    vec3 exitDirection = normalize(cos(endPhi - startPhi) * er + sin(endPhi - startPhi) * et);
    vec4 projected = ViewProjection * vec4(exitDirection, 0.0);
    vec2 bentUv = projected.xy / max(abs(projected.w), 0.00001) * sign(projected.w) * 0.5 + 0.5;
    float margin = min(min(bentUv.x, bentUv.y), min(1.0 - bentUv.x, 1.0 - bentUv.y));
    float available = smoothstep(0.0, 0.035, margin) * step(0.0, projected.w);
    // A direction-only reprojection is valid for the distant world, not the
    // enclosing jar. Reject nearby source pixels instead of echoing its frame.
    float bentDepth = texture(SceneDepth, clamp(bentUv, vec2(0.001), vec2(0.999))).r;
    if (bentDepth < 0.999999) {
        vec4 sourceView = InverseProjection * vec4(bentUv * 2.0 - 1.0, bentDepth * 2.0 - 1.0, 1.0);
        vec3 sourceWorld = CameraOffset + (InverseView * vec4(sourceView.xyz / sourceView.w, 1.0)).xyz;
        if (length(sourceWorld) < InfluenceRadius * 1.2 || dot(sourceWorld, er) > SchwarzschildRadius * 0.25) available = 0.0;
    }
    vec3 sampled = texture(SceneColor, clamp(bentUv, vec2(0.001), vec2(0.999))).rgb;
    vec3 background = captured ? vec3(0.0) : mix(original, sampled, available);
    if (nearbySurface && !captured) background = original;

    float first = atan(-er.y, et.y);
    if (first <= 0.00001) first += PI;
    vec3 light = vec3(0.0);
    float transmission = 1.0;
    for (int k = 0; k < 4; k++) {
        float relativePhi = first + float(k) * PI;
        float phi = startPhi + relativePhi;
        if (phi >= endPhi || phi >= PHI_MAX) break;
        float u = orbitAt(column, phi).r;
        if (u <= 0.0 || u >= 1.0) continue;
        float radius = SchwarzschildRadius / u;
        vec3 hit = radius * (cos(relativePhi) * er + sin(relativePhi) * et);
        if (sceneT < distanceToHole - DiskRadius * 0.20 && distance(ro, hit) > sceneT) continue;
        float inner = 3.0 * SchwarzschildRadius;
        float aa = max(fwidth(radius) * 1.2, SchwarzschildRadius * 0.02);
        float mask = smoothstep(inner - aa, inner + aa, radius) * (1.0 - smoothstep(DiskRadius - aa, DiskRadius + aa, radius));
        if (mask < 0.001) continue;
        vec3 p = hit / SchwarzschildRadius;
        vec3 q = vec3(cos(0.1) * p.x + sin(0.1) * p.z, p.y, -sin(0.1) * p.x + cos(0.1) * p.z);
        float theta = atan(q.z, q.x);
        float r = radius / SchwarzschildRadius;
        float field = sin(q.x * 1.8 + sin(q.z * 1.4 - Time * 0.7)) * 0.65 + sin(q.z * 3.1 + q.x * 2.3 + Time) * 0.35;
        float phase = theta * 3.0 - log(max(r, 1.0)) * 7.0 - Time * 1.2 + field * 1.3;
        float filtering = exp(-0.5 * pow(fwidth(phase), 2.0));
        float filaments = 0.5 + 0.5 * sin(phase) * filtering;
        float advection = Time * 0.12 + 0.22 * sin(Time * 0.20 + log(r) * 1.3);
        vec2 position = q.xz / (DiskRadius / SchwarzschildRadius);
        vec2 advected = mat2(cos(advection), -sin(advection), sin(advection), cos(advection)) * position;
        vec2 warp = 0.065 * vec2(sin(advected.y * 3.5 + Time * 0.13), sin(advected.x * 3.8 - Time * 0.11));
        vec2 colorUv = clamp(vec2(0.5) + advected * 0.43 + warp, vec2(0.03125), vec2(0.96875));
        // NativeImage uploads top row at V=0; Three.js flips the source PNG.
        vec3 color = toLinear(texture(ColorField, vec2(colorUv.x, 1.0 - colorUv.y)).rgb);
        float momentum = -b * cross(er, et).y;
        float omega = inversesqrt(2.0 * r * r * r);
        float shift = sqrt(max(0.01, 1.0 - 1.5 / r)) / (sqrt(1.0 - 1.0 / ObserverRadius) * max(0.25, 1.0 - omega * momentum));
        float beaming = clamp(shift * shift * shift, 0.35, 1.7);
        float profile = pow(inner / radius, 0.65);
        float alpha = mask * (0.68 + 0.22 * filaments);
        vec3 emission = color * (1.0 + 0.8 * filaments) * profile * beaming * 2.0;
        light += transmission * emission * alpha;
        transmission *= 1.0 - alpha;
    }
    if (RenderMode == 1) { fragColor = vec4(compressLight(light) * CloseFade, 1.0); return; }
    vec3 lit = compressLight(light);
    vec3 result = 1.0 - (1.0 - toLinear(background) * transmission) * (1.0 - lit);
    fragColor = vec4(mix(original, toSrgb(result), lensWeight), 1.0);
}
