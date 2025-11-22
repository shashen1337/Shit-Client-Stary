package shopstray.wtf.modules.impl.combat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventMouseClick;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.TimeHelper;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;
import shopstray.wtf.values.impl.FloatValue;

@ModuleInfo(
        name = "MiddleClickPearl",
        CNname = "中键珍珠",
        description = "Automatically throw ender pearls with middle click",
        category = Category.COMBAT
)
public class MiddleClickPearl extends Module {

    private final BooleanValue onlyWhenHolding = ValueBuilder.create(this, "Only When Holding")
            .setDefaultBooleanValue(false)
            .build()
            .getBooleanValue();

    private final BooleanValue checkBlocks = ValueBuilder.create(this, "Check Blocks")
            .setDefaultBooleanValue(true)
            .build()
            .getBooleanValue();

    private final FloatValue throwDelay = ValueBuilder.create(this, "Throw Delay")
            .setDefaultFloatValue(0.0F)
            .setFloatStep(10.0F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(500.0F)
            .build()
            .getFloatValue();

    private final TimeHelper timer = new TimeHelper();
    private boolean wasPressed = false;

    @EventTarget
    public void onMouseClick(EventMouseClick event) {
        if (mc.player == null || mc.level == null) return;

        if (event.getKey() == 2 && event.isState()) {
            if (!wasPressed) {
                wasPressed = true;
                handleMiddleClick();
            }
        } else if (event.getKey() == 2 && !event.isState()) {
            wasPressed = false;
        }
    }

    private void handleMiddleClick() {

        if (!timer.delay(throwDelay.getCurrentValue())) {
            return;
        }

        if (mc.screen != null) {
            return;
        }

        if (checkBlocks.getCurrentValue() && mc.hitResult != null &&
                mc.hitResult.getType() == HitResult.Type.BLOCK) {
            return;
        }

        int pearlSlot = findEnderPearl();
        if (pearlSlot == -1) {
            return;
        }

        if (onlyWhenHolding.getCurrentValue()) {
            ItemStack currentItem = mc.player.getMainHandItem();
            if (currentItem.getItem() != Items.ENDER_PEARL) {
                return;
            }
        } else {
            switchToPearl(pearlSlot);
        }

        throwPearl();
        timer.reset();
    }

    private int findEnderPearl() {
        Inventory inventory = mc.player.getInventory();

        if (inventory.getSelected().getItem() == Items.ENDER_PEARL) {
            return inventory.selected;
        }

        if (inventory.offhand.get(0).getItem() == Items.ENDER_PEARL) {
            return 40; // 副手槽位
        }

        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i).getItem() == Items.ENDER_PEARL) {
                return i;
            }
        }

        for (int i = 9; i < 36; i++) {
            if (inventory.getItem(i).getItem() == Items.ENDER_PEARL) {
                return i;
            }
        }

        return -1;
    }

    private void switchToPearl(int slot) {
        if (slot < 0 || slot >= mc.player.getInventory().items.size()) {
            return;
        }

        if (slot < 9) {
            mc.player.getInventory().selected = slot;
        } else {
            swapToHotbar(slot);
        }
    }

    private void swapToHotbar(int inventorySlot) {
        // 找到一个空的快捷栏位，或者使用第一个快捷栏位
        int hotbarSlot = -1;
        Inventory inventory = mc.player.getInventory();

        for (int i = 0; i < 9; i++) {
            if (inventory.getItem(i).isEmpty()) {
                hotbarSlot = i;
                break;
            }
        }

        if (hotbarSlot == -1) {
            hotbarSlot = inventory.selected;
        }

        // 执行交换
        if (hotbarSlot != -1) {
            mc.gameMode.handleInventoryMouseClick(
                    mc.player.containerMenu.containerId,
                    inventorySlot,
                    hotbarSlot,
                    net.minecraft.world.inventory.ClickType.SWAP,
                    mc.player
            );

            inventory.selected = hotbarSlot;
        }
    }

    private void throwPearl() {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        mc.player.getCooldowns().addCooldown(Items.ENDER_PEARL, 0);
    }

    @Override
    public void onDisable() {
        wasPressed = false;
        super.onDisable();
    }

    public String getSuffix() {
        return onlyWhenHolding.getCurrentValue() ? "Holding" : "Auto";
    }
}