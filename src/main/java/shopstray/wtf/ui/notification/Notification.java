package shopstray.wtf.ui.notification;

import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.SmoothAnimationTimer;
import shopstray.wtf.utils.renderer.Fonts;
import com.mojang.blaze3d.vertex.PoseStack;

import java.awt.Color;

public class Notification {
   private NotificationLevel level;
   private String message;
   private long maxAge;
   private long createTime = System.currentTimeMillis();
   private SmoothAnimationTimer widthTimer = new SmoothAnimationTimer(0.0F);
   private SmoothAnimationTimer heightTimer = new SmoothAnimationTimer(0.0F);
   private SmoothAnimationTimer yOffsetTimer = new SmoothAnimationTimer(0.0F); // Y轴偏移动画
   private SmoothAnimationTimer alphaTimer = new SmoothAnimationTimer(1.0F); // 透明度动画

   public Notification(NotificationLevel level, String message, long age) {
      this.level = level;
      this.message = message;
      this.maxAge = age;
   }

   public void renderShader(PoseStack stack, float x, float y) {
      float width = getWidth();
      float height = getHeight();

      // 绘制模糊背景
      RoundedUtils.drawRoundedRect(stack, x, y, width, height, 4, new Color(0, 0, 0, 100));
   }

   public void render(PoseStack stack, float x, float y) {
      float width = getWidth();
      float height = getHeight();

      // 计算进度条进度 (0.0 - 1.0)
      float progress = Math.max(0.0f, 1.0f - (float)(System.currentTimeMillis() - createTime) / maxAge);

      // 根据级别选择颜色
      Color backgroundColor = getBackgroundColor();
      Color progressColor = getProgressColor();
      Color textColor = Color.WHITE;

      // 应用透明度
      backgroundColor = applyAlpha(backgroundColor, alphaTimer.value);
      progressColor = applyAlpha(progressColor, alphaTimer.value);
      textColor = applyAlpha(textColor, alphaTimer.value);

      // 绘制背景
      RoundedUtils.drawRoundedRect(stack, x, y, width, height, 4, new Color(0, 0, 0, 100));

      // 绘制进度条背景
      RoundedUtils.drawRoundedRect(stack, x + 2, y + height - 4, width - 4, 2, 1,
              applyAlpha(new Color(60, 60, 60, 180), alphaTimer.value));

      // 绘制进度条
      float progressWidth = (width - 4) * progress;
      if (progressWidth > 0) {
         RoundedUtils.drawRoundedRect(stack, x + 2, y + height - 4, progressWidth, 2, 1, progressColor);
      }

      // 绘制图标和文字
      drawIcon(stack, x + 4, y + 4);
      Fonts.harmony.render(stack, this.message, x + 20.0F, y + 5.0F, textColor, false, 0.3f);
   }

   private Color applyAlpha(Color color, float alpha) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(),
              (int)(color.getAlpha() * alpha));
   }

   private void drawIcon(PoseStack stack, float x, float y) {
      Color iconColor = applyAlpha(getIconColor(), alphaTimer.value);
      Color iconTextColor = applyAlpha(Color.WHITE, alphaTimer.value);

      // 根据通知级别绘制不同的简单图标
      switch (level) {
         case INFO:
            Fonts.ico.render(stack, "A", x, y, iconColor, true, 0.45f);
            break;
         case WARNING:
            Fonts.ico.render(stack, "B", x, y, iconColor, true, 0.45f);
            break;
         case ERROR:
            Fonts.ico.render(stack, "C", x, y, iconColor, true, 0.45f);
            break;
         case SUCCESS:
            Fonts.ico.render(stack, "D", x, y, iconColor, true, 0.45f);
            break;
      }
   }

   private Color getBackgroundColor() {
      switch (level) {
         case INFO: return new Color(30, 30, 40, 220);
         case WARNING: return new Color(40, 30, 20, 220);
         case ERROR: return new Color(40, 20, 20, 220);
         case SUCCESS: return new Color(20, 40, 20, 220);
         default: return new Color(30, 30, 30, 220);
      }
   }

   private Color getProgressColor() {
      switch (level) {
         case INFO: return new Color(65, 135, 255);
         case WARNING: return new Color(255, 165, 0);
         case ERROR: return new Color(255, 65, 65);
         case SUCCESS: return new Color(65, 255, 65);
         default: return new Color(128, 128, 128);
      }
   }

   private Color getIconColor() {
      switch (level) {
         case INFO: return new Color(65, 135, 255);
         case WARNING: return new Color(255, 165, 0);
         case ERROR: return new Color(255, 65, 65);
         case SUCCESS: return new Color(65, 255, 65);
         default: return new Color(128, 128, 128);
      }
   }

   public float getWidth() {
      float stringWidth = Fonts.harmony.getWidth(this.message, 0.3f);
      return Math.max(stringWidth + 30.0F, 120.0F); // 最小宽度
   }

   public float getHeight() {
      return 24.0F;
   }

   // Getter 和 Setter 方法
   public NotificationLevel getLevel() { return level; }
   public String getMessage() { return message; }
   public long getMaxAge() { return maxAge; }
   public long getCreateTime() { return createTime; }
   public SmoothAnimationTimer getWidthTimer() { return widthTimer; }
   public SmoothAnimationTimer getHeightTimer() { return heightTimer; }
   public SmoothAnimationTimer getYOffsetTimer() { return yOffsetTimer; }
   public SmoothAnimationTimer getAlphaTimer() { return alphaTimer; }

   public void setLevel(NotificationLevel level) { this.level = level; }
   public void setMessage(String message) { this.message = message; }
   public void setMaxAge(long maxAge) { this.maxAge = maxAge; }
   public void setCreateTime(long createTime) { this.createTime = createTime; }
   public void setWidthTimer(SmoothAnimationTimer widthTimer) { this.widthTimer = widthTimer; }
   public void setHeightTimer(SmoothAnimationTimer heightTimer) { this.heightTimer = heightTimer; }
   public void setYOffsetTimer(SmoothAnimationTimer yOffsetTimer) { this.yOffsetTimer = yOffsetTimer; }
   public void setAlphaTimer(SmoothAnimationTimer alphaTimer) { this.alphaTimer = alphaTimer; }
}