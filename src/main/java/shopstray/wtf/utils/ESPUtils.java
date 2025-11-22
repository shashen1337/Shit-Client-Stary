package shopstray.wtf.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.*;

import static shopstray.wtf.utils.RenderUtils.drawRect;

public class ESPUtils implements Wrapper {
    public static void renderEntityBoundingBox(PoseStack poseStack, Entity entity, int color, boolean damage) {
        if (entity instanceof LivingEntity) {
            EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();

            // 插值计算实体位置
            double x = entity.xOld + (entity.getX() - entity.xOld) * mc.getFrameTime() - renderManager.camera.getPosition().x();
            double y = entity.yOld + (entity.getY() - entity.yOld) * mc.getFrameTime() - renderManager.camera.getPosition().y();
            double z = entity.zOld + (entity.getZ() - entity.zOld) * mc.getFrameTime() - renderManager.camera.getPosition().z();
            float scale = 0.03F;

            // 是否受伤 - 增强为平滑渐变
            int borderColor = color;

            // 受伤时使用平滑的红色渐变
            if (damage && entity instanceof LivingEntity living) {
                if (living.hurtTime > 0) {
                    float hurtProgress = (float) living.hurtTime / 10.0f;

                    // 提取原始颜色分量
                    float a = (color >> 24 & 0xFF) / 255f;
                    float r = (color >> 16 & 0xFF) / 255f;
                    float g = (color >> 8 & 0xFF) / 255f;
                    float b = (color & 0xFF) / 255f;

                    // 调整颜色 - 更多红色，减少绿色和蓝色
                    g *= (1.0f - hurtProgress * 0.8f);
                    b *= (1.0f - hurtProgress * 0.8f);
                    r = Math.min(1.0f, r + (1.0f - r) * hurtProgress * 0.8f);

                    // 转回整数颜色格式
                    borderColor = ((int)(a * 255) << 24) | ((int)(r * 255) << 16) | ((int)(g * 255) << 8) | (int)(b * 255);
                }
            }

            // 禁用深度测试，确保边框可见
            RenderSystem.disableDepthTest();

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            // 使用正确的旋转方式
            float angle = -renderManager.camera.getYRot();
            poseStack.mulPose(new Quaternionf().rotationY((float)Math.toRadians(angle)));
            poseStack.scale(scale, scale, scale);

            // 边框参数
            int height = 73;
            int width = 21;
            int thickness = 2;

            // 绘制边框
            drawRect(poseStack, -width, 0, -width - thickness, height, borderColor); // 左边框
            drawRect(poseStack, width, 0, width + thickness, height, borderColor);   // 右边框

            drawRect(poseStack, width + 3, 0, (int) (width + thickness + 3),
                    (int) (height  * (((LivingEntity) entity).getHealth() / ((LivingEntity) entity).getMaxHealth())), new Color(18, 255, 0).getRGB());   // 右边框血量

            drawRect(poseStack, -width, 0, width, thickness, borderColor); // 上边框
            drawRect(poseStack, -width, height - thickness, width, height, borderColor); // 下边框

            poseStack.popPose();
            RenderSystem.enableDepthTest(); // 恢复深度测试
        }
    }

    public static void drawJello(PoseStack matrix, Entity target, float delta, float step) {
        Camera camera = mc.getEntityRenderDispatcher().camera;
        Vec3 cameraPos = camera.getPosition();
        double prevSinAnim = Math.abs(1 + Math.sin((double) step - 0.45f)) / 2;
        double sinAnim = Math.abs(1 + Math.sin(step)) / 2;
        double x = target.xo + (target.getX() - target.xo) * delta - cameraPos.x();
        double y = target.yo + (target.getY() - target.yo) * delta - cameraPos.y() + prevSinAnim * target.getBbHeight();
        double z = target.zo + (target.getZ() - target.zo) * delta - cameraPos.z();
        double nextY = target.yo + (target.getY() - target.yo) * delta - cameraPos.y() + sinAnim * target.getBbHeight();

        matrix.pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        float cos;
        float sin;
        int count = 1;
        Color color;
        for (int i = 0; i <= 360; i += 8) {
            if (count % 2 == 0) {
                color = new Color(255, 255, 255,100);
            } else {
                color = new Color(182, 255, 255,100);
            }
            cos = (float) (x + Math.cos(i * 6.28 / 360) * ((target.getBoundingBox().maxX - target.getBoundingBox().minX) + (target.getBoundingBox().maxZ - target.getBoundingBox().minZ)) * 0.5f);
            sin = (float) (z + Math.sin(i * 6.28 / 360) * ((target.getBoundingBox().maxX - target.getBoundingBox().minX) + (target.getBoundingBox().maxZ - target.getBoundingBox().minZ)) * 0.5f);
            bufferBuilder.vertex(matrix.last().pose(), cos, (float) nextY, sin).color(color.getRGB()).endVertex();
            bufferBuilder.vertex(matrix.last().pose(), cos, (float) y, sin).color(ColorUtils.colorSwitch(new Color(255, 255, 255,100),
                    new Color(182, 255, 255,100), 2000.0F, 1, 75L, 2).getRGB()).endVertex();
            ++count;
        }

        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.enableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        matrix.popPose();
    }

