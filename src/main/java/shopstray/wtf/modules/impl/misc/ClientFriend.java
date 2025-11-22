package shopstray.wtf.modules.impl.misc;

import shopstray.wtf.Naven;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.ui.notification.Notification;
import shopstray.wtf.ui.notification.NotificationLevel;
import shopstray.wtf.utils.TimeHelper;

@ModuleInfo(
   name = "ClientFriend",
   CNname = "客户端朋友",
   description = "Treat other users as friend!",
   category = Category.MISC
)
public class ClientFriend extends Module {
   public static TimeHelper attackTimer = new TimeHelper();

   @Override
   public void onDisable() {
      attackTimer.reset();
      Notification notification = new Notification(NotificationLevel.INFO, "You can attack other players after 15 seconds.", 15000L);
      Naven.getInstance().getNotificationManager().addNotification(notification);
   }
}
