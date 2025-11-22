package shopstray.wtf.modules.impl.combat;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventPacket;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventRunTicks;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.ui.hud.impl.EditColor;
import shopstray.wtf.utils.ChatUtils;
import shopstray.wtf.utils.ColorUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.SmoothAnimationTimer;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;
import shopstray.wtf.values.impl.FloatValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.world.entity.player.Player;

import java.awt.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;


@ModuleInfo(
        name = "BackTrack",CNname = "回溯", description = "Hold someone in the air", category = Category.COMBAT)
public class BackTrack extends Module {

    public BooleanValue log = ValueBuilder.create(this, "Logging")
            .setDefaultBooleanValue(false)
            .build()
            .getBooleanValue();
    public BooleanValue OnGroundStop = ValueBuilder.create(this, "GroundStop")
            .setDefaultBooleanValue(false)
            .build()
            .getBooleanValue();
    public FloatValue maxpacket = ValueBuilder.create(this, "Max Packet")
            .setDefaultFloatValue(100F)
            .setFloatStep(1F)
            .setMinFloatValue(1F)
            .setMaxFloatValue(1000F)
            .build()
            .getFloatValue();
    public FloatValue range = ValueBuilder.create(this, "Range")
            .setDefaultFloatValue(3F)
            .setFloatStep(0.5F)
            .setMinFloatValue(1F)
            .setMaxFloatValue(6F)
            .build()
            .getFloatValue();
    public FloatValue delay = ValueBuilder.create(this, "Delay(Tick)")
            .setDefaultFloatValue(20F)
            .setFloatStep(1F)
            .setMinFloatValue(1F)
            .setMaxFloatValue(200F)
            .build()
            .getFloatValue();
    public BooleanValue onlyWhenAuraHasTarget = ValueBuilder.create(this, "KillAuraOnly")
            .setDefaultBooleanValue(true)
            .build()
            .getBooleanValue();
    public BooleanValue smartRelease = ValueBuilder.create(this, "Smart Release")
            .setDefaultBooleanValue(true)
            .build()
            .getBooleanValue();
    public BooleanValue smartPositionHandling = ValueBuilder.create(this, "Smart Pos")
            .setDefaultBooleanValue(true)
            .build()
            .getBooleanValue();
    public BooleanValue asyncPacketRelease = ValueBuilder.create(this, "Async Release")
            .setDefaultBooleanValue(false)
            .build()
            .getBooleanValue();
    public FloatValue packetReleaseDelay = ValueBuilder.create(this, "Packet Release Delay (ms)")
            .setDefaultFloatValue(5F)
            .setFloatStep(1F)
            .setMinFloatValue(0F)
            .setMaxFloatValue(50F)
            .setVisibility(() -> asyncPacketRelease.getCurrentValue())
            .build()
            .getFloatValue();

    public boolean btwork = false;
    private final LinkedBlockingDeque<Packet<?>> airKBQueue = new LinkedBlockingDeque<>();
    private final List<Integer> knockbackPositions = new ArrayList<>();
    private boolean isInterceptingAirKB = false;
    private int interceptedPacketCount = 0;
    private int delayTicks = 0;
    private boolean shouldCheckGround = false;
    private long lastDamageTime = 0;
    private boolean wasInCombat = false;
    private int combatTicks = 0;
    private int consecutivePositionPackets = 0;
    private long lastPositionPacketTime = 0;

    private long lastAttackTime = 0;
    private int lastAttackTimes = 0;
    private final SmoothAnimationTimer progress = new SmoothAnimationTimer(0.0F, 0.2F);
    private final ScheduledExecutorService packetExecutor = Executors.newSingleThreadScheduledExecutor();

    // 渲染
    private static final float PROGRESS_BAR_WIDTH = 200.0f;
    private static final float PROGRESS_BAR_HEIGHT = 4.0f;
    private static final float PROGRESS_BAR_Y_OFFSET = 100.0f;
    private static final int BACKGROUND_COLOR = 0x80FFFFFF;
    private static final int PROGRESS_COLOR = 0xFF942A2B;
    private static final int OVERFLOW_COLOR = 0xFF942A2B;
    private static final int COMBAT_COLOR = 0xFFFF0000;
    private static final float CORNER_RADIUS = 3.0f;

    @Override
    public void onEnable() {
        reset();
        lastAttackTime = 0;
        lastAttackTimes = 0;
    }

    @Override
    public void onDisable() {
        reset();
        packetExecutor.shutdown();
    }

    public int getPacketCount() {
        return airKBQueue.size();
    }

    public void reset() {
        releaseAirKBQueue();
        isInterceptingAirKB = false;
        interceptedPacketCount = 0;
        delayTicks = 0;
        shouldCheckGround = false;
        btwork = false;
        knockbackPositions.clear();
        combatTicks = 0;
        wasInCombat = false;
        consecutivePositionPackets = 0;
        lastPositionPacketTime = 0;
        progress.target = 0.0F;
        progress.value = 0.0F;
    }

