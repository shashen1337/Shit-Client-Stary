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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.awt.*;

@ModuleInfo(
        name = "InventoryHud",
        CNname = "背包显示",
        description = "Render Inventory Hud",
        category = Category.HUD
)
public class InventoryHud extends Module {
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

    private static final float TITLE_HEIGHT = 12;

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
    public void onShader(EventShader event) {
        PoseStack stack = event.getStack();
//        switch (modeValue.getCurrentMode()) {

//            case "Simple": {
                double x = getX();
                double y = getY();
                int paddingX = 4;
                float width = 162 + paddingX;
                float height = (float) (60 + Fonts.opensans.getHeight(true, 0.4f) + 4);

        RoundedUtils.drawRoundedRect(stack, (float) x - 3, (float) y - 3, width + 6, height + 6, 2.0f, new Color(0, 0, 0, 101));

                //获取主题颜色
                EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
                Color color = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);

                // 绘制左侧线条
//                this.drawLine(event.getStack(), x, y + 5.0, 1.0, 10.0, color);
//                break;
//            }
//        }
    }

    private void drawItemStack(GuiGraphics guiGraphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;

        try {
            guiGraphics.renderItem(stack, x, y);
            guiGraphics.renderItemDecorations(mc.font, stack, x, y);
        } catch (Exception e) {
            System.err.println("Error rendering item stack: " + e.getMessage());
        }
    }

    @EventTarget
    public void onRender(EventRender2D event) {
//        switch (modeValue.getCurrentMode()) {

//            case "Simple": {
                if (mc.player == null) return;

                PoseStack poseStack = event.getStack();
                GuiGraphics guiGraphics = event.getGuiGraphics();

                double x = getX();
                double y = getY();
                int paddingX = 4;
                int paddingY = (int) (4 + Fonts.bold.getHeight(false, 0.4f));

                float width = 162 + paddingX;
                float height = (float) (60 + Fonts.bold.getHeight(false, 0.4f) + 4);

                //绘制背景
        RoundedUtils.drawRoundedRect(poseStack, (float) x - 3, (float) y - 3, width + 6, height + 6, 2.0f, new Color(0, 0, 0, 101));
                RoundedUtils.drawRoundedRect(poseStack, (float) x, (float) y + 18F, width, height - 18, 2.0f, new Color(0, 0, 0, 101));

                //获取客户端主题颜色
                EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
                Color color = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);

                // 绘制标题
                Fonts.harmony.render(poseStack, "Inventory", (float) (x + 7.0), (float) (y + 2.5), new Color(255, 255, 255), false, 0.4f);

                // 获取玩家背包
                Inventory inventory = mc.player.getInventory();
                boolean hasItems = false;

                // 修复：只渲染背包物品（从第9格开始，跳过快捷栏和装备栏）
                // 背包格子索引：9-35 是背包内容，0-8 是快捷栏，36-39 是装备栏，40 是副手
                for (int i = 9; i < 36; ++i) { // 只遍历背包格子 9-35
                    ItemStack istack = inventory.getItem(i);
                    if (istack.isEmpty()) continue;

                    hasItems = true;
                    int itemX = (int) x + (i - 9) % 9 * 18 + paddingX;
                    int itemY = (int) ((int) y + (i - 9) / 9 * 18 + paddingY + 5F);
                    this.drawItemStack(guiGraphics, istack, itemX, itemY);
                }

                // 如果背包为空，显示提示文本
                if (!hasItems) {
                    String emptyText = "Empty";
                    float textWidth = (float) Fonts.opensans.getWidth(emptyText, 0.4f);
                    float textX = (float) x + (width / 2.0f) - textWidth / 2;
                    float textY = (float) ((float) y + (height / 2.0f) - Fonts.opensans.getHeight(false, 0.4f) / 2 + Fonts.opensans.getHeight(false, 0.4f) / 2);

                    Fonts.opensans.render(poseStack, emptyText, textX, textY, new Color(255, 255, 255, 200), false, 0.4f);
                }
//            }
//        }
    }

    private void drawLine(PoseStack poseStack, double x, double y, double width, double height, Color color) {
        RenderUtils.fill(poseStack, (float)x, (float)y, (float)(x + width), (float)(y + height), color.getRGB());
    }
}