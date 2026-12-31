#version 150

uniform sampler2D SceneDepth;
uniform sampler2D Ejecta;
uniform mat4 InverseViewProjection;
uniform vec4 Volume;
uniform float Phase;
in vec2 texCoord;
out vec4 fragColor;

vec3 localPosition(float depth) {
    vec4 p = InverseViewProjection * vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    return (p.xyz / p.w - Volume.xyz) / Volume.w;
}

vec2 layer(vec2 uv, float slice, float row) {
    vec2 tile = vec2(mod(slice, 4.0), floor(slice * 0.25) + row);
    vec4 gas = texture(Ejecta, (tile + uv) / vec2(4.0, 8.0));
    return vec2(gas.a, gas.g * gas.a);
}

vec2 density(vec3 p, float row) {
    // Interpolate inside each 48x48 slice, never across its neighbours in the atlas.
    vec2 uv = clamp(p.xy * 0.5 + 0.5, 0.5 / 48.0, 47.5 / 48.0);
    float z = clamp(p.z * 8.0 + 7.5, 0.0, 15.0);
    return mix(layer(uv, floor(z), row), layer(uv, ceil(z), row), fract(z));
}

void main() {
    vec3 start = localPosition(0.0);
    vec3 delta = localPosition(texture(SceneDepth, texCoord).r) - start;
    vec3 ray = normalize(delta);
    float closest = -dot(start, ray);
    vec3 impact = start + ray * closest;
    float chord = 1.0 - dot(impact, impact);
    if (chord <= 0.0) discard;
    float enter = max(0.0, closest - sqrt(chord));
    float leave = min(length(delta), closest + sqrt(chord));
    if (leave <= enter) discard;

    float age = smoothstep(0.0, 1.0, Phase);
    float opacity = smoothstep(0.0, 0.10, Phase) * (1.0 - smoothstep(0.38, 0.96, Phase));
    float turn = 0.09 + 0.30 * age;
    mat2 roll = mat2(cos(turn), sin(turn), -sin(turn), cos(turn));
    vec3 ember = mix(vec3(0.65, 0.045, 0.12), vec3(0.31, 0.06, 0.32), age);
    vec3 fire = mix(vec3(1.0, 0.32, 0.035), vec3(0.89, 0.08, 0.20), age);
    vec3 hot = mix(vec3(1.0, 0.90, 0.47), vec3(1.0, 0.49, 0.13), age);
    float stepSize = (leave - enter) / 24.0;
    vec4 cloud = vec4(0.0);
    for (int i = 0; i < 24; ++i) {
        vec3 p = start + ray * (enter + (float(i) + 0.5) * stepSize);
        p = mix(p, (floor(p * 20.0) + 0.5) / 20.0, 0.64);
        p.xy = roll * p.xy;
        p.yz = roll * p.yz;
        float radius = length(p);
        float cavity = smoothstep(0.18 + 0.38 * age, 0.42 + 0.25 * age, radius);
        if (cavity <= 0.0) continue;

        vec3 n = p / radius;
        float axis = dot(n, vec3(0.83, -0.44, 0.34));
        float ridge = n.y * n.y - n.z * n.z;
        float speed = 0.94 + 0.19 * axis * axis + 0.12 * ridge;
        vec3 q = p / speed;
        q.xz += q.zx * vec2(-1.0, 1.0) * (0.54 * radius - 0.50 * age);
        vec2 gas = mix(density(vec3(q.x, -q.y, q.z), 0.0), density(q.xzy, 4.0), 0.36);
        float fold = sin(6.0 * n.x + 4.0 * n.z - 5.0 * radius + 1.8 * age);
        float shell = gas.x * (0.85 + 0.32 * fold);
        float heat = gas.y + 0.11 * shell + 0.23 * (0.60 - radius);
        vec3 color = mix(ember, fire, smoothstep(0.03, 0.27, heat));
        color = mix(color, hot, smoothstep(0.26, 0.51, heat));
        float alpha = min(0.88, shell * smoothstep(0.03, 0.25, shell) * 10.0 * stepSize);
        alpha *= opacity * cavity * (1.0 - smoothstep(0.87, 1.0, radius));
        cloud += (1.0 - cloud.a) * vec4(color * alpha, alpha);
        if (cloud.a > 0.98) break;
    }
    fragColor = cloud;
}
