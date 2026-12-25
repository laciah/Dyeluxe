#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const vec2 TOP = vec2(0.0, -16.0);
const vec2 BOTTOM_RIGHT = vec2(16.0, 16.0);
const vec2 BOTTOM_LEFT = vec2(-16.0, 16.0);

void main() {
    show(vec4(dye.rgb, 1.0) * coveredByTriangle(TOP, BOTTOM_RIGHT, BOTTOM_LEFT));
}
