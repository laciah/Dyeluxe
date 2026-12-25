#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <dyeluxe:case_roll.glsl>
#include <dyeluxe:rainbow.glsl>

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

#ifdef OUTSIDE_LENS
const vec2 TILE_SIZE = vec2(320.0, 224.0);
#else
const vec2 TILE_SIZE = vec2(360.0, 270.0);
#endif

const float WHITE = 255.0;
const vec3 BEHIND_TILE = vec3(64.0) / WHITE;
const vec3 PANEL_MIDDLE = vec3(145.0) / WHITE;
const vec3 PANEL_EDGE = vec3(100.0, 100.0, 110.0) / WHITE;
const float PANEL_OPACITY = 0.75;
const float CORNER_RADIUS = 2.0;
const float GLOW_LIGHT = 145.0 / WHITE;
const float GLOW_TOP_LIGHT = 178.0 / WHITE;
const float GLOW_HEIGHT = 0.4;
const vec3 JACKPOT_GLOW = vec3(255.0, 209.0, 66.0) / WHITE;
const float JACKPOT_GLOW_OPACITY = 0.95;
const float JACKPOT_GLOW_HEIGHT = 0.75;
const float JACKPOT_GLOW_CURVE = 1.5;
const float RAINBOW_WIDTH = 0.8;
const float RAINBOW_GLOW_WHITENESS = 0.16;
const float RAINBOW_FINE_STEP = 1.0 / 256.0;
const float BAR_HEIGHT = 12.0;
const float BAR_END_LIGHT = 200.0 / WHITE;
const float BAR_ROUNDNESS = 1.2;
const float BAR_BLUR_NEAR_LENS = 1.0;
const float BAR_BLUR_FAR_AWAY = 8.0;
const vec3 SHADOW = vec3(65.0) / WHITE;
const float SHADOW_OPACITY = 0.25;
const float SHADOW_HEIGHT = 10.0;
const float SHADOW_FULL_AT = 2.0;
const float FULLY_OPEN = 0.995;
const float COLOUR_STEP = 1.0 / WHITE;
const vec2 GRAIN_DIRECTION = vec2(0.06711056, 0.00583715);
const float GRAIN_MIX = 52.9829189;

float grain() {
    return fract(GRAIN_MIX * fract(dot(gl_FragCoord.xy, GRAIN_DIRECTION))) - 0.5;
}

float within(float pixelsInside) {
    return clamp(pixelsInside + HALF_PIXEL, 0.0, 1.0);
}

float jackpotLight(float height) {
    return pow(clamp(1.0 - height / JACKPOT_GLOW_HEIGHT, 0.0, 1.0), JACKPOT_GLOW_CURVE);
}

float insideRounded(vec2 fromSides, float radius) {
    vec2 corner = max(radius - fromSides, 0.0);
    return min(radius - length(corner), min(fromSides.x, fromSides.y));
}

void main() {
    vec2 unitsPerPixel = vec2(abs(dFdx(texCoord0.x)), abs(dFdy(texCoord0.y)));
    float openness = min(1.0, unitsPerPixel.x * TILE_SIZE.x / (unitsPerPixel.y * TILE_SIZE.y));
    if (openness > FULLY_OPEN) openness = 1.0;

    float scale = pixelsPerUnit();
    vec2 fromSides = (1.0 - abs(texCoord0)) / unitsPerPixel;
    float fromBottom = (1.0 - texCoord0.y) / unitsPerPixel.y;
    float tileHeight = 2.0 / unitsPerPixel.y;
#ifdef RAINBOW
    float slid = (vertexColor.r + vertexColor.g * RAINBOW_FINE_STEP) * WHITE * RAINBOW_FINE_STEP;
    vec3 rarity = rainbow(texCoord0.x * 0.5 * RAINBOW_WIDTH - slid);
#else
    vec3 rarity = vertexColor.rgb;
#endif

#ifdef OUTSIDE_LENS
    float insideTile = min(fromSides.x, fromSides.y);
#else
    float insideTile = insideRounded(fromSides, CORNER_RADIUS * scale * openness);
#endif

    vec3 panel = mix(PANEL_MIDDLE, PANEL_EDGE, min(1.0, length(texCoord0)));
    vec3 color = mix(BEHIND_TILE, panel, PANEL_OPACITY);

#ifdef JACKPOT
    float light = jackpotLight(fromBottom / tileHeight);
    color = mix(color, JACKPOT_GLOW, light * JACKPOT_GLOW_OPACITY);
#elif defined(RAINBOW)
    float light = jackpotLight(fromBottom / tileHeight);
    color = mix(color, mix(rarity, vec3(1.0), RAINBOW_GLOW_WHITENESS), light * JACKPOT_GLOW_OPACITY);
#else
    float glowFade = clamp(fromBottom / (tileHeight * GLOW_HEIGHT), 0.0, 1.0);
    color = mix(color, rarity * mix(GLOW_LIGHT, GLOW_TOP_LIGHT, glowFade), 1.0 - glowFade);
#endif

    float barHeight = floor(BAR_HEIGHT * scale + HALF_PIXEL) * openness;
    float aboveBar = fromBottom - barHeight;
    float shadow = 1.0 - climb(aboveBar / (scale * openness), SHADOW_FULL_AT, SHADOW_HEIGHT);
    color = mix(color, SHADOW, shadow * SHADOW_OPACITY);

    vec2 fromBarMiddle = vec2(texCoord0.x, (aboveBar / barHeight + 0.5) / BAR_ROUNDNESS);
    vec3 bar = rarity * mix(1.0, BAR_END_LIGHT, min(1.0, length(fromBarMiddle)));
#ifdef OUTSIDE_LENS
    float softness = mix(BAR_BLUR_NEAR_LENS, BAR_BLUR_FAR_AWAY, blurHere(openness)) * scale * openness;
    color = mix(color, bar, 1.0 - smoothstep(-softness, softness, aboveBar));
#else
    color = mix(color, bar, within(-aboveBar));
#endif

#ifdef OUTSIDE_LENS
    color *= STRIP_BRIGHTNESS;
#endif
    color += grain() * COLOUR_STEP;

    float opacity = within(insideTile) * shownHere(openness) * vertexColor.a;
    fragColor = vec4(color * opacity, opacity) * ColorModulator;
}
