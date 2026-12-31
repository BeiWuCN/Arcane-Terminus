#version 150

uniform sampler2D SceneDepth;
uniform mat4 InverseViewProjection;
uniform vec4 Volume;
uniform float Phase;
uniform float BaseRadius;
in vec2 texCoord;
out vec4 fragColor;

vec3 positionAt(vec2 uv, float depth) {
    vec4 p = InverseViewProjection * vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    return p.xyz / p.w;
}

vec3 tangent(vec3 center, vec2 stepUV) {
    vec2 a = texCoord - stepUV;
    vec2 b = texCoord + stepUV;
    vec3 left = center - positionAt(a, texture(SceneDepth, a).r);
    vec3 right = positionAt(b, texture(SceneDepth, b).r) - center;
    return dot(left, left) < dot(right, right) ? left : right;
}

void main() {
    float depth = texture(SceneDepth, texCoord).r;
    vec3 surface = positionAt(texCoord, depth);
    vec3 offset = (surface - Volume.xyz) / Volume.w;
    float r = length(offset);
    vec3 ray = normalize(surface);
    float along = dot(offset, ray);
    float impact = length(offset - along * ray) * BaseRadius;
    vec3 tint = cos(Phase + vec3(0.0, -2.094395, 2.094395));
    float halo = 1.0 - smoothstep(0.30, 1.56, impact);
    vec3 glow = (0.78 + 0.22 * tint) * (0.16 * halo * halo) * smoothstep(-0.18, 0.18, along * BaseRadius);

    // At normal size the block face pass also tests intervening blocks.
    if (Volume.w > BaseRadius && depth < 1.0 && r < 1.0 && r * BaseRadius > 0.375) {
        // Use the nearest surface on each axis at stairs, fences and cutout edges.
        vec2 pixel = 1.0 / vec2(textureSize(SceneDepth, 0));
        vec3 dx = tangent(surface, vec2(pixel.x, 0.0));
        vec3 dy = tangent(surface, vec2(0.0, pixel.y));
        vec3 normal = cross(dx, dy);
        float incidence = sqrt(max(0.0, dot(normal / max(length(normal), 1e-10), -offset / r)));
        float footprint = max(0.0001, length(surface) * max(pixel.x, pixel.y));
        incidence *= 1.0 - smoothstep(5.0, 14.0, max(length(dx), length(dy)) / footprint);
        float falloff = 1.0 - smoothstep(0.28, 1.0, r);
        vec3 color = vec3(0.55) + 0.45 * cos(Phase - r * 4.05 + vec3(0.0, -2.094395, 2.094395));
        glow += color * (0.30 * falloff * incidence);
    }
    fragColor = vec4(glow, 0.0);
}
