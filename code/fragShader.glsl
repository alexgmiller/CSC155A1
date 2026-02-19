#version 430

in  vec4 varyingColor;
uniform int colorMode;   // 0=yellow, 1=purple, 2=RGB gradient
out vec4 color;

void main(void) {
    if      (colorMode == 0) color = vec4(1.0, 1.0, 0.0, 1.0);  // yellow
    else if (colorMode == 1) color = vec4(0.5, 0.0, 0.5, 1.0);  // purple
    else                     color = varyingColor;                // RGB gradient
}
