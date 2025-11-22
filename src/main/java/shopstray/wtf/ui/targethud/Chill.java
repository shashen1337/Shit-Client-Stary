package shopstray.wtf.ui.targethud;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import shopstray.wtf.Naven;
import shopstray.wtf.ui.hud.impl.EditColor;
import shopstray.wtf.ui.hud.impl.TargetHud;
import shopstray.wtf.utils.RenderUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.renderer.Fonts;

import javax.annotation.Nullable;
import java.awt.*;

public class Chill {
    private static long lastUpdateTime = System.currentTimeMillis();
    private static LivingEntity lastTarget;
    private static float easingHealth = 0f;

    public static void drawTargetInfo(PoseStack poseStack, @Nullable LivingEntity target, int x, int y) {
        EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
        if (target != null) {
            lastTarget = target;
        }

        // 名字
        final String name = target != null ? target.getName().getString() : "Player";

        // 血量
        float health = target != null ? target.getHealth() : 0;
        float maxHealth = target != null ? target.getMaxHealth() : 20;

        // 更新缓动血量动画
        updateEasingHealth(health);

        // 计算宽度
        float tWidth = Math.max(45F + Math.max(Fonts.boldharmony.getWidth(name, 0.35f), Fonts.boldharmony.getWidth(String.format("%.2f", health), 0.35f)), 120F);

        poseStack.pushPose();

        // 背景
        RoundedUtils.drawGradientRectL2R(poseStack, x, y - 1, tWidth, 1, editColor.getFirstColor().getRGB(), editColor.getSecondColor().getRGB());
        RoundedUtils.drawRoundedRect(poseStack, x, y, tWidth, 48F, 0, new Color(23, 23, 23));

        // 头像
        if (target != null) {
            try {
                AbstractClientPlayer player = (AbstractClientPlayer) target;
                RenderUtils.drawPlayerHead(poseStack, x + 4, y + 4, 30, 30, player);
            } catch (Exception e) {
                RoundedUtils.drawRoundedRect(poseStack, x + 6, y + 6, 30, 30, 0, Color.BLACK);
            }
        } else {
            RoundedUtils.drawRoundedRect(poseStack, x + 6, y + 6, 30, 30, 0, Color.BLACK);
        }

        // 名字和血量
        Fonts.boldharmony.render(poseStack, name, x + 38F, y + 5F, new Color(200, 200, 200, 255), false, 0.35f);

        Fonts.opensans.render(
                poseStack,
                String.valueOf(health), // 使用缓动的血量值
                x + 38F,
                y + 17F,
                new Color(200, 200, 200, 255),
                false,
                0.35f
        );

        // 绘制血条背景
        RoundedUtils.drawRoundedRect(poseStack, x + 4, y + 38, tWidth - 8, 6, 0, new Color(0, 0, 0, 100));

        Color barColor;
        float healthPercent = easingHealth / maxHealth; // 使用缓动的血量值计算百分比

        if (healthPercent > 0.66f) {
            // 血量高 - 绿色
            barColor = new Color(30, 220, 30);
        } else if (healthPercent > 0.33f) {
            // 血量中等 - 黄色
            barColor = new Color(220, 220, 30);
        } else {
            // 血量低 - 红色
            barColor = new Color(220, 30, 30);
        }

        // 获取HUD颜色或使用上面计算的颜色
        Color finalBarColor = barColor;

        // 绘制血条
        RoundedUtils.drawGradientRectL2R(poseStack, x + 4, y + 38, (easingHealth / maxHealth) * (tWidth - 8), 6, editColor.getFirstColor().getRGB(), editColor.getSecondColor().getRGB());

        // 结束绘制
        poseStack.popPose();
    }

    /**
     * 更新缓动动画血量值
     */
    private static void updateEasingHealth(float targetHealth) {
        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;

        float changeAmount = Math.abs(easingHealth - targetHealth);
        float baseSpeed = 0.02f; // 基础速度
        float speed = baseSpeed * deltaTime; // 根据时间差缩放速度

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
    }
}