    private void releaseAirKBQueue() {
        int packetCount = airKBQueue.size();
        if (packetCount == 0) return;

        if (asyncPacketRelease.getCurrentValue()) {
            packetExecutor.submit(() -> {
                int released = 0;
                while (!airKBQueue.isEmpty()) {
                    try {
                        Packet<?> packet = airKBQueue.poll();
                        if (packet != null && mc.getConnection() != null) {
                            ((Packet<ClientGamePacketListener>) packet).handle(mc.getConnection());
                            released++;

                            // 延迟释放下一个包
                            if (!airKBQueue.isEmpty()) {
                                Thread.sleep((long)packetReleaseDelay.getCurrentValue());
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                if (released > 0 && log.getCurrentValue()) {
                    ChatUtils.addChatMessage("[Backtrack] Released " + released + " packets");
                }
            });
        } else {
            while (!this.airKBQueue.isEmpty()) {
                try {
                    Packet<?> packet = this.airKBQueue.poll();
                    if (packet != null && mc.getConnection() != null) {
                        ((Packet<ClientGamePacketListener>) packet).handle(mc.getConnection());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (packetCount > 0 && log.getCurrentValue()) {
                ChatUtils.addChatMessage("[Backtrack] Released " + packetCount + " packets");
            }
        }

        interceptedPacketCount = 0;
        knockbackPositions.clear();
    }

    private boolean hasNearbyPlayers(float range) {
        if (mc.level == null || mc.player == null) return false;

        for (Player player : mc.level.players()) {
            if (player == mc.player) continue;
            if (player.isAlive() && mc.player.distanceTo(player) <= range) {
                return true;
            }
        }
        return false;
    }

    private boolean auraHasTarget() {
        if (!onlyWhenAuraHasTarget.getCurrentValue()) return true;

        try {
            Aura auraModule = (Aura) Naven.getInstance()
                    .getModuleManager()
                    .getModule(Aura.class);

            if (auraModule != null && auraModule.isEnabled()) {
                try {
                    Field attackTimesField = Aura.class.getDeclaredField("attackTimes");
                    attackTimesField.setAccessible(true);
                    int currentAttackTimes = attackTimesField.getInt(auraModule);

                    boolean isAttacking = currentAttackTimes > this.lastAttackTimes ||
                            (System.currentTimeMillis() - this.lastAttackTime < 500);

                    if (currentAttackTimes > this.lastAttackTimes) {
                        this.lastAttackTimes = currentAttackTimes;
                        this.lastAttackTime = System.currentTimeMillis();
                    }

                    return isAttacking && Aura.target != null;
                } catch (Exception e) {
                    return Aura.target != null;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    private boolean isInCombat() {
        if (auraHasTarget()) return true;
        return System.currentTimeMillis() - lastDamageTime < 5000;
    }

    private boolean shouldCheckForWorldReset() {
        if (!smartPositionHandling.getCurrentValue()) return false;

        long currentTime = System.currentTimeMillis();
        return currentTime - lastPositionPacketTime < 1000 && consecutivePositionPackets >= 2;
    }

    private void log(String message) {
        if (this.log.getCurrentValue()) {
            ChatUtils.addChatMessage("[Backtrack] " + message);
        }
    }

    @EventTarget
    public void onTick(EventRunTicks event) {
        if (mc.player == null) return;

        progress.update(true);

        boolean hasAuraTarget = auraHasTarget();

        if (isInterceptingAirKB && onlyWhenAuraHasTarget.getCurrentValue() && !hasAuraTarget) {
            log("KillAura target lost during backtrack, releasing packets immediately");
            releaseAirKBQueue();
            resetAfterRelease();
            return;
        }

        if(!hasAuraTarget && onlyWhenAuraHasTarget.getCurrentValue()){
            reset();
            return;
        }

        boolean inCombat = isInCombat();
        if (inCombat && !wasInCombat) {
            combatTicks = 0;
        }
        wasInCombat = inCombat;
        combatTicks++;

        btwork = isInterceptingAirKB || shouldCheckGround;

        if (delayTicks > 0) {
            delayTicks--;
            return;
        }

        if (!isInterceptingAirKB && hasNearbyPlayers(range.getCurrentValue())) {
            isInterceptingAirKB = true;
            shouldCheckGround = false;
            interceptedPacketCount = 0;
            airKBQueue.clear();
            knockbackPositions.clear();
            consecutivePositionPackets = 0;
            log("Start intercepting");
        }

        if (isInterceptingAirKB && smartRelease.getCurrentValue()) {
            boolean shouldRelease = false;

            if (interceptedPacketCount >= maxpacket.getCurrentValue()) {
                shouldRelease = true;
                log("Max packets reached");
            }
            else if (!hasNearbyPlayers(range.getCurrentValue())) {
                shouldRelease = true;
                log("No nearby players");
            }
            else if (!isInCombat()) {
                shouldRelease = true;
                log("Not in combat");
            }

            if (shouldRelease) {
                if (OnGroundStop.getCurrentValue()) {
                    shouldCheckGround = true;
                    log("Waiting for ground");
                } else {
                    log("Releasing packets");
                    releaseAirKBQueue();
                    resetAfterRelease();
                }
            }
        }

        if (shouldCheckGround && mc.player.onGround()) {
            log("Player landed");
            releaseAirKBQueue();
            resetAfterRelease();
        }
    }

    @EventTarget
    public void onShader(EventShader event) {
        if (this.isEnabled() && (!onlyWhenAuraHasTarget.getCurrentValue() || auraHasTarget())) {
            PoseStack poseStack = event.getStack();

            int startX = mc.getWindow().getGuiScaledWidth() / 2 - 60;
            int startY = mc.getWindow().getGuiScaledHeight() / 2 - 35;

            RoundedUtils.drawRoundedRect(poseStack, (float) (startX - 9.5), (float) (startY - 6.5), 140.0f, 36.0f, 4, new Color(0, 0, 0, 100));
        }
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        if (this.isEnabled() && (!onlyWhenAuraHasTarget.getCurrentValue() || auraHasTarget())) {
            PoseStack poseStack = event.getStack();

            int startX = mc.getWindow().getGuiScaledWidth() / 2 - 60;
            int startY = mc.getWindow().getGuiScaledHeight() / 2 - 35;

            EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
            Color color = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);

            float maxPacketValue = Math.max(1.0f, maxpacket.getCurrentValue());
            float targetProgress = Math.min(1.0f, interceptedPacketCount / maxPacketValue);
            progress.target = targetProgress * 100.0F;

            float progressWidth = 100.0f * (progress.value / 100.0F);

            //background
            RoundedUtils.drawRoundedRect(poseStack, (float) (startX - 9.5), (float) (startY - 6.5), 140.0f, 36.0f, 4, new Color(0, 0, 0, 100));
            //Progress bar
            RoundedUtils.drawRoundedRect(poseStack, startX + 10, (float) ((double) startY + 8.5), 100.0f, 8.0f, 0.0f, new Color(0, 0, 0, 210));
            RoundedUtils.drawRoundedRect(poseStack, startX + 10, (float) ((double) startY + 8.5), progressWidth, 8.0f, 0.0f,color);
            //Render font
            String text = "Tracking...";
            Fonts.bold.render(poseStack, text, (float) (startX + 10 + 50) - Fonts.bold.getWidth(text, 0.4) / 2.0f, (float) (startY - 4), new Color(255, 255, 255, 255), false, 0.4);
        }
    }

    private void resetAfterRelease() {
        isInterceptingAirKB = false;
        shouldCheckGround = false;
        delayTicks = (int) delay.getCurrentValue();
        consecutivePositionPackets = 0;
        log("Cooldown: " + delayTicks + " ticks");
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        if (mc.player == null || mc.getConnection() == null || !isInterceptingAirKB) {
            return;
        }

        if (!auraHasTarget() && onlyWhenAuraHasTarget.getCurrentValue()) {
            return;
        }

        if (event.getType() != EventType.RECEIVE) {
            return;
        }

        Packet<?> packet = event.getPacket();

        if (packet instanceof ClientboundPlayerPositionPacket) {
            consecutivePositionPackets++;
            lastPositionPacketTime = System.currentTimeMillis();

            if (!auraHasTarget() && onlyWhenAuraHasTarget.getCurrentValue()) {
                log("KillAura lost target, releasing all packets due to position update");
                releaseAirKBQueue();
                resetAfterRelease();
                event.setCancelled(false);
                return;
            }

            else if (shouldCheckForWorldReset()) {
                log("Detected possible world reset, releasing packets");
                releaseAirKBQueue();
                resetAfterRelease();
                event.setCancelled(false);
                return;
            }
            else {
                event.setCancelled(true);
                airKBQueue.add(packet);
                interceptedPacketCount++;
                log("Position packet" + interceptedPacketCount + " (Aura target still active)");
            }
        }
        else if (packet instanceof ClientboundSetEntityMotionPacket motionPacket) {
            if (motionPacket.getId() == mc.player.getId()) {
                event.setCancelled(true);
                airKBQueue.add(packet);
                interceptedPacketCount++;
                knockbackPositions.add(airKBQueue.size() - 1);
                log("Knockback packet" + interceptedPacketCount);
            }
        }
        else if (packet instanceof ClientboundSetHealthPacket healthPacket) {
            float health = healthPacket.getHealth();
            float lastHealth = mc.player.getHealth();
            if (health < lastHealth) {
                lastDamageTime = System.currentTimeMillis();
            }

            event.setCancelled(true);
            airKBQueue.add(packet);
            interceptedPacketCount++;
            log("Health packet #" + interceptedPacketCount);
        }
        else if (packet instanceof ClientboundUpdateMobEffectPacket effectPacket) {
            event.setCancelled(true);
            airKBQueue.add(packet);
            interceptedPacketCount++;
            log("Effect packet #" + interceptedPacketCount);
        }
        else {
            event.setCancelled(true);
            airKBQueue.add(packet);
            interceptedPacketCount++;
            log("Regular packet " + interceptedPacketCount);
        }
    }
    public String getSuffix(){
        return String.valueOf(maxpacket.getCurrentValue());
    }
}