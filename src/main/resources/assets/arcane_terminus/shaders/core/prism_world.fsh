#version 150

uniform sampler2D PrismAtlas;
in vec4 vertexColor;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 pixel = textureLod(PrismAtlas, texCoord, 0.0) * vertexColor;
    if (pixel.a < 0.1) discard;
    fragColor = vec4(pixel.rgb, 1.0);
}
