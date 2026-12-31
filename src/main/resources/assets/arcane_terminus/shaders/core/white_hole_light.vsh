#version 150

in vec3 Position;
in vec2 UV0;
uniform mat4 LightTransform;

out vec3 lightOffset;
flat out float planeDistance;

void main() {
    gl_Position = LightTransform * vec4(Position, 1.0);
    lightOffset = Position;
    planeDistance = UV0.x;
}
