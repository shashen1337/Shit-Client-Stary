package shopstray.wtf.modules.impl.combat;

import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.util.profiling.jfr.event.PacketEvent;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.ItemStack;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventAttack;
import shopstray.wtf.events.impl.EventPacket;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.InventoryUtils;
import shopstray.wtf.utils.ReflectUtil;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;

@ModuleInfo(
        name = "AutoWeapon",
        CNname = "自动武器",
        category = Category.COMBAT,
        description = "Automatically switch to the best weapon"
)
public class AutoWeapon extends Module {
    private final BooleanValue itemTool = ValueBuilder.create(this, "ItemTool").setDefaultBooleanValue(true).build().getBooleanValue();
    private boolean attackEnemy = false;

    @EventTarget
    public void onAttack(EventAttack event) {
        attackEnemy = true;
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        if (mc.player == null || mc.gameMode == null) return;

        if (event.getPacket() instanceof ServerboundInteractPacket wrapper && ReflectUtil.isAttackAction(wrapper) && attackEnemy) {
            attackEnemy = false;

            int slot = -1;
            double maxDamage = 0;

            for (int i = 0; i <= 8; i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (stack.getItem() instanceof SwordItem || stack.getItem() instanceof TieredItem && itemTool.getCurrentValue()) {
                    double damage = InventoryUtils.getItemDamage(stack);

                    if (damage > maxDamage) {
                        maxDamage = damage;
                        slot = i;
                    }
                }
            }

            if (slot != -1) {
                mc.player.getInventory().selected = slot;
            }

            mc.player.connection.send(event.getPacket());
            event.setCancelled(true);
        }
    }
}