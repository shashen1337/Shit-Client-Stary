package shopstray.wtf.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import java.awt.*;
import static com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR;

public class RoundedUtils {

    public static void drawGradientRectL2R3C(PoseStack poseStack, float x, float y, float width, float height, int startColor, int middleColor, int endColor) {
        drawThreeColorGradientRect(poseStack, x, y, x + width, y + height, startColor, middleColor, endColor);
    }

    public static void drawThreeColorGradientRect(PoseStack poseStack, float left, float top, float right, float bottom,
                                                  int startColor, int middleColor, int endColor) {
        Matrix4f matrix = poseStack.last().pose();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 提取起始颜色的 RGBA 分量
        float startAlpha = (float) (startColor >> 24 & 255) / 255.0F;
        float startRed = (float) (startColor >> 16 & 255) / 255.0F;
        float startGreen = (float) (startColor >> 8 & 255) / 255.0F;
        float startBlue = (float) (startColor & 255) / 255.0F;

        // 提取中间颜色的 RGBA 分量
        float middleAlpha = (float) (middleColor >> 24 & 255) / 255.0F;
        float middleRed = (float) (middleColor >> 16 & 255) / 255.0F;
        float middleGreen = (float) (middleColor >> 8 & 255) / 255.0F;
        float middleBlue = (float) (middleColor & 255) / 255.0F;

        // 提取结束颜色的 RGBA 分量
        float endAlpha = (float) (endColor >> 24 & 255) / 255.0F;
        float endRed = (float) (endColor >> 16 & 255) / 255.0F;
        float endGreen = (float) (endColor >> 8 & 255) / 255.0F;
        float endBlue = (float) (endColor & 255) / 255.0F;

        // 计算中间位置
        float midX = left + (right - left) / 2.0F;

        // 开始绘制
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        // 第一部分：从左到中间的渐变（从 startColor 到 middleColor）
        // 左上角（使用 startColor）
        bufferBuilder.vertex(matrix, left, top, 0.0F)
                .color(startRed, startGreen, startBlue, startAlpha)
                .endVertex();

        // 左下角（使用 startColor）
        bufferBuilder.vertex(matrix, left, bottom, 0.0F)
                .color(startRed, startGreen, startBlue, startAlpha)
                .endVertex();

        // 左下中角（使用 middleColor）
        bufferBuilder.vertex(matrix, midX, bottom, 0.0F)
                .color(middleRed, middleGreen, middleBlue, middleAlpha)
                .endVertex();

        // 左上中角（使用 middleColor）
        bufferBuilder.vertex(matrix, midX, top, 0.0F)
                .color(middleRed, middleGreen, middleBlue, middleAlpha)
                .endVertex();

        // 第二部分：从中间到右边的渐变（从 middleColor 到 endColor）
        // 左上中角（使用 middleColor）
        bufferBuilder.vertex(matrix, midX, top, 0.0F)
                .color(middleRed, middleGreen, middleBlue, middleAlpha)
                .endVertex();

        // 左下中角（使用 middleColor）
        bufferBuilder.vertex(matrix, midX, bottom, 0.0F)
                .color(middleRed, middleGreen, middleBlue, middleAlpha)
                .endVertex();

        // 右下角（使用 endColor）
        bufferBuilder.vertex(matrix, right, bottom, 0.0F)
                .color(endRed, endGreen, endBlue, endAlpha)
                .endVertex();

        // 右上角（使用 endColor）
        bufferBuilder.vertex(matrix, right, top, 0.0F)
                .color(endRed, endGreen, endBlue, endAlpha)
                .endVertex();

        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.disableBlend();
    }

    public static void drawGradientRectL2R(PoseStack poseStack, float x, float y, float width, float height, int startColor, int endColor) {
        drawGradientRect2(poseStack, x, y, x + width, y + height, startColor, endColor);
    }

