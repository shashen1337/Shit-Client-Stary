package shopstray.wtf.modules.impl.move;

import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventPacket;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

@ModuleInfo(
   name = "NoFall",
   CNname = "无摔落伤害",
   description = "Prevents fall damage",
   category = Category.MOVEMENT
)
public class NoFall extends Module {

    FloatValue distance = ValueBuilder.create(this, "Fall Distance")
            .setDefaultFloatValue(3.0F)
            .setFloatStep(0.1F)
            .setMinFloatValue(3.0F)
            .setMaxFloatValue(15.0F)
            .build()
            .getFloatValue();

    boolean lastOnGround = false;

    @EventTarget
    public void onPacket(EventPacket event) {
        if (mc.player == null || mc.level == null || event.isCancelled()) return;

        Packet<?> packet = event.getPacket();

        if (packet instanceof ServerboundMovePlayerPacket move) {

            if (move.isOnGround() && !lastOnGround && mc.player.fallDistance >= distance.getCurrentValue()) {
                event.setCancelled(true);
                double x = move.getX(mc.player.getX());
                double y = move.getY(mc.player.getY());
                double z = move.getZ(mc.player.getZ());
                float xRot = move.getXRot(mc.player.getXRot());
                float yRot = move.getYRot(mc.player.getYRot());

                mc.getConnection().send(new ServerboundMovePlayerPacket.PosRot(x + 1000.0f, y, z, xRot, yRot, false));

            }

            lastOnGround = move.isOnGround();
        }
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            lastOnGround = mc.player.onGround();
        } else {
            lastOnGround = true;
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            lastOnGround = mc.player.onGround();
        } else {
            lastOnGround = true;
        }
    }
}
