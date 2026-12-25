package com.jeremykenedy.cobaltdust;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.io.*;
import java.nio.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class CobaltRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final CobaltOptions options;
  volatile float seconds;
  private int program, timeLocation;
  private FloatBuffer vertices;

  CobaltRenderer(Context context, CobaltOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "path");
    glBindAttribLocation(p, 1, "data");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "brightness"), options.brightness);

    glUniform1f(glGetUniformLocation(p, "palette"), options.palette);
    return p;
  }

  private int particles;

  private void geometry() {
    particles = new int[] {1450, 2900, 4400}[options.density];
    vertices =
        ByteBuffer.allocateDirect((1 + particles) * 6 * 24)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer();
    java.util.Random random = new java.util.Random(23567);
    int[] corners = {0, 1, 2, 2, 1, 3};
    for (int i = 0; i <= particles; i++) {
      float x = random.nextFloat(), y = random.nextFloat(), z = random.nextFloat();
      float seed = i == 0 ? -1 : random.nextFloat();
      for (int k : corners)
        vertices.put(x).put(y).put(z).put(k % 2 * 2 - 1).put(k / 2 * 2 - 1).put(seed);
    }
    vertices.position(0);
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    program = link("scene.frag");
    geometry();
    glBlendFunc(GL_ONE, GL_ONE);
    glEnableVertexAttribArray(0);
    glEnableVertexAttribArray(1);
    glUniform1f(glGetUniformLocation(program, "focus"), options.near ? 1 : 0);
    timeLocation = glGetUniformLocation(program, "t");
    glUniform1f(glGetUniformLocation(program, "flares"), options.flares ? 1 : 0);
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int width, int height) {
    glViewport(0, 0, width, height);
    glUniform2f(glGetUniformLocation(program, "resolution"), width, height);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    glUniform1f(timeLocation, seconds * options.speed);
    vertices.position(0);
    glVertexAttribPointer(0, 3, GL_FLOAT, false, 24, vertices);
    vertices.position(3);
    glVertexAttribPointer(1, 3, GL_FLOAT, false, 24, vertices);
    glDisable(GL_BLEND);
    glDrawArrays(GL_TRIANGLES, 0, 6);
    glEnable(GL_BLEND);
    glDrawArrays(GL_TRIANGLES, 6, particles * 6);
  }
}
