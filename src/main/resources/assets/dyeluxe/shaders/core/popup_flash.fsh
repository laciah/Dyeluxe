#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float HALF_LENGTH = 464.0;
const float UPPER_EDGE = -8.0;
const float LOWER_EDGE = -6.0;
const float TOP_BULGE = -40.0;
const float BOTTOM_BULGE = 28.0;
const float PALE_OPACITY = 0.7;
const float PALE_AT = 0.6;
const float LINE_MIDDLE = -14.0;
const float LINE_HALF_HEIGHT = 2.0;
const vec2 SIDEWAYS = vec2(1.0, 0.0);
const vec2 DOWNWARDS = vec2(0.0, 1.0);

void main() {
    float along = (place.x + HALF_LENGTH) / (2.0 * HALF_LENGTH);
    float curve = 2.0 * along * (1.0 - along);
    float belowTop = place.y - UPPER_EDGE - TOP_BULGE * curve;
    float aboveBottom = LOWER_EDGE + BOTTOM_BULGE * curve - place.y;
    float blade = min(covered(belowTop, DOWNWARDS), covered(aboveBottom, DOWNWARDS));
    vec4 shine = fade(vec4(lightDye(), 0.0), vec4(paleDye(), PALE_OPACITY), vec4(WHITE, 1.0),
        PALE_AT, 1.0 - min(1.0, abs(place.x) / HALF_LENGTH));
    vec4 picture = paint(vec4(0.0), shine, blade);
    float line = min(covered(LINE_HALF_HEIGHT - abs(place.y - LINE_MIDDLE), DOWNWARDS),
        covered(HALF_LENGTH / 2.0 - abs(place.x), SIDEWAYS));
    show(paint(picture, WHITE, line));
}