    public static void drawGradientRect2(PoseStack poseStack, float left, float top, float right, float bottom, int startColor, int endColor) {
        Matrix4f matrix = poseStack.last().pose();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 提取颜色的 RGBA 分量
        float startAlpha = (float) (startColor >> 24 & 255) / 255.0F;
        float startRed = (float) (startColor >> 16 & 255) / 255.0F;
        float startGreen = (float) (startColor >> 8 & 255) / 255.0F;
        float startBlue = (float) (startColor & 255) / 255.0F;

        float endAlpha = (float) (endColor >> 24 & 255) / 255.0F;
        float endRed = (float) (endColor >> 16 & 255) / 255.0F;
        float endGreen = (float) (endColor >> 8 & 255) / 255.0F;
        float endBlue = (float) (endColor & 255) / 255.0F;

        // 绘制渐变矩形（从左到右）
        bufferBuilder.begin(VertexFormat.Mode.QUADS, POSITION_COLOR);

        // 左上角（使用 startColor）
        bufferBuilder.vertex(matrix, left, top, 0.0F)
                .color(startRed, startGreen, startBlue, startAlpha)
                .endVertex();

        // 左下角（使用 startColor）
        bufferBuilder.vertex(matrix, left, bottom, 0.0F)
                .color(startRed, startGreen, startBlue, startAlpha)
                .endVertex();

        // 右下角（使用 endColor）
        bufferBuilder.vertex(matrix, right, bottom, 0.0F)
                .color(endRed, endGreen, endBlue, endAlpha)
                .endVertex();

        // 右上角（使用 endColor）
        bufferBuilder.vertex(matrix, right, top, 0.0F)
                .color(endRed, endGreen, endBlue, endAlpha)
                .endVertex();

        BufferUploader.drawWithShader(bufferBuilder.end());

        RenderSystem.disableBlend();
    }

    public static void drawRoundedRect(PoseStack poseStack, double x, double y, double width, double height, double radius, Color color) {
        renderRoundedQuad(poseStack, color, x, y, x + width, y + height, radius, 128); // 进一步增加采样数
    }

    public static void renderRoundedQuad(PoseStack matrices, Color c, double fromX, double fromY, double toX, double toY, double radius, double samples) {
        setupRender();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        renderRoundedQuadInternal(matrices.last().pose(), c.getRed() / 255f, c.getGreen() / 255f, c.getBlue() / 255f, c.getAlpha() / 255f, fromX, fromY, toX, toY, radius, samples);
        endRender();
    }

    public static void renderRoundedQuadInternal(Matrix4f matrix, float cr, float cg, float cb, float ca, double fromX, double fromY, double toX, double toY, double radius, double samples) {
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

        if (toX - fromX < radius) {
            toX = fromX + radius;
        }

        if (toY - fromY < radius) {
            toY = fromY + radius;
        }

        double[][] map = new double[][]{
                new double[]{toX - radius, toY - radius, radius},
                new double[]{toX - radius, fromY + radius, radius},
                new double[]{fromX + radius, fromY + radius, radius},
                new double[]{fromX + radius, toY - radius, radius}
        };

        for (int i = 0; i < 4; i++) {
            double[] current = map[i];
            double rad = current[2];

            for (double r = i * 90d; r < (360 / 4d + i * 90d); r += (90 / samples)) {
                float rad1 = (float) Math.toRadians(r);
                float sin = (float) (Math.sin(rad1) * rad);
                float cos = (float) (Math.cos(rad1) * rad);

                bufferBuilder.vertex(matrix, (float) current[0] + sin, (float) current[1] + cos, 0.0F).color(cr, cg, cb, ca).endVertex();
            }

            float rad1 = (float) Math.toRadians((360 / 4d + i * 90d));
            float sin = (float) (Math.sin(rad1) * rad);
            float cos = (float) (Math.cos(rad1) * rad);

            bufferBuilder.vertex(matrix, (float) current[0] + sin, (float) current[1] + cos, 0.0F).color(cr, cg, cb, ca).endVertex();
        }

        BufferUploader.drawWithShader(bufferBuilder.end());
    }

    //old 圆角绘制
    public static void drawRoundedRectangle(PoseStack poseStack, float x, float y, float w, float h, float radius, int color, int index) {
        // 根据 index 值选择绘制的样式
        switch (index) {
            case -1:
                drawRectangle(poseStack, x, y, w, h, color); // 普通矩形
                break;
            case 0:
                // 绘制包含四个圆角的矩形
                drawRectangle(poseStack, x + radius, y + radius, w - radius * 2, h - radius * 2, color);
                drawRectangle(poseStack, x + radius, y, w - radius * 2, radius, color);
                drawRectangle(poseStack, x + w - radius, y + radius, radius, h - radius * 2, color);
                drawRectangle(poseStack, x + radius, y + h - radius, w - radius * 2, radius, color);
                drawRectangle(poseStack, x, y + radius, radius, h - radius * 2, color);
                drawCircle(poseStack, x + radius, y + radius, radius, 180, 270, color);
                drawCircle(poseStack, x + w - radius, y + radius, radius, 270, 360, color);
                drawCircle(poseStack, x + radius, y + h - radius, radius, 90, 180, color);
                drawCircle(poseStack, x + w - radius, y + h - radius, radius, 0, 90, color);
                break;
            case 1:
                // 绘制顶部和圆角矩形
                drawRectangle(poseStack, x + radius, y, w - radius * 2, radius, color);
                drawRectangle(poseStack, x, y + radius, w, h - radius, color);
                drawCircle(poseStack, x + radius, y + radius, radius, 180, 270, color);
                drawCircle(poseStack, x + w - radius, y + radius, radius, 270, 360, color);
                break;
            case 2:
                // 绘制底部圆角矩形
                drawRectangle(poseStack, x, y, w, h - radius, color);
                drawRectangle(poseStack, x + radius, y + h - radius, w - radius * 2, radius, color);
                drawCircle(poseStack, x + radius, y + h - radius, radius, 90, 180, color);
                drawCircle(poseStack, x + w - radius, y + h - radius, radius, 0, 90, color);
                break;
            case 3:
                // 绘制底部圆角矩形（无顶部圆角）
                drawRectangle(poseStack, x, y, w, h - radius, color);
                drawRectangle(poseStack, x + radius, y + h - radius, w - radius * 2, radius, color);
                break;
            default:
                // 默认情况下不做任何处理，可以选择记录日志或进行异常处理
                break;
        }
    }

