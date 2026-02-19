package code;

import javax.swing.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.util.Animator;

/**
 * CSc 155 - Assignment 1
 * Main entry point. Extends JFrame, attaches GLCanvas and Animator.
 */
public class Code extends JFrame {

    private GLCanvas myCanvas;

    public Code() {
        setTitle("CSc 155 - Assignment 1: Animated Triangle");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GLProfile profile = GLProfile.get(GLProfile.GL4);
        GLCapabilities capabilities = new GLCapabilities(profile);
        myCanvas = new GLCanvas(capabilities);

        Renderer renderer = new Renderer();
        myCanvas.addGLEventListener(renderer);
        myCanvas.addKeyListener(renderer);
        myCanvas.setFocusable(true);

        getContentPane().add(myCanvas);
        setVisible(true);
        myCanvas.requestFocusInWindow();

        Animator animator = new Animator(myCanvas);
        animator.start();
    }

    public static void main(String[] args) {
        new Code();
    }
}
