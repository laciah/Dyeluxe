#ifndef DYELUXE_CASE_ROLL_GLSL
#define DYELUXE_CASE_ROLL_GLSL

#include <minecraft:globals.glsl>

const vec2 DESIGN_SIZE = vec2(1920.0, 1080.0);
const float LENS_RADIUS = 360.0;
const float STRIP_HALF_WIDTH = 718.0;
const float STRIP_BRIGHTNESS = 0.735;
const float BLUR_GROWS_OVER = 250.0;
const float THINNEST = 0.002;
const float HALF_PIXEL = 0.5;

const int FADE_STEPS = 6;
const float FADE_STEP_EDGES[FADE_STEPS + 1] = float[](0.0, 18.0, 46.0, 70.0, 84.0, 110.0, 138.0);
const float FADE_STEP_OPACITY[FADE_STEPS] = float[](0.18, 0.27, 0.18, 0.14, 0.16, 0.07);

float pixelsPerUnit() {
    return min(ScreenSize.x / DESIGN_SIZE.x, ScreenSize.y / DESIGN_SIZE.y);
}

float climb(float distance, float start, float end) {
    return clamp((distance - start) / (end - start), 0.0, 1.0);
}

float fadeAtStripEnd(float distance) {
    float opacity = 0.0;
    for (int index = 0; index < FADE_STEPS; index++) {
        opacity += FADE_STEP_OPACITY[index] * climb(distance, FADE_STEP_EDGES[index], FADE_STEP_EDGES[index + 1]);
    }
    return opacity;
}

vec2 fromLensMiddle(float openness) {
    vec2 fromMiddle = gl_FragCoord.xy - floor(ScreenSize * 0.5);
    fromMiddle.y /= max(openness, THINNEST);
    return fromMiddle;
}

float blurHere(float openness) {
    float outsideLens = length(fromLensMiddle(openness)) / pixelsPerUnit() - LENS_RADIUS;
    return smoothstep(0.0, BLUR_GROWS_OVER, outsideLens);
}

float shownHere(float openness) {
    float scale = pixelsPerUnit();
    vec2 fromCentre = fromLensMiddle(openness);
    float insideLens = clamp(LENS_RADIUS * scale - length(fromCentre) + HALF_PIXEL, 0.0, 1.0);
#ifdef OUTSIDE_LENS
    return (1.0 - insideLens) * fadeAtStripEnd(STRIP_HALF_WIDTH - abs(fromCentre.x) / scale);
#else
    return insideLens;
#endif
}

#endif
