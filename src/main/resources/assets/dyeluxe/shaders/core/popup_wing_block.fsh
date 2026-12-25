#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float SLANT_START = 18.0;
const float SLANT = 0.38;
const float TOP = -48.0;
const float BOTTOM = 49.0;
const float WIDTH = 160.0;
const float FADE_START = 40.0;
const float FADE_END = 115.0;
const float HALF_FADED = 0.6;
const float DARKNESS = 0.25;

vec2 onSlant(float down) {
    return vec2(SLANT_START - SLANT * down, down);
}

void main() {
    vec2 across = vec2(WIDTH, 0.0);
    float coverage = coveredByQuad(onSlant(TOP), onSlant(TOP) + across, onSlant(BOTTOM) + across, onSlant(BOTTOM));
    vec3 dark = mix(dye.rgb, BLACK, DARKNESS);
    float faded = progress(place.x - SLANT_START, FADE_START, FADE_END);
    show(paint(vec4(0.0), fade(vec4(dark, 1.0), vec4(dark, HALF_FADED), vec4(dark, 0.0), 0.5, faded), coverage));
}