    public static void render3DEntityBoundingBox(PoseStack poseStack, Entity entity, int color, boolean damage, boolean fillMode, boolean wireframeMode, float fillAlpha) {
        if (entity == null || !(entity instanceof LivingEntity)) return;

        // 获取必要组件
        EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
        Camera camera = renderManager.camera;
        double partialTicks = mc.getFrameTime();

        // 获取精确插值位置
        Vec3 entityPos = entity.getPosition((float) partialTicks)
                .subtract(camera.getPosition()); // 转换为相机相对坐标

        // 获取动态碰撞箱（包含所有状态）
        AABB bb = entity.getBoundingBoxForCulling();

        // 矩阵变换配置
        poseStack.pushPose();
        poseStack.translate(entityPos.x, entityPos.y, entityPos.z);

        // 碰撞箱尺寸计算
        float minX = (float) (bb.minX - entity.getX());
        float maxX = (float) (bb.maxX - entity.getX());
        float minY = (float) (bb.minY - entity.getY());
        float maxY = (float) (bb.maxY - entity.getY());
        float minZ = (float) (bb.minZ - entity.getZ());
        float maxZ = (float) (bb.maxZ - entity.getZ());

        // 颜色逻辑 - 增强的受伤渐变效果
        int startColor = color;
        int endColor = color;

        // 检查玩家受伤状态以调整颜色 - 平滑渐变
        if (damage && entity instanceof LivingEntity living) {
            if (living.hurtTime > 0) {
                float hurtProgress = (float) living.hurtTime / 10.0f;

                // 提取原始颜色分量
                float a = (color >> 24 & 0xFF) / 255f;
                float r = (color >> 16 & 0xFF) / 255f;
                float g = (color >> 8 & 0xFF) / 255f;
                float b = (color & 0xFF) / 255f;

                // 调整颜色 - 更多红色，减少绿色和蓝色
                g *= (1.0f - hurtProgress * 0.8f);
                b *= (1.0f - hurtProgress * 0.8f);
                r = Math.min(1.0f, r + (1.0f - r) * hurtProgress * 0.8f);

                // 转回整数颜色格式
                int newColor = ((int)(a * 255) << 24) | ((int)(r * 255) << 16) | ((int)(g * 255) << 8) | (int)(b * 255);

                // 创建渐变效果
                startColor = newColor;

                // 更深的红色作为结束颜色
                float darkerR = Math.max(0.4f, r * 0.7f);
                int darkerColor = ((int)(a * 255) << 24) | ((int)(darkerR * 255) << 16) | ((int)(g * 255) << 8) | (int)(b * 255);
                endColor = darkerColor;
            }
        }

        // 启用3D渲染状态
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        // 绘制填充模式
        if (fillMode) {
            RenderUtils.drawFilledBoundingBox(poseStack, minX, maxX, minY, maxY, minZ, maxZ, startColor, endColor, fillAlpha);
        }

        // 绘制线框模式
        if (wireframeMode) {
            // 禁用深度测试，确保方框始终可见
            RenderSystem.disableDepthTest();
            RenderSystem.defaultBlendFunc();
            RenderUtils.drawBoundingBox(poseStack, minX, maxX, minY, maxY, minZ, maxZ, startColor, endColor);
        }

        // 恢复渲染状态
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    public static void renderEntityBoundingBox2(PoseStack poseStack, int type, Entity entity, int color, boolean damage) {
        if (entity instanceof LivingEntity) {
            EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
            double x = entity.xOld + (entity.getX() - entity.xOld) * (double)mc.getFrameTime() - renderManager.camera.getPosition().x();
            double y = entity.yOld + (entity.getY() - entity.yOld) * (double)mc.getFrameTime() - renderManager.camera.getPosition().y();
            double z = entity.zOld + (entity.getZ() - entity.zOld) * (double)mc.getFrameTime() - renderManager.camera.getPosition().z();
            float scale = 0.03F;
            if (entity instanceof Player && damage && ((Player)entity).hurtTime > 0) {
                color = Color.RED.getRGB();
            }

            RenderSystem.disableDepthTest();
            switch (type) {
                case 0:
                    poseStack.pushPose();
                    poseStack.translate(x, y, z);
                    poseStack.mulPose(Axis.YP.rotationDegrees(-renderManager.camera.getYRot()));
                    poseStack.scale(scale, scale, scale);
                    int outline = Color.BLACK.getRGB();
                    drawRect(poseStack, -20, -1, -26, 75, outline);
                    drawRect(poseStack, 20, -1, 26, 75, outline);
                    drawRect(poseStack, -20, -1, 21, 5, outline);
                    drawRect(poseStack, -20, 70, 21, 75, outline);
                    if (color != 0) {
                        drawRect(poseStack, -21, 0, -25, 74, color);
                        drawRect(poseStack, 21, 0, 25, 74, color);
                        drawRect(poseStack, -21, 0, 24, 4, color);
                        drawRect(poseStack, -21, 71, 25, 74, color);
                    } else {
                        Color startColor = ColorUtils.rainbow(2, 0);
                        Color endColor = ColorUtils.rainbow(2, 1000);
                        drawRect(poseStack, -21, 0, -25, 74, startColor.getRGB());
                        drawRect(poseStack, 21, 0, 25, 74, startColor.getRGB());
                        drawRect(poseStack, -21, 0, 21, 4, endColor.getRGB());
                        drawRect(poseStack, -21, 71, 21, 74, startColor.getRGB());
                    }

                    RenderSystem.enableDepthTest();
                    poseStack.popPose();
            }
        }
    }

    public static void renderPlayerDetailedOutline(
            PoseStack poseStack,
            Player player,
            int color,
            float lineWidth,
            boolean throughWalls
    ) {
        if (player == null) return;
        EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
        Camera camera = renderManager.camera;
        double partialTicks = mc.getFrameTime();

        double x = player.xOld + (player.getX() - player.xOld) * partialTicks - camera.getPosition().x();
        double y = player.yOld + (player.getY() - player.yOld) * partialTicks - camera.getPosition().y();
        double z = player.zOld + (player.getZ() - player.zOld) * partialTicks - camera.getPosition().z();

        float a = (color >> 24 & 0xFF) / 255f;
        float r = (color >> 16 & 0xFF) / 255f;
        float g = (color >> 8 & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        if (player.hurtTime > 0) {
            float hurtProgress = (float) player.hurtTime / 10.0f;
            g *= (1.0f - hurtProgress * 0.8f);
            b *= (1.0f - hurtProgress * 0.8f);
            r = Math.min(1.0f, r + (1.0f - r) * hurtProgress * 0.8f);
        }

        poseStack.pushPose();
        poseStack.translate(x, y, z);

        float yaw = (float) Math.toRadians(-player.getYRot());
        poseStack.mulPose(new Quaternionf().rotationY(yaw));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(lineWidth);

        boolean depthWasEnabled = false;
        if (throughWalls) {
            depthWasEnabled = true;
            RenderSystem.disableDepthTest();
        }

        drawPlayerModelOutline(poseStack, r, g, b, a, player.isCrouching());

        if (throughWalls && depthWasEnabled) {
            RenderSystem.enableDepthTest();
        }
        RenderSystem.lineWidth(1.0f);
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static void drawPlayerModelOutline(
            PoseStack poseStack,
            float r, float g, float b, float a,
            boolean isCrouching
    ) {
        Matrix4f matrix = poseStack.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        // Define player body points
        Vector3f head = new Vector3f(0, isCrouching ? 1.5f : 1.62f, 0);
        Vector3f neck = new Vector3f(0, isCrouching ? 1.35f : 1.42f, 0);
        Vector3f body = new Vector3f(0, isCrouching ? 0.95f : 0.85f, 0);
        Vector3f leftShoulder = new Vector3f(0.18f, isCrouching ? 1.35f : 1.42f, 0);
        Vector3f rightShoulder = new Vector3f(-0.18f, isCrouching ? 1.35f : 1.42f, 0);
        Vector3f leftElbow = new Vector3f(0.28f, isCrouching ? 1.15f : 1.2f, 0.05f);
        Vector3f rightElbow = new Vector3f(-0.28f, isCrouching ? 1.15f : 1.2f, 0.05f);
        Vector3f leftHand = new Vector3f(0.35f, isCrouching ? 0.95f : 0.95f, 0.1f);
        Vector3f rightHand = new Vector3f(-0.35f, isCrouching ? 0.95f : 0.95f, 0.1f);
        Vector3f pelvis = new Vector3f(0, isCrouching ? 0.75f : 0.75f, 0);
        Vector3f leftHip = new Vector3f(0.1f, isCrouching ? 0.75f : 0.75f, 0);
        Vector3f rightHip = new Vector3f(-0.1f, isCrouching ? 0.75f : 0.75f, 0);
        Vector3f leftKnee = new Vector3f(0.13f, isCrouching ? 0.5f : 0.4f, 0.05f);
        Vector3f rightKnee = new Vector3f(-0.13f, isCrouching ? 0.5f : 0.4f, 0.05f);
        Vector3f leftFoot = new Vector3f(0.13f, isCrouching ? 0.15f : 0.05f, 0.1f);
        Vector3f rightFoot = new Vector3f(-0.13f, isCrouching ? 0.15f : 0.05f, 0.1f);



        // Connect head to body
        buffer.vertex(matrix, head.x(), head.y() - 0.18f, head.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, neck.x(), neck.y(), neck.z()).color(r, g, b, a).endVertex();

        // Draw spine
        buffer.vertex(matrix, neck.x(), neck.y(), neck.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, body.x(), body.y(), body.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, body.x(), body.y(), body.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, pelvis.x(), pelvis.y(), pelvis.z()).color(r, g, b, a).endVertex();

        // Draw shoulders
        buffer.vertex(matrix, neck.x(), neck.y(), neck.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, leftShoulder.x(), leftShoulder.y(), leftShoulder.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, neck.x(), neck.y(), neck.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, rightShoulder.x(), rightShoulder.y(), rightShoulder.z()).color(r, g, b, a).endVertex();

        // Draw arms
        buffer.vertex(matrix, leftShoulder.x(), leftShoulder.y(), leftShoulder.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, leftElbow.x(), leftElbow.y(), leftElbow.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, leftElbow.x(), leftElbow.y(), leftElbow.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, leftHand.x(), leftHand.y(), leftHand.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, rightShoulder.x(), rightShoulder.y(), rightShoulder.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, rightElbow.x(), rightElbow.y(), rightElbow.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, rightElbow.x(), rightElbow.y(), rightElbow.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, rightHand.x(), rightHand.y(), rightHand.z()).color(r, g, b, a).endVertex();

        // Draw hips
        buffer.vertex(matrix, pelvis.x(), pelvis.y(), pelvis.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, leftHip.x(), leftHip.y(), leftHip.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, pelvis.x(), pelvis.y(), pelvis.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, rightHip.x(), rightHip.y(), rightHip.z()).color(r, g, b, a).endVertex();

        // Draw legs
        buffer.vertex(matrix, leftHip.x(), leftHip.y(), leftHip.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, leftKnee.x(), leftKnee.y(), leftKnee.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, leftKnee.x(), leftKnee.y(), leftKnee.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, leftFoot.x(), leftFoot.y(), leftFoot.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, rightHip.x(), rightHip.y(), rightHip.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, rightKnee.x(), rightKnee.y(), rightKnee.z()).color(r, g, b, a).endVertex();

        buffer.vertex(matrix, rightKnee.x(), rightKnee.y(), rightKnee.z()).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, rightFoot.x(), rightFoot.y(), rightFoot.z()).color(r, g, b, a).endVertex();

        BufferUploader.drawWithShader(buffer.end());
    }

    public static void renderEntityHealth(PoseStack poseStack, Entity entity) {
        if (entity instanceof LivingEntity) {
            EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();

            // 插值计算实体位置
            double x = entity.xOld + (entity.getX() - entity.xOld) * mc.getFrameTime() - renderManager.camera.getPosition().x();
            double y = entity.yOld + (entity.getY() - entity.yOld) * mc.getFrameTime() - renderManager.camera.getPosition().y();
            double z = entity.zOld + (entity.getZ() - entity.zOld) * mc.getFrameTime() - renderManager.camera.getPosition().z();
            float scale = 0.03F;

            // 禁用深度测试，确保边框可见
            RenderSystem.disableDepthTest();

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            // 使用正确的旋转方式
            float angle = -renderManager.camera.getYRot();
            poseStack.mulPose(new Quaternionf().rotationY((float)Math.toRadians(angle)));
            poseStack.scale(scale, scale, scale);

            // 边框参数
            int height = 63;
            int width = 20;
            int thickness = 2;

            // 绘制边框
            drawRect(poseStack, width-5, 0, width + thickness-2, height, new Color(25, 25, 25).getRGB());

            drawRect(poseStack, width-5, 0, width + thickness-2, (int) (height * (((LivingEntity) entity).getHealth() / ((LivingEntity) entity).getMaxHealth())), new Color(53, 53, 53).getRGB());

            poseStack.popPose();
            RenderSystem.enableDepthTest(); // 恢复深度测试
        }
    }


    public static void renderAdvancedLiquidBounce2DESP(PoseStack poseStack, LivingEntity entity, int color,
                                                       boolean outline, boolean border, float expand,
                                                       boolean fill, boolean healthBar, boolean armorBar,
                                                       boolean nameTag, boolean distance) {
        if (entity == null || mc.player == null || mc.level == null) {
            return;
        }

        EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
        double partialTicks = mc.getFrameTime();

        // 坐标计算
        double x = entity.xOld + (entity.getX() - entity.xOld) * partialTicks - renderManager.camera.getPosition().x();
        double y = entity.yOld + (entity.getY() - entity.yOld) * partialTicks - renderManager.camera.getPosition().y();
        double z = entity.zOld + (entity.getZ() - entity.zOld) * partialTicks - renderManager.camera.getPosition().z();
        float scale = 0.03F;

        RenderSystem.disableDepthTest();
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        float angle = -renderManager.camera.getYRot();
        poseStack.mulPose(new Quaternionf().rotationY((float)Math.toRadians(angle)));
        poseStack.scale(scale, scale, scale);

        // 实体尺寸计算
        var dimensions = entity.getDimensions(entity.getPose());
        int width = (int)(dimensions.width * 40) + (int)(expand * 40);
        int height = (int)(dimensions.height * 40);

        int boxX = -width / 2;
        int boxY = 0;

        // 计算距离（用于颜色渐变）
        double distanceToPlayer = mc.player.distanceTo(entity);
        Color distanceBasedColor = getDistanceBasedColor(color, distanceToPlayer);

        // 绘制填充
        if (fill) {
            int fillColor = (distanceBasedColor.getRGB() & 0x00FFFFFF) | 0x33000000;
            drawRect(poseStack, boxX, boxY, boxX + width, boxY + height, fillColor);
        }

        // 绘制轮廓
        if (outline) {
            renderLiquidBounceOutline(poseStack, boxX, boxY, width, height, distanceBasedColor.getRGB(), border);
        }

        // 绘制血条
        if (healthBar && entity instanceof LivingEntity) {
            renderLiquidBounceHealthBar(poseStack, boxX, boxY, width, height, (LivingEntity) entity);
        }

        // 绘制护甲条
        if (armorBar && entity instanceof Player) {
            renderLiquidBounceArmorBar(poseStack, boxX, boxY, width, height, (Player) entity);
        }

        poseStack.popPose();
        RenderSystem.enableDepthTest();
    }

    private static void renderLiquidBounceOutline(PoseStack poseStack, int x, int y, int width, int height, int color, boolean border) {
        int outlineThickness = 1;
        int borderThickness = border ? 2 : 0;

        if (border) {
            // 黑色外边框
            drawRect(poseStack, x - borderThickness, y - borderThickness,
                    x + width + borderThickness, y, Color.BLACK.getRGB());
            drawRect(poseStack, x - borderThickness, y + height,
                    x + width + borderThickness, y + height + borderThickness, Color.BLACK.getRGB());
            drawRect(poseStack, x - borderThickness, y - borderThickness,
                    x, y + height + borderThickness, Color.BLACK.getRGB());
            drawRect(poseStack, x + width, y - borderThickness,
                    x + width + borderThickness, y + height + borderThickness, Color.BLACK.getRGB());
        }

        // 彩色内边框
        int innerOffset = border ? borderThickness : 0;
        drawRect(poseStack, x - innerOffset, y - innerOffset,
                x + width + innerOffset, y - innerOffset + outlineThickness, color);
        drawRect(poseStack, x - innerOffset, y + height + innerOffset - outlineThickness,
                x + width + innerOffset, y + height + innerOffset, color);
        drawRect(poseStack, x - innerOffset, y - innerOffset,
                x - innerOffset + outlineThickness, y + height + innerOffset, color);
        drawRect(poseStack, x + width + innerOffset - outlineThickness, y - innerOffset,
                x + width + innerOffset, y + height + innerOffset, color);
    }


    private static void renderLiquidBounceHealthBar(PoseStack poseStack, int boxX, int boxY, int boxWidth, int boxHeight, LivingEntity entity) {
        float healthPercentage = entity.getHealth() / entity.getMaxHealth();
        healthPercentage = Math.max(0, Math.min(healthPercentage, 1f));

        int healthBarWidth = 2;
        int healthBarHeight = boxHeight;
        int healthBarX = boxX - 5;
        int healthBarY = boxY;

        // 背景
        drawRect(poseStack, healthBarX - 1, healthBarY - 1,
                healthBarX + healthBarWidth + 1, healthBarY + healthBarHeight + 1, Color.BLACK.getRGB());

        // 计算渐变颜色
        Color healthColor;
        if (healthPercentage > 0.7f) {
            float factor = (healthPercentage - 0.7f) / 0.3f;
            healthColor = new Color((int)(255 * (1 - factor)), 255, 0);
        } else if (healthPercentage > 0.3f) {
            float factor = (healthPercentage - 0.3f) / 0.4f;
            healthColor = new Color(255, (int)(255 * factor), 0);
        } else {
            healthColor = new Color(255, 0, 0);
        }

        // 填充血条
        int healthFillHeight = (int)(healthBarHeight * healthPercentage);
        drawRect(poseStack, healthBarX, healthBarY + healthBarHeight - healthFillHeight,
                healthBarX + healthBarWidth, healthBarY + healthBarHeight, healthColor.getRGB());
    }

    private static void renderLiquidBounceArmorBar(PoseStack poseStack, int boxX, int boxY, int boxWidth, int boxHeight, Player player) {
        int armorValue = player.getArmorValue();
        if (armorValue <= 0) return;

        float armorPercentage = Math.min(armorValue / 20.0f, 1.0f);

        int armorBarWidth = 2;
        int armorBarHeight = boxHeight;
        int armorBarX = boxX + boxWidth + 3;
        int armorBarY = boxY;

        // 背景
        drawRect(poseStack, armorBarX - 1, armorBarY - 1,
                armorBarX + armorBarWidth + 1, armorBarY + armorBarHeight + 1, Color.BLACK.getRGB());

        // 护甲颜色（蓝色渐变）
        Color armorColor = new Color(0, (int)(100 + 155 * armorPercentage), 255);

        // 填充护甲条
        int armorFillHeight = (int)(armorBarHeight * armorPercentage);
        drawRect(poseStack, armorBarX, armorBarY + armorBarHeight - armorFillHeight,
                armorBarX + armorBarWidth, armorBarY + armorBarHeight, armorColor.getRGB());
    }


    private static Color getDistanceBasedColor(int baseColor, double distance) {
        float alphaMultiplier = (float)Math.max(0.3, 1.0 - (distance / 64.0));
        int alpha = (int)(((baseColor >> 24) & 0xFF) * alphaMultiplier);
        int red = (baseColor >> 16) & 0xFF;
        int green = (baseColor >> 8) & 0xFF;
        int blue = baseColor & 0xFF;

        return new Color(red, green, blue, alpha);
    }



}
