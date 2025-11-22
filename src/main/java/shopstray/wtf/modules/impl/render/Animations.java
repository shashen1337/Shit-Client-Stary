package shopstray.wtf.modules.impl.render;

import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;
import shopstray.wtf.values.impl.FloatValue;
import shopstray.wtf.values.impl.ModeValue;

@ModuleInfo(
        name = "Animations",
        CNname = "防砍动画",
        description = "Fake BlockAnimations",
        category = Category.RENDER
)
public class Animations extends Module {
    public final FloatValue rightX = ValueBuilder.create(this, "Right-Item-X")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(0F)
            .setMinFloatValue(-1.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public final FloatValue rightY = ValueBuilder.create(this, "Right-Item-Y")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(0F)
            .setMinFloatValue(-1.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public final FloatValue rightZ = ValueBuilder.create(this, "Right-Item-Z")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(0F)
            .setMinFloatValue(-1.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public final FloatValue leftX = ValueBuilder.create(this, "Left-Item-X")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(0F)
            .setMinFloatValue(-1.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public final FloatValue leftY = ValueBuilder.create(this, "Left-Item-Y")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(0F)
            .setMinFloatValue(-1.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public final FloatValue leftZ = ValueBuilder.create(this, "Left-Item-Z")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(0F)
            .setMinFloatValue(-1.0F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();
    public final FloatValue itemScale = ValueBuilder.create(this, "Item-scale")
            .setFloatStep(0.1F)
            .setDefaultFloatValue(1F)
            .setMinFloatValue(0.01F)
            .setMaxFloatValue(1.0F)
            .build()
            .getFloatValue();

    public BooleanValue equippedProgress = ValueBuilder.create(this, "Equipped Progress")
            .setDefaultBooleanValue(false)
            .build()
            .getBooleanValue();
    public ModeValue swordValue = ValueBuilder.create(this, "Mode").setDefaultModeIndex(0).setModes(
            "1.7",
            "SideDown",
            "SigmaOld" ,
            "Zoom",
            "WindMill",
            "Slide",
            "Slide2",
            "SpinnyBoi",
            "Boop",
            "Smooth").build().getModeValue();
}