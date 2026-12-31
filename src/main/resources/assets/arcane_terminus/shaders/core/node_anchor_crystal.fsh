#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;
out vec4 fragColor;

void main() {
    vec4 material = texture(Sampler0, texCoord0);
    if (material.a < 0.1) {
        discard;
    }

    // Crystal texels in the 32x32 atlas: a 3x2 strip on each arm side and a 3x3 cap.
    vec2 pixel = floor(texCoord0 * 32.0);
    bool side = pixel.x >= 16.0 && pixel.x < 19.0 && pixel.y >= 16.0 && pixel.y < 18.0;
    bool cap = pixel.x >= 19.0 && pixel.x < 22.0 && pixel.y >= 16.0 && pixel.y < 19.0;

    // The entity vertex shader darkens RGB by one factor; red lets us cancel it.
    float diffuse = vertexColor.r;
    vec3 lit = material.rgb * diffuse;
    lit = mix(overlayColor.rgb, lit, overlayColor.a) * lightMapColor.rgb;

    if (side || cap) {
        float phase = vertexColor.g / max(diffuse, 0.001);
        // Like the infinity ingot, but keep the crystal coloured most of the cycle.
        float shimmer = pow(0.5 - 0.5 * cos(6.2831853 * phase), 3.0);
        float grey = dot(material.rgb, vec3(0.299, 0.587, 0.114));
        vec3 crystal = mix(material.rgb, vec3(0.72 + 0.28 * grey), shimmer * 0.6);
        vec3 shaded = crystal * mix(diffuse, 1.0, 0.55) * lightMapColor.rgb;
        lit = mix(shaded, crystal, vertexColor.a);
    }

    fragColor = linear_fog(vec4(lit, material.a) * ColorModulator,
            vertexDistance, FogStart, FogEnd, FogColor);
}
