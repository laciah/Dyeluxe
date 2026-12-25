#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const float SMALLEST_HOLE = 1.0;
const float SOFT_INNER_EDGE = 14.0;
const float SOFT_OUTER_EDGE = 22.0;
const float WHITE_PART_OF_DISC = 0.6;
const float PALE_STRENGTH = 0.85;
const float HAZE_IN_MIDDLE = 0.15;
const float HAZE_AT_EDGE = 0.45;

void main() {
    float inner = details.x;
    float outer = details.y;
    float hazeStrength = details.z;
    float radius = length(place);
    vec4 white = vec4(WHITE, 1.0);
    vec4 pale = vec4(paleDye(), PALE_STRENGTH);
    vec4 gone = vec4(lightDye(), 0.0);

    float middle = (inner + outer) / 2.0;
    vec4 band = mix(gone, pale, progress(radius, max(0.0, inner - SOFT_INNER_EDGE), inner));
    band = mix(band, white, progress(radius, inner, middle));
    if (inner < SMALLEST_HOLE) {
        band = white;
        middle = outer * WHITE_PART_OF_DISC;
    }
    band = mix(band, pale, progress(radius, middle, outer));
    band = mix(band, gone, progress(radius, outer, outer + SOFT_OUTER_EDGE));

    vec4 picture = vec4(0.0);
    if (radius < inner) {
        vec4 haze = mix(vec4(paleDye(), HAZE_IN_MIDDLE), vec4(lightDye(), HAZE_AT_EDGE), radius / inner);
        picture = paint(picture, haze, hazeStrength);
    }
    show(paint(picture, band, 1.0));
}
