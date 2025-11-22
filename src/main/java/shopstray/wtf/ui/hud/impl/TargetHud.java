package shopstray.wtf.ui.hud.impl;

import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.modules.impl.combat.Aura;
import shopstray.wtf.ui.clickgui.compact.CompactClickGUI;
import shopstray.wtf.ui.clickgui.dropdown.DropdownClickGUI;
import shopstray.wtf.ui.targethud.Chill;
import shopstray.wtf.ui.targethud.Loratadine;
import shopstray.wtf.ui.targethud.Modern;
import shopstray.wtf.ui.targethud.New;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;
import shopstray.wtf.values.impl.ModeValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;

@ModuleInfo(name = "TargetHud", CNname = "目标显示", description = "Client Target Hud", category = Category.HUD)
public class TargetHud extends Module {
    ModeValue mode = ValueBuilder.create(this, "Mode").setModes("New", "Loratadine", "Chill", "Modern").build().getModeValue();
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

    @EventTarget
    public void onShader(EventShader shader) {
        if (mc.level == null || mc.player == null) return;


        // 获取目标实体
        LivingEntity target = (LivingEntity) Aura.target;

        // 先入栈保存状态
        PoseStack poseStack = shader.getStack();

        // 其他模式正常处理
        if (mc.screen instanceof DropdownClickGUI || mc.screen instanceof CompactClickGUI || target != null) {
            LivingEntity finalTarget = null;

            if (target != null) {
                finalTarget = target;
            } else if (mc.screen instanceof DropdownClickGUI || mc.screen instanceof CompactClickGUI) {
                finalTarget = mc.player;
            }

            poseStack.pushPose(); // 入栈

            // 根据模式渲染
            switch (mode.getCurrentMode()) {
                case "New" ->
                        New.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
                case "Loratadine" ->
                        Loratadine.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
                case "Chill" ->
                        Chill.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
                case "Modern" ->
                        Modern.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
            }

            poseStack.popPose(); // 出栈
        }
    }

    @EventTarget
    public void onRender(EventRender2D event) {
        if (mc.level == null || mc.player == null) return;


        // 获取目标实体
        LivingEntity target = (LivingEntity) Aura.target;

        // 先入栈保存状态
        PoseStack poseStack = event.getStack();

        // 其他模式正常处理
        if (mc.screen instanceof DropdownClickGUI || mc.screen instanceof CompactClickGUI || target != null) {
            LivingEntity finalTarget = null;

            if (target != null) {
                finalTarget = target;
            } else if (mc.screen instanceof DropdownClickGUI || mc.screen instanceof CompactClickGUI) {
                finalTarget = mc.player;
            }

            poseStack.pushPose(); // 入栈

            // 根据模式渲染
            switch (mode.getCurrentMode()) {
                case "New" ->
                        New.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
                case "Loratadine" ->
                        Loratadine.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
                case "Chill" ->
                        Chill.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
                case "Modern" ->
                        Modern.drawTargetInfo(poseStack, finalTarget, (int) (1 * getX()), (int) (1 * getY()));
            }

            poseStack.popPose(); // 出栈
        }
    }
}