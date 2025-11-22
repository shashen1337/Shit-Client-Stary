package shopstray.wtf.modules.impl.render;

import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;

@ModuleInfo(
   name = "MotionCamera",
   CNname = "平滑视角",
   description = "Smooth camera motion effect in third person view",
   category = Category.RENDER
)
public class MotionCamera extends Module {
   public FloatValue interpolation = ValueBuilder.create(this, "Interpolation")
      .setMinFloatValue(0.01F)
      .setMaxFloatValue(0.5F)
      .setDefaultFloatValue(0.05F)
      .setFloatStep(0.01F)
      .build()
      .getFloatValue();
}

