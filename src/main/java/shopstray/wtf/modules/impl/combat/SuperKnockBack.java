package shopstray.wtf.modules.impl.combat;

import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventAttack;
import shopstray.wtf.events.impl.EventUpdate;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.MoveUtils;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;

import net.minecraft.world.entity.Entity;

@ModuleInfo(
        name = "SuperKnockBack",
        CNname = "超级击退",
        description = "Auto SuperKnockBack",
        category = Category.COMBAT
)
public class SuperKnockBack extends Module {
    public static boolean sprint = true;

    Entity target;

    BooleanValue onlyMoveValue = ValueBuilder.create(this, "Only Move").setDefaultBooleanValue(false).build().getBooleanValue();
    BooleanValue onlyGroundValue = ValueBuilder.create(this, "Only Ground").setDefaultBooleanValue(false).build().getBooleanValue();

    public SuperKnockBack() {
        setEnabled(true);
    }

    @Override
    public void onDisable() {
        sprint = true;
    }

    @Override
    public void onEnable() {
        sprint = true;
    }

    @EventTarget
    public void onAttack(EventAttack event) {
        if (mc.player == null || mc.level == null) return;

        if (!MoveUtils.isMoving() && onlyMoveValue.getCurrentValue() || !mc.player.onGround() && onlyGroundValue.getCurrentValue())
            return;

        target = event.getTarget();

        if (Aura.target == null || target == null) sprint = true;

        if (mc.player.zza > 0 && mc.player.canSprint() == mc.player.isSprinting())
            sprint = !mc.player.canSprint();

    }

    @EventTarget
    public void onUpdate(EventUpdate event) {
        if (Aura.target == null || target == null) sprint = true;
        this.setSuffix("Legit");
    }
}
