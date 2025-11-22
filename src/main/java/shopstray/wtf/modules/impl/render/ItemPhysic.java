package shopstray.wtf.modules.impl.render;

import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;

@ModuleInfo(
        name = "ItemPhysic",
        CNname = "物理掉落",
        description = "the Item Physic",
        category = Category.RENDER
)
public class ItemPhysic extends Module {
    public FloatValue rotateSpeed = ValueBuilder.create(this, "rotateSpeed")
            .setDefaultFloatValue(50.0F)
            .setFloatStep(50.0F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(500.0F)
            .build()
            .getFloatValue();
}
