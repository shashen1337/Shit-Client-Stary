package shopstray.wtf.modules.impl.move;

import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventMotion;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;

@ModuleInfo(
   name = "Sprint",
   CNname = "自动疾跑",
   description = "Automatically sprints",
   category = Category.MOVEMENT
)
public class Sprint extends Module {
   @EventTarget(0)
   public void onMotion(EventMotion e) {
      if (e.getType() == EventType.PRE) {
         mc.options.keySprint.setDown(true);
         mc.options.toggleSprint().set(false);
      }
   }

   @Override
   public void onDisable() {
      mc.options.keySprint.setDown(false);
   }
}
