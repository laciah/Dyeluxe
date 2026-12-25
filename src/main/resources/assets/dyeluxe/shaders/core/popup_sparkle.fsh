#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float CORE = 2.0;
const float HALF_BEAM = 1.0;

float box(vec2 halfSize) {
    vec2 inside = halfSize - abs(place);
    return covered(inside.x) * covered(inside.y);
}

void main() {
    float beam = details.x;
    float star = max(box(vec2(CORE)), max(box(vec2(beam, HALF_BEAM)), box(vec2(HALF_BEAM, beam))));
    show(vec4(dye.rgb, 1.0) * star);
}
