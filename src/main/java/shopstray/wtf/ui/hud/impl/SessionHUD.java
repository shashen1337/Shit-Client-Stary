package shopstray.wtf.ui.hud.impl;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.ColorUtils;
import shopstray.wtf.utils.RenderUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;

import java.awt.*;

@ModuleInfo(
        name = "SessionHUD",
        CNname = "玩家信息",
        description = "Render Player Session hud",
        category = Category.HUD
)
public class SessionHUD extends Module {
    public FloatValue xPos = ValueBuilder.create(this, "X")
            .setDefaultFloatValue(100F)
            .setFloatStep(1F)
            .setMinFloatValue(0F)
            .setMaxFloatValue(2000F)
            .build()
            .getFloatValue();

    public FloatValue yPos = ValueBuilder.create(this, "Y")
            .setDefaultFloatValue(100F)
            .setFloatStep(1F)
            .setMinFloatValue(0F)
            .setMaxFloatValue(2000F)
            .build()
            .getFloatValue();
    private long startTime;

    // 为EditHUD添加的方法 - 获取X坐标
    public float getX() {
        return xPos.getCurrentValue();
    }

    // 为EditHUD添加的方法 - 获取Y坐标
    public float getY() {
        return yPos.getCurrentValue();
    }

    // 为EditHUD添加的方法 - 设置位置
    public void setPosition(float x, float y) {
        xPos.setCurrentValue(x);

        yPos.setCurrentValue(y);
    }

    @Override
    public void onEnable() {
        this.resetTimer();
    }

    @EventTarget
    public void onShader(EventShader e) {
        PoseStack poseStack = e.getStack();

        float x = 1 * getX();
        float y = 1 * getY();
        LocalPlayer player = mc.player;

        float fontX = Fonts.harmony.getWidth(player.getName().getString(), 0.4f);

        //绘制背景圆角矩形
        RoundedUtils.drawRoundedRect(poseStack, (float) x, (float) y, (float) 190 - 60 + fontX, (float) 68, 2.0F, new Color(0, 0, 0, 91));

//        //获取主题颜色
//        EditColor editColor = (EditColor) Client.getInstance().getModuleManager().getModule(EditColor.class);
//        Color color = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);
    }

    @EventTarget
    public void onRender(EventRender2D event) {
        PoseStack poseStack = event.getStack();

        LocalPlayer player = mc.player;

        float x = 1 * getX();
        float y = 1 * getY();
        float fontX = Fonts.harmony.getWidth(player.getName().getString(), 0.4f);

        // 绘制背景圆角矩形
        RoundedUtils.drawRoundedRect(poseStack, (float) x, (float) y, (float) 190 - 60 + fontX, (float) 68, 2.0F, new Color(0, 0, 0, 91));

        RoundedUtils.drawRoundedRect(poseStack, (float) x + 4, (float) y + 15, (float) 190 - 8 - 60 + fontX, (float) 50 - 1, 2.0F, new Color(0, 0, 0, 50));

        //获取主题颜色
        EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
        Color color = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);

        // 绘制左侧线条
//        RoundedUtils.drawRoundedRect(poseStack, (float) x, (float) y + 5.0F, 2.0F, 10.0F, 1.0F, color);

        // 绘制标题文本
        Fonts.harmony.render(poseStack, "Session", (float) (x + 11.0), (float) (y + 6.0) - 2 -1, Color.WHITE, false, 0.4);

        // 绘制玩家头部
        RenderUtils.drawPlayerHead(poseStack, (int) x + 13, (int) y + 24, 36, 36, player);

        // 绘制玩家名称
        Fonts.harmony.render(poseStack, player.getName().getString(), (float) (x + 55.0), (float) (y + 28.0), Color.WHITE, false, 0.4);

        // 绘制时间
        Fonts.bold.render(poseStack, this.getTime(), (float) (x + 55.0), (float) (y + 42.0), Color.GRAY, false, 0.4);
    }

    private void resetTimer() {
        this.startTime = System.currentTimeMillis();
    }

    private String getTime() {
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - this.startTime;
        int seconds = (int)(elapsed / 1000L) % 60;
        int minutes = (int)(elapsed / 60000L) % 60;
        return String.format("%02dm %02ds", minutes, seconds);
    }
}
