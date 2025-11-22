package shopstray.wtf.ui.notification;

import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.utils.SmoothAnimationTimer;
import shopstray.wtf.utils.Wrapper;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationManager implements Wrapper {
   private final List<Notification> notifications = new CopyOnWriteArrayList<>();

   public void addNotification(Notification notification) {
      if (!this.notifications.contains(notification)) {
         this.notifications.add(notification);
      }
   }

   public void onRenderShader(EventShader e) {
      if (notifications.isEmpty()) return;

      Window window = mc.getWindow();
      float screenWidth = window.getGuiScaledWidth();
      float screenHeight = window.getGuiScaledHeight();

      // 计算准星位置（屏幕中心）
      float crosshairX = screenWidth / 2.0F;
      float crosshairY = screenHeight / 2.0F;

      // 从准星下方开始显示通知
      float startY = crosshairY + 20.0F;

      for (Notification notification : this.notifications) {
         e.getStack().pushPose();

         float width = notification.getWidth();
         float height = notification.getHeight();

         SmoothAnimationTimer widthTimer = notification.getWidthTimer();
         SmoothAnimationTimer heightTimer = notification.getHeightTimer();
         SmoothAnimationTimer yOffsetTimer = notification.getYOffsetTimer();
         SmoothAnimationTimer alphaTimer = notification.getAlphaTimer();

         // 计算生命周期
         float lifeTime = (float)(System.currentTimeMillis() - notification.getCreateTime());
         boolean isExpiring = lifeTime > (float)notification.getMaxAge();

         if (isExpiring) {
            // 通知过期，开始消失动画
            widthTimer.target = 0.0F;
            heightTimer.target = 0.0F;
            yOffsetTimer.target = -30.0F; // 向上移动30像素
            alphaTimer.target = 0.0F; // 淡出

            if (widthTimer.isAnimationDone(true) && yOffsetTimer.isAnimationDone(true) && alphaTimer.isAnimationDone(true)) {
               this.notifications.remove(notification);
               e.getStack().popPose();
               continue; // 跳过已移除的通知
            }
         } else {
            // 正常显示
            widthTimer.target = width;
            heightTimer.target = height;
            yOffsetTimer.target = 0.0F; // 保持在原位
            alphaTimer.target = 1.0F; // 完全显示
         }

         widthTimer.update(true);
         heightTimer.update(true);
         yOffsetTimer.update(true);
         alphaTimer.update(true);

         // 计算位置（水平居中，准星下方，加上Y轴偏移）
         float x = crosshairX - widthTimer.value / 2.0F;
         float y = startY + yOffsetTimer.value;

         // 设置剪裁区域（防止通知超出屏幕）
         int scaleFactor = (int) window.getGuiScale();
         int scissorX = (int) (x * scaleFactor);
         int scissorY = (int) (window.getHeight() - (y + heightTimer.value) * scaleFactor);
         int scissorWidth = (int) (widthTimer.value * scaleFactor);
         int scissorHeight = (int) (heightTimer.value * scaleFactor);

         // 确保剪裁区域在屏幕范围内
         scissorX = Math.max(0, scissorX);
         scissorY = Math.max(0, scissorY);
         scissorWidth = Math.min(scissorWidth, window.getWidth() - scissorX);
         scissorHeight = Math.min(scissorHeight, window.getHeight() - scissorY);

         if (scissorWidth > 0 && scissorHeight > 0) {
            // 启用剪裁区域
            RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);

            // 渲染通知
            notification.renderShader(e.getStack(), x, y);

            // 禁用剪裁区域
            RenderSystem.disableScissor();
         }

         e.getStack().popPose();

         // 为下一个通知更新 Y 位置（使用原始位置，不考虑偏移）
         startY += height + 2.0F;
      }
   }

   public void onRender(EventRender2D e) {
      if (notifications.isEmpty()) return;

      Window window = mc.getWindow();
      float screenWidth = window.getGuiScaledWidth();
      float screenHeight = window.getGuiScaledHeight();

      // 计算准星位置（屏幕中心）
      float crosshairX = screenWidth / 2.0F;
      float crosshairY = screenHeight / 2.0F;

      // 从准星下方开始显示通知
      float startY = crosshairY + 20.0F;

      for (Notification notification : this.notifications) {
         e.getStack().pushPose();

         float width = notification.getWidth();
         float height = notification.getHeight();

         SmoothAnimationTimer widthTimer = notification.getWidthTimer();
         SmoothAnimationTimer heightTimer = notification.getHeightTimer();
         SmoothAnimationTimer yOffsetTimer = notification.getYOffsetTimer();
         SmoothAnimationTimer alphaTimer = notification.getAlphaTimer();

         // 计算生命周期
         float lifeTime = (float)(System.currentTimeMillis() - notification.getCreateTime());
         boolean isExpiring = lifeTime > (float)notification.getMaxAge();

         if (isExpiring) {
            // 通知过期，开始消失动画
            widthTimer.target = 0.0F;
            heightTimer.target = 0.0F;
            yOffsetTimer.target = -30.0F; // 向上移动30像素
            alphaTimer.target = 0.0F; // 淡出

            if (widthTimer.isAnimationDone(true) && yOffsetTimer.isAnimationDone(true) && alphaTimer.isAnimationDone(true)) {
               this.notifications.remove(notification);
               e.getStack().popPose();
               continue; // 跳过已移除的通知
            }
         } else {
            // 正常显示
            widthTimer.target = width;
            heightTimer.target = height;
            yOffsetTimer.target = 0.0F; // 保持在原位
            alphaTimer.target = 1.0F; // 完全显示
         }

         widthTimer.update(true);
         heightTimer.update(true);
         yOffsetTimer.update(true);
         alphaTimer.update(true);

         // 计算位置（水平居中，准星下方，加上Y轴偏移）
         float x = crosshairX - widthTimer.value / 2.0F;
         float y = startY + yOffsetTimer.value;

         // 设置剪裁区域（防止通知超出屏幕）
         int scaleFactor = (int) window.getGuiScale();
         int scissorX = (int) (x * scaleFactor);
         int scissorY = (int) (window.getHeight() - (y + heightTimer.value) * scaleFactor);
         int scissorWidth = (int) (widthTimer.value * scaleFactor);
         int scissorHeight = (int) (heightTimer.value * scaleFactor);

         // 确保剪裁区域在屏幕范围内
         scissorX = Math.max(0, scissorX);
         scissorY = Math.max(0, scissorY);
         scissorWidth = Math.min(scissorWidth, window.getWidth() - scissorX);
         scissorHeight = Math.min(scissorHeight, window.getHeight() - scissorY);

         if (scissorWidth > 0 && scissorHeight > 0) {
            // 启用剪裁区域
            RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);

            // 渲染通知
            notification.render(e.getStack(), x, y);

            // 禁用剪裁区域
            RenderSystem.disableScissor();
         }

         e.getStack().popPose();

         // 为下一个通知更新 Y 位置（使用原始位置，不考虑偏移）
         startY += height + 2.0F;
      }
   }

   // 添加快速创建通知的便捷方法
   public void addInfo(String message, long duration) {
      addNotification(new Notification(NotificationLevel.INFO, message, duration));
   }

   public void addWarning(String message, long duration) {
      addNotification(new Notification(NotificationLevel.WARNING, message, duration));
   }

   public void addError(String message, long duration) {
      addNotification(new Notification(NotificationLevel.ERROR, message, duration));
   }

   public void addSuccess(String message, long duration) {
      addNotification(new Notification(NotificationLevel.SUCCESS, message, duration));
   }

   // 清空所有通知
   public void clearAll() {
      notifications.clear();
   }

   // 获取通知数量
   public int getNotificationCount() {
      return notifications.size();
   }
}