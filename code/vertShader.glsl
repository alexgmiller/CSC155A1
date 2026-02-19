#version 430

uniform float offsetX;
uniform float offsetY;
uniform float size;
uniform int   pointingDirection;  // 0=up, 1=down, 2=left, 3=right

out vec4 varyingColor;

void main(void) {
    // Narrow isosceles triangle, base case pointing UP
    // apex at top, base at bottom
    vec2 verts[3];
    verts[0] = vec2( 0.000,  0.20);   // apex
    verts[1] = vec2(-0.025, -0.20);   // bottom-left
    verts[2] = vec2( 0.025, -0.20);   // bottom-right

    // Per-vertex colors for gradient mode
    vec4 cols[3];
    cols[0] = vec4(1.0, 0.0, 0.0, 1.0);  // red
    cols[1] = vec4(0.0, 1.0, 0.0, 1.0);  // green
    cols[2] = vec4(0.0, 0.0, 1.0, 1.0);  // blue

    vec2 pos = verts[gl_VertexID] * size;
    varyingColor = cols[gl_VertexID];

    // Rotate to match pointing direction
    float c, s;
    if (pointingDirection == 1) {
        c = -1.0; s = 0.0;   // 180 deg -> pointing down
    } else if (pointingDirection == 2) {
        c = 0.0;  s = 1.0;   // 90 deg CCW -> pointing left
    } else if (pointingDirection == 3) {
        c = 0.0;  s = -1.0;  // 90 deg CW -> pointing right
    } else {
        c = 1.0;  s = 0.0;   // 0 deg -> pointing up
    }

    float rx = c * pos.x - s * pos.y;
    float ry = s * pos.x + c * pos.y;

    gl_Position = vec4(rx + offsetX, ry + offsetY, 0.0, 1.0);
}
