package shopstray.wtf.ui.hud.impl;

import org.joml.Vector4f;
import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.ModuleManager;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.modules.impl.render.HUD;
import shopstray.wtf.utils.ColorUtils;
import shopstray.wtf.utils.RenderUtils;
import shopstray.wtf.utils.SmoothAnimationTimer;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.utils.renderer.text.CustomTextRenderer;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;
import shopstray.wtf.values.impl.FloatValue;
import shopstray.wtf.values.impl.ModeValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ModuleInfo(name = "ArrayList", CNname = "模块列表", description = "Module List", category = Category.HUD)
public class ModuleList extends Module {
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
    public BooleanValue importantModules = ValueBuilder.create(this, "Hide Render Modules")
            .setDefaultBooleanValue(false)
            .build()
            .getBooleanValue();
    public ModeValue colorValue = ValueBuilder.create(this, "Color Mode")
            .setDefaultModeIndex(0)
            .setModes("Client", "Rainbow")
            .build()
            .getModeValue();
    public BooleanValue hLine = ValueBuilder.create(this, "Line")
            .setDefaultBooleanValue(true)
            .build()
            .getBooleanValue();
    public FloatValue height = ValueBuilder.create(this, "Font Height")
            .setDefaultFloatValue(12.0F)
            .setMinFloatValue(9.0F)
            .setMaxFloatValue(20.0F)
            .setFloatStep(1.0F)
            .build()
            .getFloatValue();
    public ModeValue animation = ValueBuilder.create(this, "Animation")
            .setDefaultModeIndex(1)
            .setModes("MoveIn", "ScaleIn")
            .build()
            .getModeValue();
    public ModeValue fontSize = ValueBuilder.create(this, "Font Size")
            .setDefaultModeIndex(0)
            .setModes("16", "18", "20", "22")
            .build()
            .getModeValue();
    public BooleanValue background = ValueBuilder.create(this, "Background")
            .setDefaultBooleanValue(true)
            .build()
            .getBooleanValue();
    public FloatValue backgroundAlpha = ValueBuilder.create(this, "Background Alpha")
            .setDefaultFloatValue(0.35F)
            .setMinFloatValue(0.01F)
            .setMaxFloatValue(1.0F)
            .setFloatStep(0.01F)
            .build()
            .getFloatValue();

    private List<Module> modules;
    private long lastUpdateTime = System.currentTimeMillis();
    List<Vector4f> blurMatrices = new ArrayList<>();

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
    public void onRender(EventRender2D event) {
        PoseStack poseStack = event.getStack();

        if (modules == null || System.currentTimeMillis() - lastUpdateTime > 500) {
            updateModules();
            lastUpdateTime = System.currentTimeMillis();
        }

        drawModuleList(poseStack);
    }

    @EventTarget
    public void onShader(EventShader event) {
        for (Vector4f blurMatrix : this.blurMatrices) {
            RenderUtils.fillBound(event.getStack(), blurMatrix.x(), blurMatrix.y(), blurMatrix.z(), blurMatrix.w(), 1073741824);
        }

    }

