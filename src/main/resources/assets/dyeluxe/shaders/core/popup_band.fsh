#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float SOFT_EDGE = 0.1875;
const float SOFT_SIDE = 0.6;

void main() {
    vec2 fromEdge = 1.0 - abs(place);
    float opacity = progress(fromEdge.x, 0.0, SOFT_SIDE) * progress(fromEdge.y, 0.0, SOFT_EDGE);
    show(vec4(BLACK, opacity));
}
