#ifndef DYELUXE_POPUP_GLSL
#define DYELUXE_POPUP_GLSL

#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec2 place;
layout(location = 1) in vec4 dye;
layout(location = 2) in vec3 details;

layout(location = 0) out vec4 fragColor;

const vec3 WHITE = vec3(1.0);
const vec3 BLACK = vec3(0.0);
const float LIGHT_WHITENESS = 0.45;
const float PALE_WHITENESS = 0.7;
const float HALF_PIXEL = 0.5;
const float COLOUR_STEP = 1.0 / 255.0;
const float OPACITY_GRAIN = 2.5;
const float GRAIN_SPREAD = 52.9829189;
const vec2 GRAIN_DIRECTION = vec2(0.06711056, 0.00583715);

vec3 lightDye() {
    return mix(dye.rgb, WHITE, LIGHT_WHITENESS);
}

vec3 paleDye() {
    return mix(dye.rgb, WHITE, PALE_WHITENESS);
}

float progress(float value, float start, float end) {
    return clamp((value - start) / (end - start), 0.0, 1.0);
}

float progressAlong(vec2 start, vec2 end) {
    vec2 way = end - start;
    return clamp(dot(place - start, way) / dot(way, way), 0.0, 1.0);
}

vec4 fade(vec4 first, vec4 middle, vec4 last, float middleAt, float at) {
    return at < middleAt
        ? mix(first, middle, progress(at, 0.0, middleAt))
        : mix(middle, last, progress(at, middleAt, 1.0));
}

float covered(float unitsInside) {
    return clamp(unitsInside / length(dFdx(place)) + HALF_PIXEL, 0.0, 1.0);
}

float covered(float unitsInside, vec2 direction) {
    vec2 unitsPerPixel = vec2(dot(direction, dFdx(place)), dot(direction, dFdy(place)));
    return clamp(unitsInside / length(unitsPerPixel) + HALF_PIXEL, 0.0, 1.0);
}

float coveredBesideLine(vec2 from, vec2 to) {
    vec2 way = normalize(to - from);
    vec2 inwards = vec2(-way.y, way.x);
    return covered(dot(place - from, inwards), inwards);
}

float coveredByQuad(vec2 topLeft, vec2 topRight, vec2 bottomRight, vec2 bottomLeft) {
    float topAndBottom = min(coveredBesideLine(topLeft, topRight), coveredBesideLine(bottomRight, bottomLeft));
    float sides = min(coveredBesideLine(topRight, bottomRight), coveredBesideLine(bottomLeft, topLeft));
    return min(topAndBottom, sides);
}

float coveredByTriangle(vec2 first, vec2 second, vec2 third) {
    return min(coveredBesideLine(first, second), min(coveredBesideLine(second, third), coveredBesideLine(third, first)));
}

vec4 paint(vec4 picture, vec3 colour, float opacity) {
    return vec4(colour * opacity, opacity) + picture * (1.0 - opacity);
}

vec4 paint(vec4 picture, vec4 colour, float coverage) {
    return paint(picture, colour.rgb, colour.a * coverage);
}

float grain() {
    return fract(GRAIN_SPREAD * fract(dot(gl_FragCoord.xy, GRAIN_DIRECTION))) - 0.5;
}

void show(vec4 picture) {
    if (picture.a <= 0.0) discard;
    vec4 seen = picture * dye.a;
    float noise = grain() * COLOUR_STEP;
    seen.rgb += noise;
    seen.a -= noise * OPACITY_GRAIN;
    fragColor = clamp(seen, 0.0, 1.0) * ColorModulator;
}

#endif
