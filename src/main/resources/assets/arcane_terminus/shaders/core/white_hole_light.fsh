#version 150

in vec3 lightOffset;
flat in float planeDistance;
uniform float Phase;
uniform float Radius;
out vec4 fragColor;

void main() {
    float distanceToLight = length(lightOffset);
    float r = distanceToLight / Radius;
    float falloff = 1.0 - smoothstep(0.28, 1.0, r);
    float incidence = sqrt(planeDistance / max(distanceToLight, 0.001));
    vec3 color = vec3(0.55) + 0.45 * cos(Phase - r * 4.05 + vec3(0.0, -2.094395, 2.094395));
    fragColor = vec4(color * (0.30 * falloff * incidence), 0.0);
}
