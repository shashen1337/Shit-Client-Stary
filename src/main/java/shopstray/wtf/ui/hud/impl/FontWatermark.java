package shopstray.wtf.ui.hud.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.utils.renderer.text.CustomTextRenderer;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;

import java.awt.*;

@ModuleInfo(name = "FontWatermark", CNname = "字体水印", description = "the Font Watermark", category = Category.HUD)
public class FontWatermark extends Module {
    public FloatValue fontSize = ValueBuilder.create(this, "b")
            .setDefaultFloatValue(0.8F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.8F)
            .setMaxFloatValue(1.1F)
            .build()
            .getFloatValue();

    private CustomTextRenderer font = Fonts.borel;

    @EventTarget
    public void onShader(EventShader event) {
        PoseStack poseStack = new PoseStack();

        if (event.getType() == EventType.SHADOW) {
            String text = "Extreme";
            font.render(poseStack, text, 6, 6, Color.white, false, fontSize.getCurrentValue());
        }
    }

    @EventTarget
    public void onRender(EventRender2D event) {
        PoseStack poseStack = new PoseStack();

        String text = "Extreme";
        font.render(poseStack, text, 6, 6, Color.white, false, fontSize.getCurrentValue());
    }
}