    private void updateModules() {
        ModuleManager moduleManager = Naven.getInstance().getModuleManager();
        modules = moduleManager.getModules().stream()
                .sorted(Comparator.comparing(module ->
                        -Fonts.harmony.getWidth(formatModule(module), getFontSize())
                ))
                .collect(Collectors.toList());
    }
    private void drawModuleList(PoseStack poseStack) {
        this.blurMatrices.clear();
        if (modules == null || modules.isEmpty()) return;

        float startX = getX() + 40.0F;

        float screenHeight = mc.getWindow().getGuiScaledHeight();

        float yOffset = getY();
        int count = 0;

        for (Module module : modules) {
            if (importantModules.getCurrentValue() && module.getCategory() == Category.RENDER) {
                continue;
            }

            if (importantModules.getCurrentValue() && module.getCategory() == Category.HUD) {
                continue;
            }

            SmoothAnimationTimer animationTimer = module.getAnimation();
            animationTimer.update(module.isEnabled());

            if (!module.isEnabled() && animationTimer.value <= 0.0F) {
                continue;
            }

            String displayText = formatModule(module);
            CustomTextRenderer font = Fonts.harmony;
            float textWidth = font.getWidth(displayText, getFontSize());
            float xValue = startX - 10.0F;
            boolean flip = xValue <= startX / 2.0F;
            float x = flip ? xValue : startX - (textWidth + 3.0F);

            float alphaAnimation = 1.0F;
            float y = yOffset + 4.0F;
            float heightVal = height.getCurrentValue() + 1.0F;

            switch (animation.getCurrentMode()) {
                case "MoveIn":
                    if (flip) {
                        x -= Math.abs((animationTimer.value / 100.0F - 1.0F) * (startX - (2.0F - textWidth)));
                    } else {
                        x += Math.abs((animationTimer.value / 100.0F - 1.0F) * (2.0F + textWidth));
                    }
                    break;

                case "ScaleIn":
                    poseStack.pushPose();
                    float scale = animationTimer.value / 100.0F;
                    float centerX = x + textWidth / 2.0F;
                    float centerY = (float) (y + heightVal / 2.0F - font.getHeight(true, getFontSize()) / 2.0F);
                    poseStack.translate(centerX, centerY, 0);
                    poseStack.scale(scale, scale, 1.0F);
                    poseStack.translate(-centerX, -centerY, 0);
                    alphaAnimation = scale;
                    break;
            }

            if (background.getCurrentValue()) {
                Color bgColor = new Color(20, 20, 20, (int)(backgroundAlpha.getCurrentValue() * 255 * alphaAnimation));
                RenderUtils.fillBound(poseStack, x - 2.0F, y - 3.0F, textWidth + 5.0F, heightVal, bgColor.getRGB());
                this.blurMatrices
                        .add(
                                new Vector4f(x - 2.0F, y - 3.0F, textWidth + 5.0F, heightVal)
                        );
            }

            Color color = colorValue.isCurrentMode("Rainbow") ? getRainbowColor(count) : getClientColor(count);
            if (hLine.getCurrentValue()) {
                Color lineColor = color;
                RenderUtils.fillBound(poseStack, startX - 1.0F, y - 3.0F, 1.0F, heightVal, lineColor.getRGB());
            }

            Color textColor = color;
            Color finalTextColor = new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(),
                    (int)(255 * alphaAnimation));

            float textY = y - 1.0F + getTextMiddleOffset(heightVal);
            font.render(poseStack, displayText, (int)x + 1, (int)textY - 1.5, finalTextColor, false, getFontSize());

            if ("ScaleIn".equals(animation.getCurrentMode())) {
                poseStack.popPose();
            }

            yOffset += (animationTimer.value / 100.0F) * heightVal;
            count++;
        }
    }

    private String formatModule(Module module) {
        String name;
        String suffix = module.getSuffix();

        // 语言选择。
        HUD hud = (HUD) Naven.getInstance().getModuleManager().getModule(HUD.class);
        if (hud != null && hud.lang.isCurrentMode("Chinese")) {
            name = module.getCNname();
        } else {
            name = module.getName();
        }

        if (suffix == null || suffix.isEmpty()) {
            return name;
        }

        return name + " §7" + suffix;
    }

    private float getFontSize() {
        switch (fontSize.getCurrentMode()) {
            case "16": return 0.35F;
            case "18": return 0.36F;
            case "20": return 0.40F;
            case "22": return 0.44F;
            default: return 0.36F;
        }
    }

    private float getTextMiddleOffset(float height) {
        CustomTextRenderer font = Fonts.harmony;
        float fontHeight = (float) font.getHeight(true, getFontSize());
        return (height - fontHeight) / 2.0F;
    }

    private Color getRainbowColor(int index) {
        float hue = (System.currentTimeMillis() % 10000 / 10000.0F + index * 0.1F) % 1.0F;
        return new Color(Color.HSBtoRGB(hue, 0.8F, 1.0F));
    }
    private Color getClientColor(float progress) {
        EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
        Color color1 = editColor.getFirstColor();
        Color color2 = editColor.getSecondColor();
        return ColorUtils.colorSwitch(color1, color2, 2000.0F, 1, (long) (progress * 250), 2);
    }
}