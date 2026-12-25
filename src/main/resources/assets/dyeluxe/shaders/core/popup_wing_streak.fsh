#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float SLANT_START = 18.0;
const float SLANT = 0.38;
const float START = 21.8;
const float LENGTH = 380.0;
const float TOP = -31.0;
const float BOTTOM = 12.0;
const float TIP_TOP = -12.0;
const float TIP_BOTTOM = -9.0;
const float OPACITY = 0.95;
const float HALF_FADED = 0.55;
const float PALE_AT = 0.25;
const float LIGHT_AT = 0.6;
const float SHINE_LENGTH = 266.0;
const float SHINE_OPACITY = 0.9;
const float SHINE_BOTTOM = -26.0;
const float SHINE_TIP_TOP = -19.0;
const float SHINE_TIP_BOTTOM = -17.0;

vec2 onSlant(float down) {
    return vec2(SLANT_START - SLANT * down, down);
}

void main() {
    float along = progress(place.x, START, START + LENGTH);
    vec4 streak = mix(vec4(WHITE, OPACITY), vec4(paleDye(), OPACITY), progress(along, 0.0, PALE_AT));
    streak = mix(streak, vec4(lightDye(), HALF_FADED), progress(along, PALE_AT, LIGHT_AT));
    streak = mix(streak, vec4(lightDye(), 0.0), progress(along, LIGHT_AT, 1.0));
    vec4 picture = paint(vec4(0.0), streak, coveredByQuad(onSlant(TOP),
        vec2(START + LENGTH, TIP_TOP), vec2(START + LENGTH, TIP_BOTTOM), onSlant(BOTTOM)));

    float shine = SHINE_OPACITY * (1.0 - progress(place.x, START, START + SHINE_LENGTH));
    show(paint(picture, WHITE, shine * coveredByQuad(onSlant(TOP),
        vec2(START + SHINE_LENGTH, SHINE_TIP_TOP), vec2(START + SHINE_LENGTH, SHINE_TIP_BOTTOM), onSlant(SHINE_BOTTOM))));
}
