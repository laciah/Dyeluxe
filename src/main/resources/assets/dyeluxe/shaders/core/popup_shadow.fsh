#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const vec2 TOP_LEFT = vec2(-98.0, -92.0);
const vec2 TOP_RIGHT = vec2(96.0, -74.0);
const vec2 BOTTOM_RIGHT = vec2(85.0, 70.0);
const vec2 BOTTOM_LEFT = vec2(-89.0, 90.0);
const float SIZE_BEHIND_CARD = 1.03;
const float DARKNESS = 0.5;
const float SOFTNESS = 14.5;
const float BELL_CURVE = 0.63662;

float shadeBesideLine(vec2 from, vec2 to) {
    vec2 way = normalize(to - from);
    float inside = dot(place - SIZE_BEHIND_CARD * from, vec2(-way.y, way.x)) / SOFTNESS;
    return 0.5 + 0.5 * sign(inside) * sqrt(1.0 - exp(-BELL_CURVE * inside * inside));
}

void main() {
    float topAndBottom = shadeBesideLine(TOP_LEFT, TOP_RIGHT) + shadeBesideLine(BOTTOM_RIGHT, BOTTOM_LEFT) - 1.0;
    float sides = shadeBesideLine(TOP_RIGHT, BOTTOM_RIGHT) + shadeBesideLine(BOTTOM_LEFT, TOP_LEFT) - 1.0;
    show(vec4(BLACK, DARKNESS * max(0.0, topAndBottom) * max(0.0, sides)));
}
