package github.meloweh.portalgun.client.render;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class PortalWorldRenderInfo {
  private static final Deque<PortalWorldRenderInfo> STACK = new ArrayDeque<>();

  private final Vec3 cameraPosition;
  @Nullable
  private final Matrix4f cameraTransformation;
  private final boolean overwriteCameraTransformation;

  public PortalWorldRenderInfo(Vec3 cameraPosition, @Nullable Matrix4f cameraTransformation, boolean overwriteCameraTransformation) {
    this.cameraPosition = cameraPosition;
    this.cameraTransformation = cameraTransformation == null ? null : new Matrix4f(cameraTransformation);
    this.overwriteCameraTransformation = overwriteCameraTransformation;
  }

  public static void push(PortalWorldRenderInfo renderInfo) {
    STACK.push(renderInfo);
  }

  public static void pop() {
    STACK.pop();
  }

  public static boolean isRendering() {
    return !STACK.isEmpty();
  }

  public static PortalWorldRenderInfo top() {
    return STACK.peek();
  }

  public static Vec3 cameraPosition() {
    return top().cameraPosition;
  }

  public static void applyAdditionalTransformations(Matrix4f cameraRotationMatrix) {
    Iterator<PortalWorldRenderInfo> iterator = STACK.descendingIterator();
    while (iterator.hasNext()) {
      PortalWorldRenderInfo renderInfo = iterator.next();
      if (renderInfo.overwriteCameraTransformation) {
        cameraRotationMatrix.identity();
      }
      if (renderInfo.cameraTransformation != null) {
        cameraRotationMatrix.mul(renderInfo.cameraTransformation);
      }
    }
  }
}
