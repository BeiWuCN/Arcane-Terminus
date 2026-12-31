#version 150
uniform sampler2D SceneColor;
uniform sampler2D SceneDepth;
uniform vec4 Lens;
uniform vec3 Depth;
uniform float Strength;
in vec2 texCoord;
out vec4 fragColor;

float background(vec2 uv) {
    float z = texture(SceneDepth, uv).r * 2.0 - 1.0;
    float distance = Depth.y / min(z + Depth.x, -0.000001);
    return smoothstep(-0.36, 0.06, (distance - Lens.w) / Depth.z);
}

void main() {
    vec2 offset = (gl_FragCoord.xy - Lens.xy) / Lens.z;
    float r = length(offset);
    if (r >= 1.0 || r <= 0.30) discard;

    // Keep the radial mapping monotone so the sky cannot fold back across the horizon.
    float t = (r - 0.30) / 0.70;
    float profile = 16.0 * t * t * (1.0 - t) * (1.0 - t);
    float bend = min(Strength, 0.125) * profile;
    vec2 pixels = vec2(textureSize(SceneColor, 0));
    vec2 shift = (offset / r) * (Lens.z * bend);
    vec2 available = mix(pixels - gl_FragCoord.xy, gl_FragCoord.xy, step(vec2(0.0), shift));
    vec2 border = available / (abs(shift) + vec2(1.0));
    float visibility = background(texCoord) * smoothstep(0.0, 1.5, min(border.x, border.y));
    if (visibility <= 0.0) discard;

    // Warp the coordinates once. Crossfading two views doubles distant silhouettes.
    vec2 source = texCoord - shift * visibility / pixels;
    if (background(source) <= 0.0) discard;
    fragColor = texture(SceneColor, source);
}
