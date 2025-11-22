package shopstray.wtf.modules.impl.player;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventMotion;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.modules.impl.move.LongJump;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Fireball;

@ModuleInfo(
   name = "AntiFireball",
   CNname = "反火球",
   description = "Prevents fireballs from damaging you",
   category = Category.PLAYER
)
public class AntiFireball extends Module {
   @EventTarget
   public void onMotion(EventMotion e) {
      if (!Naven.getInstance().getModuleManager().getModule(LongJump.class).isEnabled()) {
         if (e.getType() == EventType.PRE) {
            Stream<Entity> stream = StreamSupport.stream(mc.level.entitiesForRendering().spliterator(), true);
            Optional<Fireball> fireball = stream.filter(entityx -> entityx instanceof Fireball && mc.player.distanceTo(entityx) < 6.0F)
               .map(entityx -> (Fireball)entityx)
               .findFirst();
            if (!fireball.isPresent()) {
               return;
            }

            Fireball entity = fireball.get();
            mc.gameMode.attack(mc.player, entity);
            mc.player.swing(InteractionHand.MAIN_HAND);
         }
      }
   }
}
