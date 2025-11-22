package shopstray.wtf.ui.hud.impl;

import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.ChatUtils;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;

import java.awt.*;

@ModuleInfo(name = "EditColor", CNname = "修改客户端主题颜色", description = "Edit Client Color", category = Category.HUD)
public class EditColor extends Module {
    public static EditColor instance;
    public FloatValue r = ValueBuilder.create(this, "r")
            .setDefaultFloatValue(1.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public FloatValue g = ValueBuilder.create(this, "g")
            .setDefaultFloatValue(1.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public FloatValue b = ValueBuilder.create(this, "b")
            .setDefaultFloatValue(1.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public FloatValue r1 = ValueBuilder.create(this, "r2")
            .setDefaultFloatValue(1.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public FloatValue g1 = ValueBuilder.create(this, "g2")
            .setDefaultFloatValue(1.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public FloatValue b1 = ValueBuilder.create(this, "b2")
            .setDefaultFloatValue(1.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();

    public Color getFirstColor() {
        return new Color(r.getCurrentValue(), g.getCurrentValue(), b.getCurrentValue());
    }

    public Color getSecondColor() {
        return new Color(r1.getCurrentValue(), g1.getCurrentValue(), b1.getCurrentValue());
    }

    @Override
    public void onEnable() {
        ChatUtils.addChatMessage("你不用打开这个模块");
        this.setEnabled(false);
    }
}
