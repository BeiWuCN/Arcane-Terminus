#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec4 film = texture(Sampler0, texCoord0);
    if (film.a <= 0.0) {
        discard;
    }

    // Use the existing film for both the rim and the reflection.
    float luminance = dot(film.rgb, vec3(0.2126, 0.7152, 0.0722));
    vec2 offset = texCoord0 - 0.5;
    float rim = smoothstep(0.60, 0.94, length(offset) * 2.0);
    float reflection = smoothstep(0.73, 0.95, luminance);
    float alpha = min(1.0, film.a * vertexColor.a * ColorModulator.a
            * (0.79 + 0.82 * rim + 0.38 * reflection));
    float band = dot(offset, vec2(0.60, 0.40)) + 0.14 * (film.b - film.r);
    vec3 pearlPink = vec3(0.98, 0.72, 0.84);
    vec3 lilac = vec3(0.82, 0.67, 0.96);
    vec3 mistBlue = vec3(0.70, 0.85, 0.98);
    vec3 palette = mix(pearlPink, lilac, smoothstep(-0.34, 0.04, band));
    palette = mix(palette, mistBlue, smoothstep(-0.04, 0.34, band));
    vec3 color = palette * mix(0.83 + 0.17 * luminance, 1.0, rim);
    color = mix(color, vec3(1.0, 0.96, 0.98), reflection);
    float light = max(vertexColor.r, max(vertexColor.g, vertexColor.b));
    light = mix(light, 1.0, max(0.80 * rim, reflection));
    fragColor = linear_fog(vec4(color * light * ColorModulator.rgb, alpha),
            vertexDistance, FogStart, FogEnd, FogColor);
}
