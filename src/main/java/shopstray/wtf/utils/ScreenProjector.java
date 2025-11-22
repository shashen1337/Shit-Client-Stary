package shopstray.wtf.utils;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

public final class ScreenProjector implements Wrapper {
    private static final boolean DEBUG = false;

    private ScreenProjector() {}

    /**
     * 将世界坐标 (x,y,z) 投影到屏幕（GUI 缩放坐标）并返回 Vec3(pixelX, pixelY, depth).
     * 返回 null 表示点在相机后方或无法投影。
     *
     * pixelX/pixelY 基于 Minecraft 的 GUI 缩放坐标 (getGuiScaledWidth/Height)。
     * depth 为相机空间的 z（>0 为在相机前方）。
     */
    public static Vec3 projectToGui(double x, double y, double z) {
        if (mc == null || mc.gameRenderer == null) return null;

        Camera camera = mc.gameRenderer.getMainCamera();
        if (camera == null) return null;

        // 相机世界坐标
        Vec3 camPos = camera.getPosition();
        // 相对相机位置
        Vec3 rel = new Vec3(x - camPos.x, y - camPos.y, z - camPos.z);

        // 将世界点变换到相机空间（常用：使用 -yaw, -pitch）
        float yaw = camera.getYRot();
        float pitch = camera.getXRot();
        rel = transformToCameraSpace(rel, -yaw, -pitch);

        // 深度必须为正（在相机前方）
        if (rel.z <= 1e-5) {
            if (DEBUG) System.out.println("[ScreenProjector] point behind camera: rel.z=" + rel.z);
            return null;
        }

        // GUI 缩放像素尺寸
        Window window = mc.getWindow();
        int guiW = window.getGuiScaledWidth();
        int guiH = window.getGuiScaledHeight();

        // 透视投影参数（使用 MC 的 FOV）
        double fovDeg = mc.options.fov().get();
        double fovRad = Math.toRadians(fovDeg);
        double tanHalfFov = Math.tan(fovRad / 2.0);
        double aspect = (double) guiW / (double) guiH;

        // 计算 NDC（标准化设备坐标）
        double ndcX = -((rel.x / rel.z) / (tanHalfFov * aspect));
        double ndcY = (rel.y / rel.z) / tanHalfFov;

        // NDC -> 屏幕（GUI 缩放坐标）
        double pixelX = (ndcX + 1.0) * 0.5 * guiW;
        double pixelY = (1.0 - ndcY) * 0.5 * guiH;

        if (DEBUG) {
            if (Double.isNaN(pixelX) || Double.isNaN(pixelY)) {
                System.out.println("[ScreenProjector] NaN result: rel=" + rel + " ndc=(" + ndcX + "," + ndcY + ") gui=(" + guiW + "," + guiH + ")");
            }
        }

        return new Vec3(pixelX, pixelY, rel.z);
    }

    /**
     * 将世界坐标投影并返回原始窗口像素（非 GUI 缩放）表示的屏幕坐标（Vector3: windowPixelX, windowPixelY, depth）。
     * 若需要直接用于低级 OpenGL 绘制或某些不使用 GUI 缩放的工具时可用。
     */
    public static Vec3 projectToWindowPixels(double x, double y, double z) {
        Vec3 guiRes = projectToGui(x, y, z);
        if (guiRes == null) return null;

        Window w = mc.getWindow();
        double scaleX = (double) w.getWidth() / (double) w.getGuiScaledWidth();
        double scaleY = (double) w.getHeight() / (double) w.getGuiScaledHeight();

        double windowX = guiRes.x * scaleX;
        // 注意 GUI 的 Y 是已翻转的坐标系，projectToGui 已处理为 GUI 坐标（0..guiH），转到窗口像素仅放缩即可
        double windowY = guiRes.y * scaleY;

        return new Vec3(windowX, windowY, guiRes.z);
    }

    /**
     * 把向量从世界坐标系变换到相机坐标系。
     * 传入 yawDeg/pitchDeg（度）；旋转顺序：先 yaw (Y 轴)，再 pitch (X 轴)。
     * 典型调用中会使用 -cameraYaw, -cameraPitch。
     */
    private static Vec3 transformToCameraSpace(Vec3 v, float yawDeg, float pitchDeg) {
        double yaw = Math.toRadians(yawDeg);
        double cosYaw = Math.cos(yaw);
        double sinYaw = Math.sin(yaw);

        // Yaw (Y axis)
        double x1 = v.x * cosYaw - v.z * sinYaw;
        double z1 = v.x * sinYaw + v.z * cosYaw;

        double pitch = Math.toRadians(pitchDeg);
        double cosPitch = Math.cos(pitch);
        double sinPitch = Math.sin(pitch);

        // Pitch (X axis): 注意符号约定
        double y1 = v.y * cosPitch - z1 * sinPitch;
        double z2 = v.y * sinPitch + z1 * cosPitch;

        return new Vec3(x1, y1, z2);
    }

    /**
     * 辅助：如果你需要从 GUI 缩放坐标转换到窗口像素的缩放比例：
     */
    public static double[] guiToWindowPixelScale() {
        Window w = mc.getWindow();
        return new double[] { (double) w.getWidth() / w.getGuiScaledWidth(), (double) w.getHeight() / w.getGuiScaledHeight() };
    }
}