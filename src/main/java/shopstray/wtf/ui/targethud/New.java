package shopstray.wtf.ui.targethud;

import shopstray.wtf.Naven;
import shopstray.wtf.ui.hud.impl.EditColor;
import shopstray.wtf.utils.ColorUtils;
import shopstray.wtf.utils.RenderUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.renderer.Fonts;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.awt.*;

public class New {
    private static long lastUpdateTime = System.currentTimeMillis();
    private static LivingEntity currentTarget = null;
    private static LivingEntity displayTarget = null;
    private static float easingHealth = 0f;

    private static boolean isAnimating = false;
    private static boolean isOpening = false;
    private static long animationStartTime = 0;
    private static float animationProgress = 0f;

    //动画时间
    private static final long ANIMATION_DURATION = 500L;

    public static void drawTargetInfo(PoseStack poseStack, @Nullable LivingEntity target, int x, int y) {
        // 更新目标状态
        updateTargetState(target);

        // 如果没有目标且不在动画中，直接返回不绘制
        if (displayTarget == null && !isAnimating) {
            return;
        }

        // 血量
        int health = displayTarget != null ? (int) displayTarget.getHealth() : 0;
        float maxHealth = displayTarget != null ? displayTarget.getMaxHealth() : 20;

        // 更新缓动血量
        updateEasingHealth(health, maxHealth);

        // 名字
        final String name = displayTarget != null ? displayTarget.getName().getString() : "Player";

        // 宽度
        int width = displayTarget != null ? (int) Math.max(140, Fonts.harmony.getWidth(displayTarget.getName().getString(), 0.35) + 50) : 140;
        float barWidth = width - 50;

        poseStack.pushPose();
        applyAnimationTransform(poseStack, x, y, width);

        // 绘制背景
        float bgAlpha = animationProgress * 0.9f;
        RoundedUtils.drawRoundedRect(poseStack, x, y, width, 40, 0, new Color(0, 0, 0, (int)(60 * bgAlpha)));

        // 绘制头像
        try {
            if (displayTarget != null && displayTarget instanceof AbstractClientPlayer) {
                AbstractClientPlayer player = (AbstractClientPlayer) displayTarget;
                RenderUtils.drawPlayerHead(poseStack, x + 7, y + 7, 26, 26, player);
            } else {
                RoundedUtils.drawRoundedRect(poseStack, x + 6, y + 6, 28, 28, 0,
                        new Color(0, 0, 0, (int)(255 * animationProgress)));
            }
        } catch (Exception e) {
            RoundedUtils.drawRoundedRect(poseStack, x + 6, y + 6, 28, 28, 0,
                    new Color(0, 0, 0, (int)(255 * animationProgress)));
        }

        // 绘制文字
        Color textColor = new Color(200, 200, 200, (int)(255 * animationProgress));
        Fonts.harmony.render(poseStack, name, x + 40, y + 5, textColor, false, 0.35);
        Fonts.harmony.render(poseStack, String.valueOf(health), x + 40, y + 18, textColor, false, 0.35);
        Fonts.ico.render(poseStack, "a", x + Fonts.harmony.getWidth(String.valueOf(health), 0.35) + 42, y + 17,
                new Color(100, 100, 100, (int)(255 * animationProgress)), false, 0.35);

        EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
        Color color1 = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);
        Color color2 = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 300, 75, 2);

        // 绘制平滑血条
        drawSmoothHealthBar(
                poseStack,
                x + 40,
                y + 30,
                barWidth,
                4,
                maxHealth,
                new Color(0, 0, 0, (int)(30 * animationProgress)),
                color1,
                color2
        );

        poseStack.popPose();
    }

    private static void updateTargetState(@Nullable LivingEntity target) {
        long currentTime = System.currentTimeMillis();

        // 如果目标状态发生变化
        if (target != currentTarget) {
            // 记录新目标
            currentTarget = target;

            if (target != null) {
                // 有新目标 - 开始开启动画
                isAnimating = true;
                isOpening = true;
                animationStartTime = currentTime;
                displayTarget = target;
            } else {
                // 目标消失 - 开始关闭动画
                isAnimating = true;
                isOpening = false;
                animationStartTime = currentTime;
                // 注意：displayTarget 保持不变，用于关闭动画期间的显示
            }
        }

        // 更新动画进度
        updateAnimationProgress(currentTime);
    }

    private static void updateAnimationProgress(long currentTime) {
        if (!isAnimating) {
            return;
        }

        long elapsed = currentTime - animationStartTime;
        float progress = Math.min(elapsed / (float)ANIMATION_DURATION, 1.0f);

        if (isOpening) {
            // 开启动画
            animationProgress = easeOutCubic(progress);
            if (progress >= 1.0f) {
                isAnimating = false;
                animationProgress = 1.0f;
            }
        } else {
            // 关闭动画
            animationProgress = 1.0f - easeInCubic(progress);
            if (progress >= 1.0f) {
                isAnimating = false;
                animationProgress = 0f;
                displayTarget = null;
                easingHealth = 0f;
            }
        }
    }

    private static void applyAnimationTransform(PoseStack poseStack, int x, int y, int width) {
        if (isAnimating) {
            // 缩放动画：从左上角缩放
            float scale = animationProgress;
            poseStack.translate(x, y, 0);
            poseStack.scale(scale, scale, 1.0f);
            poseStack.translate(-x, -y, 0);
        }
    }

    // 缓动函数 - 三次方缓动
    private static float easeOutCubic(float x) {
        return (float) (1 - Math.pow(1 - x, 3));
    }

    private static float easeInCubic(float x) {
        return x * x * x;
    }

    private static void drawSmoothHealthBar(PoseStack poseStack, float x, float y, float width, float height, float maxHealth, Color bgColor, Color barColor1, Color barColor2) {
        RoundedUtils.drawGradientRectL2R(poseStack, x, y, width, height, bgColor.getRGB(), bgColor.getRGB());
        float healthPercent = easingHealth / maxHealth;
        float barWidth = Math.min(healthPercent * width, width);
        RoundedUtils.drawGradientRectL2R(poseStack, x, y, barWidth, height, barColor1.getRGB(), barColor2.getRGB());
    }

    private static void updateEasingHealth(float targetHealth, float maxHealth) {
        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;

        float changeAmount = Math.abs(easingHealth - targetHealth);
        float baseSpeed = 0.02f;
        float speed = baseSpeed * deltaTime;

        if (changeAmount > 5) {
            speed *= 2.0f;
        } else if (changeAmount > 2) {
            speed *= 1.5f;
        }

        if (Math.abs(easingHealth - targetHealth) < 0.1) {
            easingHealth = targetHealth;
        } else if (easingHealth > targetHealth) {
            easingHealth -= Math.min(speed * 1.2f, easingHealth - targetHealth);
        } else {
            easingHealth += Math.min(speed, targetHealth - easingHealth);
        }
        easingHealth = Math.min(easingHealth, maxHealth);
    }
}