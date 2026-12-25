#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float LENGTH = 550.0;
const float HALF_ANGLE = 0.13;
const float MIDDLE_AT = 0.4;
const float START_OPACITY = 0.34;
const float MIDDLE_OPACITY = 0.14;

void main() {
    vec2 upperSide = vec2(sin(HALF_ANGLE), cos(HALF_ANGLE));
    vec2 lowerSide = vec2(sin(HALF_ANGLE), -cos(HALF_ANGLE));
    float coverage = min(covered(dot(place, upperSide), upperSide), covered(dot(place, lowerSide), lowerSide));
    vec4 beam = fade(vec4(paleDye(), START_OPACITY), vec4(lightDye(), MIDDLE_OPACITY), vec4(lightDye(), 0.0),
        MIDDLE_AT, length(place) / LENGTH);
    show(paint(vec4(0.0), beam, coverage));
}
