package code;

import com.jogamp.opengl.*;
import com.jogamp.opengl.GL4;
import java.awt.event.*;

/**
 * CSc 155 - Assignment 1
 * Renderer: handles all OpenGL rendering and keyboard input.
 *
 * Key controls:
 *   1 - Toggle horizontal motion <-> circular motion
 *   2 - Cycle color: Yellow -> Purple -> RGB gradient
 *   3 - Increase triangle size
 *   4 - Decrease triangle size
 *   5 - Cycle pointing direction: Up -> Down -> Left -> Right
 */
public class Renderer implements GLEventListener, KeyListener {

    // OpenGL handles
    private int[] vao = new int[1];
    private int renderingProgram;

    // Uniform locations
    private int offsetXLoc, offsetYLoc;
    private int colorModeLoc;
    private int sizeLoc;
    private int directionLoc;

    // Motion: 0=horizontal, 1=circular
    private int motionMode = 0;

    // Horizontal motion state
    private float horizX   = 0.0f;
    private float horizDir = 1.0f;

    // Circular motion state
    private float circleAngle  = 0.0f;
    private float circleRadius = 0.5f;

    // Current position sent to shader
    private float offsetX = 0.0f;
    private float offsetY = 0.0f;

    // Color mode: 0=yellow, 1=purple, 2=RGB gradient
    private int colorMode = 0;

    // Size multiplier
    private float size = 1.0f;
    private static final float SIZE_STEP = 0.1f;
    private static final float SIZE_MIN  = 0.1f;
    private static final float SIZE_MAX  = 3.0f;

    // Pointing direction: 0=up, 1=down, 2=left, 3=right
    private int pointingDirection = 0;

    // Timing
    private long lastTimeNanos = 0;

    // Motion speeds
    private static final float HORIZ_SPEED  = 0.5f;  // units/sec
    private static final float CIRCLE_SPEED = 1.0f;  // radians/sec

    // -------------------------------------------------------------------------
    // GLEventListener
    // -------------------------------------------------------------------------

    @Override
    public void init(GLAutoDrawable drawable) {
        GL4 gl = (GL4) drawable.getGL();

        // Print version info to console (Requirement 4)
        System.out.println("JOGL Version:   " +
            Package.getPackage("com.jogamp.opengl").getImplementationVersion());
        System.out.println("OpenGL Version: " + gl.glGetString(GL4.GL_VERSION));
        System.out.println("OpenGL Vendor:  " + gl.glGetString(GL4.GL_VENDOR));
        System.out.println("GLSL Version:   " + gl.glGetString(GL4.GL_SHADING_LANGUAGE_VERSION));

        // Compile shaders (read from files next to the .class files)
        renderingProgram = ShaderUtils.createShaderProgram(gl,
                "code/vertShader.glsl", "code/fragShader.glsl");

        // Create VAO
        gl.glGenVertexArrays(1, vao, 0);
        gl.glBindVertexArray(vao[0]);

        // Cache uniform locations
        offsetXLoc   = gl.glGetUniformLocation(renderingProgram, "offsetX");
        offsetYLoc   = gl.glGetUniformLocation(renderingProgram, "offsetY");
        colorModeLoc = gl.glGetUniformLocation(renderingProgram, "colorMode");
        sizeLoc      = gl.glGetUniformLocation(renderingProgram, "size");
        directionLoc = gl.glGetUniformLocation(renderingProgram, "pointingDirection");

        lastTimeNanos = System.nanoTime();
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        GL4 gl = (GL4) drawable.getGL();

        // Compute elapsed time (Requirement 2)
        long now = System.nanoTime();
        float dt = (now - lastTimeNanos) / 1_000_000_000.0f;
        lastTimeNanos = now;

        // Update position based on elapsed time
        updatePosition(dt);

        // Clear and draw
        gl.glClear(GL4.GL_COLOR_BUFFER_BIT);
        gl.glUseProgram(renderingProgram);

        gl.glUniform1f(offsetXLoc,   offsetX);
        gl.glUniform1f(offsetYLoc,   offsetY);
        gl.glUniform1i(colorModeLoc, colorMode);
        gl.glUniform1f(sizeLoc,      size);
        gl.glUniform1i(directionLoc, pointingDirection);

        gl.glBindVertexArray(vao[0]);
        gl.glDrawArrays(GL4.GL_TRIANGLES, 0, 3);
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int w, int h) {}

    @Override
    public void dispose(GLAutoDrawable drawable) {}

    // -------------------------------------------------------------------------
    // Position update
    // -------------------------------------------------------------------------

    private void updatePosition(float dt) {
        if (motionMode == 0) {
            // Horizontal back-and-forth (Requirement 3)
            horizX += horizDir * HORIZ_SPEED * dt;
            if (horizX >  0.8f) { horizX =  0.8f; horizDir = -1.0f; }
            if (horizX < -0.8f) { horizX = -0.8f; horizDir =  1.0f; }
            offsetX = horizX;
            offsetY = 0.0f;
        } else {
            // Circular motion (Requirement 5-key1)
            circleAngle += CIRCLE_SPEED * dt;
            offsetX = (float)(circleRadius * Math.cos(circleAngle));
            offsetY = (float)(circleRadius * Math.sin(circleAngle));
        }
    }

    // -------------------------------------------------------------------------
    // KeyListener
    // -------------------------------------------------------------------------

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyChar()) {
            case '1':
                // Toggle horizontal <-> circular (Requirement 5)
                motionMode = (motionMode == 0) ? 1 : 0;
                break;
            case '2':
                // Cycle color mode (Requirement 6)
                colorMode = (colorMode + 1) % 3;
                break;
            case '3':
                // Increase size (Requirement 7)
                size = Math.min(size + SIZE_STEP, SIZE_MAX);
                break;
            case '4':
                // Decrease size (Requirement 8)
                size = Math.max(size - SIZE_STEP, SIZE_MIN);
                break;
            case '5':
                // Cycle pointing direction (Requirement 9)
                pointingDirection = (pointingDirection + 1) % 4;
                break;
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}
