package shopstray.wtf.modules.impl.move;

import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventMotion;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.ReflectUtil;
import net.minecraft.world.entity.LivingEntity;

@ModuleInfo(
   name = "NoJumpDelay",
   CNname = "无跳跃延迟",
   description = "Removes the delay when jumping",
   category = Category.MOVEMENT
)
public class NoJumpDelay extends Module {
   @EventTarget
   public void onMotion(EventMotion e) {
      if (e.getType() == EventType.PRE) {
         ReflectUtil.setFieldValue(LivingEntity.class, "noJumpDelay", mc.player, 0);
      }
   }
}
