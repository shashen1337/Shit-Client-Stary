package shopstray.wtf.utils.rotation;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventAttackYaw;
import shopstray.wtf.events.impl.EventFallFlying;
import shopstray.wtf.events.impl.EventJump;
import shopstray.wtf.events.impl.EventMotion;
import shopstray.wtf.events.impl.EventMoveInput;
import shopstray.wtf.events.impl.EventPositionItem;
import shopstray.wtf.events.impl.EventRayTrace;
import shopstray.wtf.events.impl.EventRespawn;
import shopstray.wtf.events.impl.EventRotationAnimation;
import shopstray.wtf.events.impl.EventRunTicks;
import shopstray.wtf.events.impl.EventStrafe;
import shopstray.wtf.events.impl.EventUseItemRayTrace;
import shopstray.wtf.modules.impl.combat.AimAssist;
import shopstray.wtf.modules.impl.combat.AttackCrystal;
import shopstray.wtf.modules.impl.combat.Aura;
import shopstray.wtf.modules.impl.player.AutoMLG;
import shopstray.wtf.modules.impl.move.LongJump;
import shopstray.wtf.modules.impl.player.Scaffold;
import shopstray.wtf.utils.MoveUtils;
import shopstray.wtf.utils.Vector2f;
import shopstray.wtf.utils.Wrapper;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.util.Mth;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RotationManager implements Wrapper {
   private static final Logger log = LogManager.getLogger(RotationManager.class);
   public static Vector2f rotations;
   public static Vector2f lastRotations;
   public static Vector2f animationRotation;
   public static Vector2f lastAnimationRotation;
   public static boolean active = false;

   // Event call status flags (monotonic, do not reset)
   private static boolean evRespawn;
   private static boolean evRunTicks;
   private static boolean evAnimation;
   private static boolean evPre;
   private static boolean evMoveInput;
   private static boolean evRayTrace;
   private static boolean evItemRayTrace;
   private static boolean evStrafe;
   private static boolean evJump;
   private static boolean evPositionItem;
   private static boolean evFallFlying;
   private static boolean evAttack;

   // Last snapshot for change detection
   private static boolean last_evRespawn;
   private static boolean last_evRunTicks;
   private static boolean last_evAnimation;
   private static boolean last_evPre;
   private static boolean last_evMoveInput;
   private static boolean last_evRayTrace;
   private static boolean last_evItemRayTrace;
   private static boolean last_evStrafe;
   private static boolean last_evJump;
   private static boolean last_evPositionItem;
   private static boolean last_evFallFlying;
   private static boolean last_evAttack;
   private static long lastSummaryMs;

   private static void tryLogSummary() {
      long now = System.currentTimeMillis();
      boolean changed = evRespawn != last_evRespawn
              || evRunTicks != last_evRunTicks
              || evAnimation != last_evAnimation
              || evPre != last_evPre
              || evMoveInput != last_evMoveInput
              || evRayTrace != last_evRayTrace
              || evItemRayTrace != last_evItemRayTrace
              || evStrafe != last_evStrafe
              || evJump != last_evJump
              || evPositionItem != last_evPositionItem
              || evFallFlying != last_evFallFlying
              || evAttack != last_evAttack;
      if (!changed && now - lastSummaryMs < 10_000L) {
         return;
      }
      lastSummaryMs = now;
      last_evRespawn = evRespawn;
      last_evRunTicks = evRunTicks;
      last_evAnimation = evAnimation;
      last_evPre = evPre;
      last_evMoveInput = evMoveInput;
      last_evRayTrace = evRayTrace;
      last_evItemRayTrace = evItemRayTrace;
      last_evStrafe = evStrafe;
      last_evJump = evJump;
      last_evPositionItem = evPositionItem;
      last_evFallFlying = evFallFlying;
      last_evAttack = evAttack;
//      log.info("[RotationManager] summary: respawn={}, runTicks={}, animation={}, pre={}, moveInput={}, rayTrace={}, itemRayTrace={}, strafe={}, jump={}, positionItem={}, fallFlying={}, attack={}, active={}, rotations={}, lastRotations={}",
//              evRespawn, evRunTicks, evAnimation, evPre, evMoveInput, evRayTrace, evItemRayTrace, evStrafe, evJump, evPositionItem, evFallFlying, evAttack, active, rotations, lastRotations);
   }

   public static void setRotations(Vector2f rotations) {
      RotationManager.rotations = applyGCDFix(lastRotations, rotations);
   }

   public static Vector2f applyGCDFix(Vector2f prevRotation, Vector2f currentRotation) {
      final float f = (float) (mc.options.sensitivity().get().floatValue() * (1 + Math.random() / 100000) * 0.6F + 0.2F);
      final double gcd = f * f * f * 8.0F * 0.15D;
      final float yaw = limitYaw180(prevRotation.x + (float) (Math.round((currentRotation.x - prevRotation.x) / gcd) * gcd));
      final float pitch = limitPitch90(prevRotation.y + (float) (Math.round((currentRotation.y - prevRotation.y) / gcd) * gcd));

      return new Vector2f(yaw, pitch);
   }

   public static float limitYaw180(float yaw) {
      return Mth.wrapDegrees(yaw);
   }

   public static float limitPitch90(float pitch) {
      return Mth.clamp(pitch, -90, 90);
   }

   @EventTarget
   public void onRespawn(EventRespawn e) {
      lastRotations = null;
      rotations = null;
      evRespawn = true;
   }

   @EventTarget(4)
   public void updateGlobalYaw(EventRunTicks e) {
      evRunTicks = true;
      if (e.getType() == EventType.PRE && mc.player != null) {
         Aura aura = (Aura)Naven.getInstance().getModuleManager().getModule(Aura.class);
         Scaffold scaffold = (Scaffold)Naven.getInstance().getModuleManager().getModule(Scaffold.class);
         AttackCrystal attackCrystal = (AttackCrystal)Naven.getInstance().getModuleManager().getModule(AttackCrystal.class);
         AutoMLG autoMLG = (AutoMLG)Naven.getInstance().getModuleManager().getModule(AutoMLG.class);
         AimAssist aimAssist = (AimAssist)Naven.getInstance().getModuleManager().getModule(AimAssist.class);
         LongJump longJump = (LongJump)Naven.getInstance().getModuleManager().getModule(LongJump.class);
         active = true;
         if (autoMLG.isEnabled() && autoMLG.rotation) {
            setRotations(new Vector2f(mc.player.getYRot(), 90.0F));
         } else if (longJump.isEnabled() && LongJump.rotation != null) {
            setRotations(LongJump.rotation.toVec2f());
         } else if (attackCrystal.isEnabled() && AttackCrystal.rotations != null) {
            setRotations(new Vector2f(AttackCrystal.rotations.x, AttackCrystal.rotations.y));
         } else if (scaffold.isEnabled() && scaffold.rots != null) {
            setRotations(new Vector2f(scaffold.rots.x, scaffold.rots.y));
         } else if (aura.isEnabled() && Aura.target != null && Aura.rotation != null) {
            setRotations(new Vector2f(Aura.rotation.x, Aura.rotation.y));
         } else if (!aimAssist.isEnabled() || !aimAssist.working) {
            active = false;
         } else if (aimAssist.slientaim) {
            setRotations(new Vector2f(aimAssist.targetRotation.x, aimAssist.targetRotation.y));
         }
      }
      tryLogSummary();
   }

   @EventTarget
   public void onAnimation(EventRotationAnimation e) {
      evAnimation = true;
      if (animationRotation != null && lastAnimationRotation != null) {
         e.setYaw(animationRotation.x);
         e.setLastYaw(lastAnimationRotation.x);
         e.setPitch(animationRotation.y);
         e.setLastPitch(lastAnimationRotation.y);
      }
   }

   @EventTarget(4)
   public void onPre(EventMotion e) {
      evPre = true;
      if (e.getType() == EventType.PRE) {
         if (rotations == null || lastRotations == null) {
            rotations = lastRotations = new Vector2f(mc.player.getYRot(), mc.player.getXRot());
         }

         lastAnimationRotation = animationRotation;
         float yaw = rotations.x;
         float pitch = rotations.y;
         if (!Float.isNaN(yaw) && !Float.isNaN(pitch) && active) {
            e.setYaw(yaw);
            e.setPitch(pitch);
         }

         Scaffold scaffold = (Scaffold)Naven.getInstance().getModuleManager().getModule(Scaffold.class);
         if (scaffold.isEnabled() && scaffold.mode.isCurrentMode("Normal") && scaffold.snap.getCurrentValue() && scaffold.hideSnap.getCurrentValue()) {
            animationRotation = scaffold.correctRotation;
         } else {
            animationRotation = new Vector2f(e.getYaw(), e.getPitch());
         }

         lastRotations = new Vector2f(e.getYaw(), e.getPitch());
      }
   }

   @EventTarget
   public void onMove(EventMoveInput event) {
      if (active && rotations != null) {
         float yaw = rotations.x;
         MoveUtils.fixMovement(event, yaw);
      }
      evMoveInput = true;
   }

   @EventTarget
   public void onMove(EventRayTrace event) {
      evRayTrace = true;
      if (rotations != null && event.entity == mc.player && active) {
         event.setYaw(rotations.x);
         event.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onItemRayTrace(EventUseItemRayTrace event) {
      evItemRayTrace = true;
      if (rotations != null && active) {
         event.setYaw(rotations.x);
         event.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onStrafe(EventStrafe event) {
      evStrafe = true;
      if (active && rotations != null) {
         event.setYaw(rotations.x);
      }
   }

   @EventTarget
   public void onJump(EventJump event) {
      evJump = true;
      if (active && rotations != null) {
         event.setYaw(rotations.x);
      }
   }

   @EventTarget(0)
   public void onPositionItem(EventPositionItem e) {
      evPositionItem = true;
      if (active && rotations != null) {
         PosRot packet = (PosRot)e.getPacket();
         PosRot newPacket = new PosRot(packet.getX(0.0), packet.getY(0.0), packet.getZ(0.0), rotations.getX(), rotations.getY(), packet.isOnGround());
         e.setPacket(newPacket);
      }
   }

   @EventTarget
   public void onFallFlying(EventFallFlying e) {
      evFallFlying = true;
      if (rotations != null) {
         e.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onAttack(EventAttackYaw e) {
      evAttack = true;
      if (rotations != null) {
         e.setYaw(rotations.x);
      }
   }
}
