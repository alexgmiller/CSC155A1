package code;

import com.jogamp.opengl.GL4;
import java.io.*;
import java.util.Scanner;

/**
 * CSc 155 - Assignment 1
 * Utility class for loading and compiling GLSL shaders from text files.
 */
public class ShaderUtils {

    public static String readShaderSource(String filename) {
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(new File(filename))) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (IOException e) {
            System.err.println("ERROR: Could not read shader file: " + filename);
            e.printStackTrace();
        }
        return sb.toString();
    }

    public static int compileShader(GL4 gl, int shaderType, String filename) {
        String source = readShaderSource(filename);
        int shader = gl.glCreateShader(shaderType);
        gl.glShaderSource(shader, 1, new String[]{source}, null);
        gl.glCompileShader(shader);

        int[] compiled = new int[1];
        gl.glGetShaderiv(shader, GL4.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            int[] len = new int[1];
            gl.glGetShaderiv(shader, GL4.GL_INFO_LOG_LENGTH, len, 0);
            byte[] log = new byte[len[0]];
            gl.glGetShaderInfoLog(shader, len[0], null, 0, log, 0);
            System.err.println("Shader compile error (" + filename + "):\n" + new String(log));
        }
        return shader;
    }

    public static int createShaderProgram(GL4 gl, String vertFile, String fragFile) {
        int vShader = compileShader(gl, GL4.GL_VERTEX_SHADER,   vertFile);
        int fShader = compileShader(gl, GL4.GL_FRAGMENT_SHADER, fragFile);

        int program = gl.glCreateProgram();
        gl.glAttachShader(program, vShader);
        gl.glAttachShader(program, fShader);
        gl.glLinkProgram(program);

        int[] linked = new int[1];
        gl.glGetProgramiv(program, GL4.GL_LINK_STATUS, linked, 0);
        if (linked[0] == 0) {
            int[] len = new int[1];
            gl.glGetProgramiv(program, GL4.GL_INFO_LOG_LENGTH, len, 0);
            byte[] log = new byte[len[0]];
            gl.glGetProgramInfoLog(program, len[0], null, 0, log, 0);
            System.err.println("Program link error:\n" + new String(log));
        }

        gl.glDeleteShader(vShader);
        gl.glDeleteShader(fShader);
        return program;
    }
}
