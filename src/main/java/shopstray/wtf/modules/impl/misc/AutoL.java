//package shopstray.wtf.modules.impl.misc;
//
//
//import shopstray.wtf.events.api.EventTarget;
//import shopstray.wtf.events.api.types.EventType;
//import shopstray.wtf.events.impl.EventMotion;
//import shopstray.wtf.events.impl.EventPacket;
//import shopstray.wtf.events.impl.EventRespawn;
//import shopstray.wtf.modules.Category;
//import shopstray.wtf.modules.Module;
//import shopstray.wtf.modules.ModuleInfo;
//import shopstray.wtf.utils.TextUtils;
//import shopstray.wtf.utils.TimeHelper;
//import shopstray.wtf.values.ValueBuilder;
//import shopstray.wtf.values.impl.BooleanValue;
//import shopstray.wtf.values.impl.FloatValue;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Queue;
//import java.util.Random;
//import java.util.Set;
//import java.util.UUID;
//import java.util.concurrent.ConcurrentLinkedQueue;
//import java.util.concurrent.CopyOnWriteArraySet;
//
//import net.minecraft.client.multiplayer.PlayerInfo;
//import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
//
//@ModuleInfo(
//        name = "AutoL",
//        CNname = "自动嘲讽",
//        description = "Automatic send message when you killed someone!",
//        category = Category.MISC
//)
//public class AutoL extends Module {
//   Queue<String> messageQueue = new ConcurrentLinkedQueue<>();
//   FloatValue delay = ValueBuilder.create(this, "Delay")
//           .setDefaultFloatValue(6000.0F)
//           .setFloatStep(100.0F)
//           .setMinFloatValue(0.0F)
//           .setMaxFloatValue(15000.0F)
//           .build()
//           .getFloatValue();
//   private final List<BooleanValue> values = new ArrayList<>();
//   public static Set<String> attackedPlayers = new CopyOnWriteArraySet<>();
//   private final TimeHelper timer = new TimeHelper();
//   Random random = new Random();
//
//   private final String[] zhengZhengRiShang = {
//           "一破，卧龙出山",
//           "双连，一战成名",
//           "三连，举世皆惊",
//           "四连，天下无敌"
//   };
//
//   private int kills = 0;
//
//   @EventTarget
//   public void onRespawn(EventRespawn e) {
//      attackedPlayers.clear();
//      kills = 0;
//   }
//
//   @EventTarget
//   public void onPacket(EventPacket e) {
//      if (e.getPacket() instanceof ClientboundPlayerInfoRemovePacket && e.getType() == EventType.RECEIVE && mc.getConnection() != null) {
//         ClientboundPlayerInfoRemovePacket packet = (ClientboundPlayerInfoRemovePacket)e.getPacket();
//
//         for (UUID entry : packet.profileIds()) {
//            PlayerInfo playerInfo = mc.getConnection().getPlayerInfo(entry);
//            if (playerInfo != null) {
//               String playerName = playerInfo.getProfile().getName();
//               if (attackedPlayers.contains(playerName)) {
//                  String insult = playerName + " ";
//
//                  if (mc.getCurrentServer() == null || mc.getCurrentServer().ip.equals("mc.loyisa.cn")) return;
//
//                  kills++;
//                  if (kills <= 4) {
//                     insult += zhengZhengRiShang[kills - 1];
//                  } else {
//                     insult += TextUtils.read(kills) + "连，诛天灭地";
//
//                  }
//                  insult += " 你已被 Straylite 击毙";
//
//                  String message = String.format(insult);
//                  this.messageQueue.offer(message);
//                  attackedPlayers.remove(playerName);
//               }
//            }
//         }
//      }
//   }
//
//   @EventTarget
//   public void onMotion(EventMotion e) {
//      if (e.getType() == EventType.PRE) {
//         if (mc.player != null && mc.player.tickCount < 10) {
//            this.messageQueue.clear();
//            attackedPlayers.clear();
//            return;
//         }
//
//         if (this.timer.delay((double)this.delay.getCurrentValue()) && !this.messageQueue.isEmpty()) {
//            String message = this.messageQueue.poll();
//            mc.player.connection.sendChat(message);
//            this.timer.reset();
//         }
//      }
//   }
//}
//