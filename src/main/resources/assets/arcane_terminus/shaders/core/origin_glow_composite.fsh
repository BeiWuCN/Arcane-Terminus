#version 150
uniform sampler2D Source;
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec3 color = max(texture(Source, texCoord).rgb, vec3(0.0));
    fragColor = vec4(pow(color, vec3(1.0 / 2.2)) * 0.28, 1.0);
}
