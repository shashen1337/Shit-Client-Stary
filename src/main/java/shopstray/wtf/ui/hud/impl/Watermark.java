//package shopstray.wtf.ui.hud.impl;
//
//import shopstray.wtf.Naven;
//import shopstray.wtf.events.api.EventTarget;
//import shopstray.wtf.events.impl.EventRender2D;
//import shopstray.wtf.events.impl.EventShader;
//import shopstray.wtf.modules.Category;
//import shopstray.wtf.modules.Module;
//import shopstray.wtf.modules.ModuleInfo;
//import shopstray.wtf.modules.impl.player.Scaffold;
//import shopstray.wtf.modules.impl.render.NameProtect;
//import shopstray.wtf.utils.SmoothAnimationTimer;
//import shopstray.wtf.utils.RoundedUtils;
//import shopstray.wtf.utils.renderer.Fonts;
//import com.mojang.blaze3d.vertex.PoseStack;
//import org.apache.commons.lang3.StringUtils;
//import shopstray.wtf.values.ValueBuilder;
//import shopstray.wtf.values.impl.BooleanValue;
//
//import java.awt.*;
//
//@ModuleInfo(
//        name = "Watermark",
//        CNname = "客户端水印",
//        description = "the Water mark",
//        category = Category.HUD
//)
//public class Watermark extends Module {
//    public BooleanValue fontRender = ValueBuilder.create(this, "render borel").setDefaultBooleanValue(false).build().getBooleanValue();
//    private SmoothAnimationTimer animWidthTimer = new SmoothAnimationTimer(0, 0, 0.3f);
//    private SmoothAnimationTimer animHeightTimer = new SmoothAnimationTimer(0, 0, 0.3f);
//    private SmoothAnimationTimer animOpacityTimer = new SmoothAnimationTimer(0, 0, 0.4f);
//    private SmoothAnimationTimer animProgressBarTimer = new SmoothAnimationTimer(0, 0, 0.5f);
//    private float currentTargetWidth = 0;
//    private float currentTargetHeight = 0;
//    private float currentTargetOpacity = 0;
//    private float currentTargetX = 0;
//
//    public int getY() {
//        return 20;
//    }
//
//    @EventTarget
//    public void onShader(EventShader event) {
//        PoseStack posestack = event.getStack();
//        boolean scaffoldEnabled = Naven.getInstance().moduleManager.getModule(Scaffold.class).isEnabled();
//        String playerName = NameProtect.instance.isEnabled() ? "Hide" : mc.player.getDisplayName().getString();
//        String text = "      |  Straylite" + "  |  " + playerName + "  |  " + StringUtils.split(mc.fpsString, " ")[0] + "fps ";
//        float textWidth = Fonts.harmony.getWidth(text, 0.35f);
//        float screenWidth = (float)mc.getWindow().getGuiScaledWidth();
//        float centeredX = (screenWidth - textWidth - 20) / 2.0F;
//
//        currentTargetWidth = textWidth + (scaffoldEnabled ? 30 : 20);
//        currentTargetHeight = scaffoldEnabled ? 30 : 20;
//        currentTargetOpacity = 100;
//        currentTargetX = scaffoldEnabled ? centeredX - 5 : centeredX;
//
//        animWidthTimer.target = currentTargetWidth;
//        animHeightTimer.target = currentTargetHeight;
//        animOpacityTimer.target = currentTargetOpacity;
//
//        animWidthTimer.update(true);
//        animHeightTimer.update(true);
//        animOpacityTimer.update(true);
//
//        if (animWidthTimer.value > 5 && animHeightTimer.value > 5 && animOpacityTimer.value > 5) {
//            RoundedUtils.drawRoundedRect(posestack, currentTargetX, getY(),
//                    animWidthTimer.value, animHeightTimer.value, 6,
//                    new Color(0, 0, 0, (int)animOpacityTimer.value));
//        }
//
//        if (fontRender.getCurrentValue()) {
//            String wtext = "Straylite";
//            Fonts.borel.render(posestack, wtext, 6, 6, Color.WHITE, false, 0.8f);
//        }
//    }
//
//    @EventTarget
//    public void onRender2D(EventRender2D event) {
//        PoseStack posestack = event.getStack();
//        boolean scaffoldEnabled = Naven.getInstance().moduleManager.getModule(Scaffold.class).isEnabled();
//        String playerName = NameProtect.instance.isEnabled() ? "Hide" : mc.player.getDisplayName().getString();
//        String text = "      |  Straylite" + "  |  " + playerName + "  |  " + StringUtils.split(mc.fpsString, " ")[0] + "fps ";
//        float textWidth = Fonts.harmony.getWidth(text, 0.35f);
//        float screenWidth = (float)mc.getWindow().getGuiScaledWidth();
//        float centeredX = (screenWidth - textWidth - 20) / 2.0F;
//
//        currentTargetWidth = textWidth + (scaffoldEnabled ? 30 : 20);
//        currentTargetHeight = scaffoldEnabled ? 30 : 20;
//        currentTargetOpacity = 100;
//        currentTargetX = scaffoldEnabled ? centeredX - 5 : centeredX;
//        animWidthTimer.target = currentTargetWidth;
//        animHeightTimer.target = currentTargetHeight;
//        animOpacityTimer.target = currentTargetOpacity;
//
//        animWidthTimer.update(true);
//        animHeightTimer.update(true);
//        animOpacityTimer.update(true);
//
//        if (animWidthTimer.value > 5 && animHeightTimer.value > 5 && animOpacityTimer.value > 5) {
//            RoundedUtils.drawRoundedRect(posestack, currentTargetX, getY(),
//                    animWidthTimer.value, animHeightTimer.value, 6,
//                    new Color(0, 0, 0, (int)animOpacityTimer.value));
//
//            if (!scaffoldEnabled) {
//                Fonts.ico.render(posestack, "c", currentTargetX + 10, getY() + 5, Color.WHITE, false, 0.35f);
//                Fonts.harmony.render(posestack, text, currentTargetX + 10, getY() + 5, Color.WHITE, false, 0.35f);
//            }
//
//            if (scaffoldEnabled) {
//                RoundedUtils.drawRoundedRect(posestack, currentTargetX + 60, getY() + 13,
//                        (textWidth - 50), 6, 0,
//                        new Color(0, 0, 0, (int)(animOpacityTimer.value * 0.5f)));
//
//                float progressWidth = Math.min(mc.player.getMainHandItem().getCount() * 2, (textWidth - 50));
//                animProgressBarTimer.target = progressWidth;
//                animProgressBarTimer.update(true);
//
//                RoundedUtils.drawRoundedRect(posestack, currentTargetX + 60, getY() + 13,
//                        animProgressBarTimer.value, 6, 0, Color.WHITE);
//
//                String blockCount = Scaffold.getBlockCount() + " blocks";
//                Fonts.harmony.render(posestack, blockCount, currentTargetX + 7, getY() + 10, Color.WHITE, false, 0.35f);
//            }
//        }
//
//        if (fontRender.getCurrentValue()) {
//            String wtext = "Straylite";
//            Fonts.borel.render(posestack, wtext, 6, 6, Color.WHITE, false, 0.8f);
//        }
//    }
//
//    @Override
//    public void onEnable() {
//        super.onEnable();
//        animWidthTimer = new SmoothAnimationTimer(0, 0, 0.3f);
//        animHeightTimer = new SmoothAnimationTimer(0, 0, 0.3f);
//        animOpacityTimer = new SmoothAnimationTimer(0, 0, 0.4f);
//        animProgressBarTimer = new SmoothAnimationTimer(0, 0, 0.5f);
//    }
//
//    @Override
//    public void onDisable() {
//        super.onDisable();
//    }
//}