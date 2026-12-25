#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    float light = clamp(1.0 - length(texCoord0), 0.0, 1.0) * vertexColor.a;
    fragColor = vec4(vertexColor.rgb * light, light) * ColorModulator;
}
