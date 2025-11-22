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

public class Loratadine {
    private static long lastUpdateTime = System.currentTimeMillis();
    private static LivingEntity lastTarget;
    private static float easingHealth = 0f;

    public static void drawTargetInfo(PoseStack poseStack, @Nullable LivingEntity target, int x, int y) {
        EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
        Color color = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);

        if (target != null) {
            lastTarget = target;
        }

        if (lastTarget != null && target == null) {
            target = lastTarget;
        }

        // 血量
        int health = target != null ? (int) target.getHealth() : 0;
        float maxHealth = target != null ? target.getMaxHealth() : 20;

        // 盔甲
        int armor = target != null ? target.getArmorValue() : 5;

        // 更新缓动血量
        updateEasingHealth(health, maxHealth);

        // 名字
        final String name = target != null ? target.getName().getString() : "Player";

        // 宽度
        int width = target != null ? (int) Math.max(140, Fonts.boldharmony.getWidth(target.getName().getString(), 0.35f) + 50) : 140;
        float barWidth = width - 60;

        poseStack.pushPose();

        // 绘制背景
        RoundedUtils.drawRoundedRect(poseStack, x, y, width, 40, 2, new Color(31, 30, 29));

        // 绘制头像
        try {
            if (target != null) {
                AbstractClientPlayer player = (AbstractClientPlayer) target;
                RenderUtils.drawPlayerHead(poseStack, x + 7, y + 7, 26, 26, player);
            } else {
                RoundedUtils.drawRoundedRect(poseStack, x + 6, y + 6, 28, 28, 6, Color.BLACK);
            }
        } catch (Exception e) {
            RoundedUtils.drawRoundedRect(poseStack, x + 6, y + 6, 28, 28, 6, Color.BLACK);
        }

        // 绘制Target Name
        Fonts.boldharmony.render(poseStack, name, x + 41, y + 4, new Color(200, 200, 200, 255), false, 0.35f);

        // 绘制血量图标
        Fonts.ico.render(poseStack, "s", x + 41, y + 17, color, false, 0.25f);

        // 绘制盔甲图标
        Fonts.ico.render(poseStack, "r", x + 41, y + 28.5F, Color.WHITE, false, 0.25f);

        // 绘制血条
        Color healthBgColor = new Color(70, 70, 70);
        Color healthColor = editColor.getFirstColor();
        Color healthGradientColor = editColor.getSecondColor();

        drawSmoothArmorBar(
                poseStack,
                x + 50,
                y + 18.5F,
                barWidth,
                3,
                easingHealth,
                maxHealth,
                healthBgColor,
                healthColor,
                healthGradientColor
        );

        // 绘制盔甲条
        drawSmoothArmorBar(
                poseStack,
                x + 50,
                y + 30,
                barWidth,
                3,
                armor,
                20,
                new Color(70, 70, 70),
                Color.WHITE
        );

        // 结束绘制
        poseStack.popPose();
    }

    // 新增一个支持渐变的平滑血条绘制方法
    private static void drawSmoothArmorBar(PoseStack poseStack, float x, float y, float width, float height, float health, float maxHealth, Color bgColor, Color barColor, Color gradientColor) {
        RoundedUtils.drawRectangle(poseStack, x, y, width, height, bgColor.getRGB());
        float healthPercent = Math.min(easingHealth / maxHealth, 1);
        float barWidth = healthPercent * width;

        if (gradientColor != null) {
            RoundedUtils.drawGradientRectL2R(poseStack, x, y, barWidth, height, barColor.getRGB(), gradientColor.getRGB());
        } else {
            RoundedUtils.drawRectangle(poseStack, x, y, barWidth, height, barColor.getRGB());
        }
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

    /**
     * 绘制平滑血条
     */
    private static void drawSmoothArmorBar(PoseStack poseStack, float x, float y, float width, float height, float armor, float maxHealth, Color bgColor, Color barColor) {
        RoundedUtils.drawRoundedRect(poseStack, x, y, width, height, 0, bgColor);
        float healthPercent = armor / maxHealth;
        float barWidth = Math.min(healthPercent * width, width);

        RoundedUtils.drawRoundedRect(poseStack, x, y, barWidth, height, 0, barColor);
    }
}
