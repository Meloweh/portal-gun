package org.lwjgl.util.glu;

import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class Project {
  private Project() {}

  public static void gluPerspective(float fovy, float aspect, float zNear, float zFar) {
    float radians = (float)Math.toRadians(fovy * 0.5F);
    float sine = (float)Math.sin(radians);
    if (aspect == 0.0F || sine == 0.0F || zFar == zNear) {
      return;
    }
    float cotangent = (float)Math.cos(radians) / sine;
    FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    matrix.put(cotangent / aspect).put(0.0F).put(0.0F).put(0.0F);
    matrix.put(0.0F).put(cotangent).put(0.0F).put(0.0F);
    matrix.put(0.0F).put(0.0F).put(-(zFar + zNear) / (zFar - zNear)).put(-1.0F);
    matrix.put(0.0F).put(0.0F).put(-(2.0F * zNear * zFar) / (zFar - zNear)).put(0.0F);
    matrix.flip();
    GL11.glMultMatrixf(matrix);
  }
}
