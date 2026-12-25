#ifndef DYELUXE_RAINBOW_GLSL
#define DYELUXE_RAINBOW_GLSL

const float COLOURS_IN_CIRCLE = 6.0;
const vec3 RED_GREEN_BLUE_PLACES = vec3(0.0, 2.0, 1.0) / 3.0;
const float RAINBOW_WHITENESS = 0.07;

vec3 rainbow(float place) {
    vec3 aroundCircle = fract(place + RED_GREEN_BLUE_PLACES) * COLOURS_IN_CIRCLE;
    vec3 light = clamp(abs(aroundCircle - 3.0) - 1.0, 0.0, 1.0);
    return mix(smoothstep(0.0, 1.0, light), vec3(1.0), RAINBOW_WHITENESS);
}

#endif
