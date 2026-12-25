#version 330
#extension GL_ARB_separate_shader_objects : require

#include <dyeluxe:popup.glsl>

const vec2 CORNERS[25] = vec2[25](
    vec2(64.0, -106.0), vec2(46.0, -52.0), vec2(66.0, -48.0), vec2(32.0, 26.0), vec2(52.0, 28.0), vec2(4.0, 102.0),
    vec2(20.0, 38.0), vec2(0.0, 36.0), vec2(36.0, -42.0), vec2(18.0, -46.0), vec2(42.0, -102.0),
    vec2(-78.0, -92.0), vec2(56.0, -92.0), vec2(-14.0, 104.0), vec2(-40.0, 104.0), vec2(22.0, -68.0), vec2(-70.0, -68.0),
    vec2(-62.0, -70.0), vec2(-98.0, -72.0), vec2(-82.0, -86.0), vec2(-106.0, -120.0), vec2(-70.0, -92.0),
    vec2(-46.0, 8.0), vec2(-30.0, -10.0), vec2(-30.0, 26.0));

struct Plate {
    int firstCorner;
    int corners;
    vec2 topLeft;
    vec2 bottomRight;
};

const Plate BOLT = Plate(0, 11, vec2(-8.0, -114.0), vec2(75.0, 125.0));
const Plate SEVEN = Plate(11, 6, vec2(-86.0, -99.0), vec2(64.0, 111.0));
const Plate SPIKE = Plate(17, 5, vec2(-126.0, -141.0), vec2(-53.0, -63.0));
const Plate BARB = Plate(22, 3, vec2(-49.0, -13.0), vec2(-27.0, 29.0));

const float SLANT = 0.25;
const float FAR_AWAY = 1000000.0;
const float SAME_GAP = 0.01;
const vec2 LIGHT_SIDE = vec2(-60.0, -100.0);
const vec2 DARK_SIDE = vec2(40.0, 100.0);
const float LIGHT_SIDE_WHITENESS = 0.35;
const float DARK_SIDE_DARKNESS = 0.12;
const float SHINE_WIDTH = 4.5;
const float SHINE_START = 0.7;
const float SHINE_END = 0.15;
const float HALF_OUTLINE = 3.5;
const float OUTLINE_DARKNESS = 0.5;

struct Edge {
    float inside;
    vec2 direction;
};

vec2 acrossPixel;
vec2 downPixel;

struct Search {
    float gap;
    float fromLine;
    vec2 direction;
    float side;
};

void lookAt(inout Search search, vec2 upright, vec2 from, vec2 to) {
    vec2 way = to - from;
    vec2 fromStart = upright - from;
    vec2 away = fromStart - way * clamp(dot(fromStart, way) / dot(way, way), 0.0, 1.0);
    vec2 direction = normalize(vec2(way.y, -way.x));
    float gap = dot(away, away);
    float fromLine = abs(dot(fromStart, direction));
    bool closer = gap < search.gap - SAME_GAP;
    bool sharesCorner = gap < search.gap + SAME_GAP && fromLine > search.fromLine;
    if (closer || sharesCorner) {
        search.gap = gap;
        search.fromLine = fromLine;
        search.direction = direction;
    }
    bool crosses = (from.y > upright.y) != (to.y > upright.y);
    if (crosses && fromStart.x < way.x * fromStart.y / way.y) search.side = -search.side;
}

Edge edgeOf(Plate plate, vec2 upright) {
    Search search = Search(FAR_AWAY, 0.0, vec2(0.0, 1.0), -1.0);
    vec2 from = CORNERS[plate.firstCorner + plate.corners - 1];
    for (int number = plate.firstCorner; number < plate.firstCorner + plate.corners; number++) {
        lookAt(search, upright, from, CORNERS[number]);
        from = CORNERS[number];
    }
    return Edge(search.side * search.fromLine, search.direction);
}

bool isNear(Plate plate, vec2 upright) {
    return all(greaterThan(upright, plate.topLeft)) && all(lessThan(upright, plate.bottomRight));
}

float coveredOnSlant(float inside, vec2 direction) {
    vec2 unitsPerPixel = vec2(dot(direction, acrossPixel), dot(direction, downPixel));
    return clamp(inside / length(unitsPerPixel) + HALF_PIXEL, 0.0, 1.0);
}

vec4 paintPlate(vec4 picture, Plate plate, vec2 upright) {
    if (!isNear(plate, upright)) return picture;
    Edge edge = edgeOf(plate, upright);
    float outerCoverage = coveredOnSlant(edge.inside + HALF_OUTLINE, edge.direction);
    if (outerCoverage <= 0.0) return picture;
    float plateCoverage = coveredOnSlant(edge.inside, edge.direction);
    float shineCoverage = plateCoverage * coveredOnSlant(SHINE_WIDTH - edge.inside, edge.direction);
    float outlineCoverage = outerCoverage
        * (1.0 - coveredOnSlant(edge.inside - HALF_OUTLINE, edge.direction));

    vec2 way = DARK_SIDE - LIGHT_SIDE;
    float darker = clamp(dot(upright - LIGHT_SIDE, way) / dot(way, way), 0.0, 1.0);
    vec4 metal = fade(vec4(mix(paleDye(), WHITE, LIGHT_SIDE_WHITENESS), 1.0), vec4(lightDye(), 1.0),
        vec4(mix(dye.rgb, BLACK, DARK_SIDE_DARKNESS), 1.0), 0.5, darker);
    picture = paint(picture, metal, plateCoverage);
    picture = paint(picture, WHITE, mix(SHINE_START, SHINE_END, darker) * shineCoverage);
    return paint(picture, mix(dye.rgb, BLACK, OUTLINE_DARKNESS), outlineCoverage);
}

void main() {
    vec2 upright = vec2(place.x + SLANT * place.y, place.y);
    acrossPixel = dFdx(upright);
    downPixel = dFdy(upright);
    vec4 picture = paintPlate(vec4(0.0), BOLT, upright);
    picture = paintPlate(picture, SEVEN, upright);
    picture = paintPlate(picture, SPIKE, upright);
    if (isNear(BARB, upright)) {
        Edge barb = edgeOf(BARB, upright);
        picture = paint(picture, paleDye(), coveredOnSlant(barb.inside, barb.direction));
    }
    show(picture);
}
