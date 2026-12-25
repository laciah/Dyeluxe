#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <dyeluxe:case_roll.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

const int BLUR_REACH = 5;
const float BLUR_NEAR_LENS = 0.5;
const float BLUR_FAR_AWAY = 2.2;

vec4 blurred(float blur) {
    ivec2 size = textureSize(Sampler0, 0);
    vec2 here = texCoord0 * vec2(size);
    vec4 total = vec4(0.0);
    float totalWeight = 0.0;
    for (int down = -BLUR_REACH; down <= BLUR_REACH; down++) {
        for (int across = -BLUR_REACH; across <= BLUR_REACH; across++) {
            ivec2 neighbour = ivec2(floor(here)) + ivec2(across, down);
            vec2 away = (vec2(neighbour) + HALF_PIXEL - here) / blur;
            float weight = exp(-0.5 * dot(away, away));
            total += texelFetch(Sampler0, clamp(neighbour, ivec2(0), size - 1), 0) * weight;
            totalWeight += weight;
        }
    }
    return total / totalWeight;
}

void main() {
    float openness = vertexColor.r;
#ifdef OUTSIDE_LENS
    vec4 color = blurred(mix(BLUR_NEAR_LENS, BLUR_FAR_AWAY, blurHere(openness)));
    color.rgb *= STRIP_BRIGHTNESS;
#else
    vec4 color = texture(Sampler0, texCoord0);
#endif
    fragColor = color * shownHere(openness) * vertexColor.a * ColorModulator;
}
