#version 150

in vec3 Position;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 viewRay;
out float vertexDistance;

void main() {
    bool offscreen = UV0.x < 2.0;
    gl_Position = offscreen ? vec4(Position, 1.0) : ProjMat * ModelViewMat * vec4(Position, 1.0);
    vec2 uv = offscreen ? UV0 : (UV0 - vec2(2.25, 0.25)) * 2.0;
    viewRay = vec3((uv - vec2(0.5)) * 1.2, -1.0);
    vertexDistance = 0.0;
}
