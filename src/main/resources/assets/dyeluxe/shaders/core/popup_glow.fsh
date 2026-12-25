#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

void main() {
    show(vec4(paleDye(), 1.0) * max(0.0, 1.0 - length(place)));
}
