package shopstray.wtf.ui.targethud;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import shopstray.wtf.utils.RenderUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.renderer.Fonts;

import javax.annotation.Nullable;
import java.awt.*;

public class Modern {
    private static long lastUpdateTime = System.currentTimeMillis();
    private static LivingEntity lastTarget;
    private static float easingHealth = 0f;

    public static void drawTargetInfo(PoseStack poseStack, @Nullable LivingEntity target, int x, int y) {

        if (target != null) {
            lastTarget = target;
        }

        // 血量
        int health = target != null ? (int) target.getHealth() : 0;
        float maxHealth = target != null ? target.getMaxHealth() : 20;
        float healthPresent = target != null ? health / target.getMaxHealth() : 0;

        // 更新缓动血量
        updateEasingHealth(health, maxHealth);

        // 名字
        final String name = target != null ? target.getName().getString() : "Player";

        // 宽度
        float width = Fonts.boldharmony.getWidth(name, 0.35f) + 75;
        float presentWidth = Math.min(healthPresent, 1) * width;

        // 动画
        poseStack.pushPose();

        // 绘制背景
        RoundedUtils.drawRectangle(poseStack, x, y, width, 40, new Color(0, 0, 0, 100).getRGB());
        RoundedUtils.drawRectangle(poseStack, x, y, presentWidth, 40, new Color(230, 230, 230, 100).getRGB());

        // 垂直血条指示
        Color healthColor = healthPresent > 0.5 ? new Color(63, 157, 4, 150) :
                (healthPresent > 0.25 ? new Color(255, 144, 2, 150) : new Color(168, 1, 1, 150));
        RoundedUtils.drawRectangle(poseStack, x, y + 12.5f, 3, 15, healthColor.getRGB());

        // 绘制头像
        try {
            if (target != null) {
                AbstractClientPlayer player = (AbstractClientPlayer) target;
                RenderUtils.drawPlayerHead(poseStack, x + 7, y + 7, 26, 26, player);
            } else {
                RoundedUtils.drawRectangle(poseStack, x + 6, y + 6, 28, 28, Color.BLACK.getRGB());
            }
        } catch (Exception e) {
            RoundedUtils.drawRectangle(poseStack, x + 6, y + 6, 28, 28, Color.BLACK.getRGB());
        }

        // 绘制文字
        Fonts.boldharmony.render(poseStack, name, x + 40, y + 7, new Color(200, 200, 200, 255), false, 0.35f);
        Fonts.boldharmony.render(poseStack, health + " HP", x + 40, y + 22, new Color(200, 200, 200, 255), false, 0.35f);

        // 绘制物品
        if (target != null && !target.getMainHandItem().isEmpty()) {
            RenderUtils.renderItemIcon(poseStack, x + Fonts.boldharmony.getWidth(name, .35f) + 50, y + 12, target.getMainHandItem());
        } else {
            Fonts.boldharmony.render(poseStack, "?", x + Fonts.boldharmony.getWidth(name, .35f) + 55, y + 11, new Color(200, 200, 200, 255), false, 0.35f);
        }

        // 结束绘制
        poseStack.popPose();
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