    public static void drawRectangle(PoseStack poseStack, float x, float y, float width, float height, int color) {
        float endX = x + width;
        float endY = y + height;

        drawQuads(poseStack, x, endY, endX, endY, endX, y, x, y, color);
    }

    public static void drawCircle(PoseStack poseStack, float x, float y, float r, int startAngle, int endAngle, int color) {
        // 获取颜色的 RGBA 分量
        float[] rgba = getColorComponents(color);
        float red = rgba[0], green = rgba[1], blue = rgba[2], alpha = rgba[3];

        // 启用混合，设置颜色和着色器
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(red, green, blue, alpha);

        // 获取 BufferBuilder 用于绘制
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        Matrix4f matrix = poseStack.last().pose();

        // 开始绘制圆形
        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, POSITION_COLOR);
        bufferBuilder.vertex(matrix, x, y, 0.0F).color(red, green, blue, alpha).endVertex(); // 圆心

        // 绘制圆弧部分
        for (int i = startAngle; i <= endAngle; i++) {
            float angle = (float) (i * Math.PI / 180.0); // 角度转弧度
            float dx = (float) (Math.cos(angle) * r); // 计算 x 偏移量
            float dy = (float) (Math.sin(angle) * r); // 计算 y 偏移量
            bufferBuilder.vertex(matrix, x + dx, y + dy, 0.0F).color(red, green, blue, alpha).endVertex(); // 绘制圆弧上的每个点
        }
        BufferUploader.drawWithShader(bufferBuilder.end());

        // 禁用混合
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    public static void drawQuads(PoseStack poseStack, float x, float y, float x2, float y2, float x3, float y3, float x4, float y4, int color1, int color2, int color3, int color4) {
        // 启用混合
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        // 注意：移除了 setShaderColor，因为我们要使用顶点颜色

        // 获取 BufferBuilder 用于绘制
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        Matrix4f matrix = poseStack.last().pose();

        // 将颜色整数转换为浮点数组
        float[] col1 = getColorComponents(color1);
        float[] col2 = getColorComponents(color2);
        float[] col3 = getColorComponents(color3);
        float[] col4 = getColorComponents(color4);

        // 开始绘制矩形，每个顶点使用不同的颜色
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix, x, y, 0.0F).color(col1[0], col1[1], col1[2], col1[3]).endVertex();
        bufferBuilder.vertex(matrix, x2, y2, 0.0F).color(col2[0], col2[1], col2[2], col2[3]).endVertex();
        bufferBuilder.vertex(matrix, x3, y3, 0.0F).color(col3[0], col3[1], col3[2], col3[3]).endVertex();
        bufferBuilder.vertex(matrix, x4, y4, 0.0F).color(col4[0], col4[1], col4[2], col4[3]).endVertex();
        BufferUploader.drawWithShader(bufferBuilder.end());

        // 禁用混合并重置颜色
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
    }

    // 保留原有单色方法
    public static void drawQuads(PoseStack poseStack, float x, float y, float x2, float y2, float x3, float y3, float x4, float y4, int color) {
        drawQuads(poseStack, x, y, x2, y2, x3, y3, x4, y4, color, color, color, color);
    }

    // 工具方法：将颜色整数转换为 RGBA 浮点数组
    private static float[] getColorComponents(int color) {
        return new float[] {
                (float) (color >> 16 & 0xFF) / 255.0f,
                (float) (color >> 8 & 0xFF) / 255.0f,
                (float) (color & 0xFF) / 255.0f,
                (float) (color >> 24 & 0xFF) / 255.0f
        };
    }

    public static void setupRender() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    public static void endRender() {
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
