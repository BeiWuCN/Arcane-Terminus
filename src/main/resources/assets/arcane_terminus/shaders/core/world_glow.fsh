#version 150

uniform sampler2D GlowTexture;
uniform int MatrixMaterial;
uniform float PrismTime;
in vec2 texCoord;
in vec4 vertexColor;
out vec4 fragColor;

vec4 prism(vec2 p, float t) {
    float r = length(p);
    if (r >= 1.0) discard;
    vec2 n = p / max(r, 0.001);
    float a = 0.42 * t + 0.32 * sin(t * 0.67);
    vec2 axis = vec2(cos(a), sin(a));
    float x = dot(n, axis);
    float y = dot(n, vec2(-axis.y, axis.x));
    float split = x * y * 2.0;
    float drift = 0.045 * sin(1.31 * t + y) + 0.065 * split;
    vec3 cool = mix(vec3(0.31, 0.34, 1.0), vec3(0.29, 0.92, 1.0), smoothstep(-0.2, 0.9, y));
    vec3 warm = mix(vec3(1.0, 0.16, 0.56), vec3(1.0, 0.57, 0.32), smoothstep(0.25, 1.0, -y));
    float offset = x + drift + 0.24 * (r - 0.50);
    vec3 hue = mix(cool, warm, smoothstep(-0.65, 0.65, offset));
    hue = mix(hue, vec3(0.69, 0.35, 1.0), 0.58 * (1.0 - smoothstep(0.0, 0.48, abs(offset))));
    float haze = 1.0 - smoothstep(0.26, 0.86 + drift, r);
    float band = r + 0.05 * split + 0.027 * sin(t + 5.0 * x);
    float rim = 1.0 - smoothstep(0.0, 0.095, abs(band - 0.50));
    float angle = r > 0.001 ? atan(y, x) : 0.0;
    float spread = 9.0 * angle + 0.92 * sin(3.0 * angle + 0.73 * t) + 0.52 * sin(5.0 * angle - t);
    // Each group of three shares a clock, with peaks a third of a cycle apart.
    float slot = mod(floor(spread / 6.2831853 + 0.5), 9.0);
    float group = floor(slot / 3.0);
    float clock = (1.42 + 0.31 * group) * t + 2.45 * group + 0.61 * sin(0.79 * t + group);
    float pulse = smoothstep(-0.26, 0.94, cos(clock + slot * 2.0943951));
    float glint = pow(0.5 + 0.5 * cos(spread), 5.0) * pulse;
    float reach = 0.72 + 0.21 * pulse + 0.6 * drift;
    float light = rim * (0.23 + 0.18 * x) + glint * (1.0 - smoothstep(0.46, reach, r));
    float core = 1.0 - smoothstep(0.16, 0.53, r);
    vec3 colour = mix(hue, vec3(1.0, 0.9, 1.0), clamp(0.72 * core + 0.46 * light, 0.0, 1.0));
    return vec4(colour, min(0.92, 0.48 * haze + 0.37 * core + 0.62 * light));
}

void main() {
    if (MatrixMaterial == 2) {
        fragColor = prism(texCoord, PrismTime) * vertexColor;
        return;
    }
    fragColor = texture(GlowTexture, texCoord) * vertexColor;
    if (MatrixMaterial != 0) {
        // The glow model uses the lower half of the same 64x64 cube atlas.
        if (fragColor.a <= 0.25) {
            fragColor = texture(GlowTexture, texCoord - vec2(0.0, 0.5));
            if (fragColor.a <= 0.25) discard;
            fragColor.rgb *= 0.62;
        }
        fragColor.a = 1.0;
    } else if (fragColor.a <= 0.001) {
        discard;
    }
}
