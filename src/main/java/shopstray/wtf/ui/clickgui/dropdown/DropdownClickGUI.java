package shopstray.wtf.ui.clickgui.dropdown;

import shopstray.wtf.Naven;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleManager;
import shopstray.wtf.modules.impl.render.ClickGUIModule;
import shopstray.wtf.modules.impl.render.HUD;
import shopstray.wtf.utils.*;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.values.Value;
import shopstray.wtf.values.impl.BooleanValue;
import shopstray.wtf.values.impl.FloatValue;
import shopstray.wtf.values.impl.ModeValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DropdownClickGUI extends Screen implements Wrapper {
   public static final DropdownClickGUI INSTANCE = new DropdownClickGUI();
   private final List<Frame> frames;

   // 主GUI动画
   private float animProgress = 0f;
   private boolean isClosing = false;
   private static final float ANIM_DURATION = 0.5f;
   private static final float OVERSHOOT_INTENSITY = 1.2f;
   private long animStartTime;

   private int scrollOffset = 0;
   private static final int SCROLL_AMOUNT = 15;
   private boolean reverseScroll = true;

   public DropdownClickGUI() {
      super(net.minecraft.network.chat.Component.nullToEmpty("Stray Client"));
      frames = new ArrayList<>();
      int offset = 18;

      for (Category category : Category.values()) {
         frames.add(new Frame(offset, 20, 150, 20, category));
         offset += 155;
      }

      // 初始化时间戳
      animStartTime = System.currentTimeMillis();
   }

   @Override
   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      if (mc == null || mc.player == null || mc.level == null) return;

      updateAnimation(partialTicks);

      if (isClosing && animProgress <= 0f) {
         super.onClose();
         return;
      }

      float bgAlpha = Mth.lerp(animProgress, 0f, 0.4f);
      renderBackgroundFade(guiGraphics, bgAlpha);

      float scale = calculateScale();

      int screenWidth = mc.getWindow().getGuiScaledWidth();
      int screenHeight = mc.getWindow().getGuiScaledHeight();
      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(screenWidth / 2f, screenHeight / 2f, 0);
      guiGraphics.pose().scale(scale, scale, 1f);
      guiGraphics.pose().translate(-screenWidth / 2f, -screenHeight / 2f, 0);
      guiGraphics.pose().translate(0, scrollOffset, 0);

      for (Frame frame : frames) {
         frame.render(guiGraphics,
                 (int) ((mouseX - screenWidth / 2f) / scale + screenWidth / 2f),
                 (int) ((mouseY - screenHeight / 2f) / scale + screenHeight / 2f - scrollOffset),
                 partialTicks
         );
         frame.updatePosition(mouseX, mouseY - scrollOffset);
      }

      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.pose().popPose();
   }

   private void updateAnimation(float partialTicks) {
      long currentTime = System.currentTimeMillis();
      float elapsed = (currentTime - animStartTime) / 1000f;

      if (isClosing) {
         animProgress = Mth.clamp(1f - (elapsed / ANIM_DURATION), 0f, 1f);
         if (animProgress <= 0f) {
            super.onClose();
         }
      } else {
         animProgress = Mth.clamp(elapsed / ANIM_DURATION, 0f, 1f);
      }
   }

   private float calculateScale() {
      return easeOutBack(animProgress);
   }

   private float easeOutBack(float t) {
      float c1 = 1.70158f * OVERSHOOT_INTENSITY;
      float c3 = c1 + 1f;
      return 1 + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2);
   }

   private void renderBackgroundFade(GuiGraphics guiGraphics, float alpha) {
      int alphaValue = (int) (Mth.clamp(alpha, 0f, 0.4f) * 255);
      guiGraphics.fill(0, 0, this.width, this.height, (alphaValue << 24));
   }

   @Override
   public void onClose() {
      if (!isClosing) {
         isClosing = true;
         animStartTime = System.currentTimeMillis();
      }
      ModuleManager.getModule(ClickGUIModule.class).setEnabled(false);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
      if (mc == null || mc.player == null || mc.level == null || !isAnimationFinished()) return false;

      scrollOffset += (delta > 0 ? (reverseScroll ? SCROLL_AMOUNT : -SCROLL_AMOUNT) : (reverseScroll ? -SCROLL_AMOUNT : SCROLL_AMOUNT));
      scrollOffset = (int) (scrollOffset * 0.9);
      return true;
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (mc == null || mc.player == null || mc.level == null || !isAnimationFinished()) return false;

      for (Frame frame : frames) {
         frame.mouseReleased(mouseX, mouseY - scrollOffset, button);
      }
      return super.mouseReleased(mouseX, mouseY, button);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (mc == null || mc.player == null || mc.level == null || !isAnimationFinished()) return false;

      for (Frame frame : frames) {
         frame.mouseClicked(mouseX, mouseY - scrollOffset, button);
      }
      return super.mouseClicked(mouseX, mouseY, button);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode == 1) {  // Escape key
         onClose();
         return true;
      }

      return super.keyPressed(keyCode, scanCode, modifiers);
   }

   private boolean isAnimationFinished() {
      return isClosing ? animProgress <= 0f : animProgress >= 1f;
   }

   private boolean isHovering(float x, float y, float width, float height, double mouseX, double mouseY) {
      return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
   }

   @Override
   protected void init() {
      if (mc == null || mc.player == null || mc.level == null) return;

      animProgress = 0f;
      isClosing = false;
      scrollOffset = 0;

      // 重新设置动画开始时间
      animStartTime = System.currentTimeMillis();

      super.init();
   }

   // ==================== 内部类 Frame ====================
   public class Frame implements Wrapper {
      public static float offsetY; // Vertical offset
      public int x, y, dragX, dragY, width, height;
      public Category category;
      public boolean dragging, extended;
      private final List<ModuleRenderer> renderers;
      private float openProgress;
      public static final int ANIMATION_DURATION = 1000; // Milliseconds
      public long lastToggleTime;

      public Frame(int x, int y, int width, int height, Category category) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.category = category;
         this.dragging = false;
         this.extended = true;
         this.openProgress = 0f;
         this.renderers = new ArrayList<>();

         int offset = height;
         for (Module mod : Naven.getInstance().getModuleManager().getModulesByCategory(category)) {
            renderers.add(new ModuleRenderer(mod, this, offset));
            offset += height;
         }
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
         // Update animation
         updateAnimation();

         // Draw Module Category Background
         RoundedUtils.drawRoundedRect(guiGraphics.pose(), x, y, width, height - 2, 0.0F,
                 new Color(0, 0, 0, 100));

         // Draw Module Category NAME
         String moduleName = category.getDisplayName();
         Fonts.bold.render(guiGraphics.pose(), moduleName, x + 5, y + 4, Color.WHITE, false, 0.35f);

         // Draw Module Animation
         if (openProgress > 0) {
            int yOffset = height;
            for (ModuleRenderer renderer : renderers) {
               int moduleHeight = (int) (renderer.getHeight() * openProgress);
               if (moduleHeight > 0) {
                  renderer.render(guiGraphics, mouseX, mouseY, delta, x, y + yOffset, width, moduleHeight);
                  yOffset += moduleHeight;
               }
            }
         }
      }

      public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
         if (isHovered(mouseX, mouseY)) {
            if (mouseButton == 0) {
               dragging = true;
               dragX = (int) (mouseX - x);
               dragY = (int) (mouseY - y);
            } else if (mouseButton == 1) {
               extended = !extended;
               lastToggleTime = System.currentTimeMillis();
               refreshModules();
            }
         }

         if (extended) {
            int yOffset = height;
            for (ModuleRenderer renderer : renderers) {
               int moduleHeight = (int) (renderer.getHeight() * openProgress);
               if (mouseY >= y + yOffset && mouseY <= y + yOffset + moduleHeight) {
                  renderer.mouseClicked(mouseX, mouseY, mouseButton);
                  break;
               }
               yOffset += moduleHeight;
            }
         }
      }

      public void mouseReleased(double mouseX, double mouseY, int mouseButton) {
         for (ModuleRenderer renderer : renderers) {
            renderer.mouseReleased(mouseX, mouseY, mouseButton);
         }
         if (mouseButton == 0 && dragging) dragging = false;
      }

      public boolean isHovered(double mouseX, double mouseY) {
         return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
      }

      public void updatePosition(double mouseX, double mouseY) {
         if (dragging) {
            x = (int) (mouseX - dragX);
            y = (int) (mouseY - dragY);
         }
      }

      public void updateButtons() {
         int offset = height;
         for (ModuleRenderer renderer : renderers) {
            renderer.offset = offset;
            offset += renderer.getHeight();
         }
      }

      public void refreshModules() {
         // Save current module expanded states
         Map<Module, Boolean> moduleStates = new HashMap<>();
         for (ModuleRenderer renderer : this.renderers) {
            moduleStates.put(renderer.module, renderer.extended);
         }

         // Save current frame expanded state
         boolean wasExtended = this.extended;

         // Reinitialize renderers
         renderers.clear();
         int offset = height;
         for (Module mod : Naven.getInstance().getModuleManager().getModulesByCategory(category)) {
            ModuleRenderer renderer = new ModuleRenderer(mod, this, offset);

            // Restore module expanded state
            if (moduleStates.containsKey(mod)) {
               renderer.extended = moduleStates.get(mod);
               renderer.openProgress = renderer.extended ? 1f : 0f;
            }
            renderers.add(renderer);
            offset += height;
         }

         // Restore frame expanded state
         this.extended = wasExtended;
         this.lastToggleTime = System.currentTimeMillis();

         // Immediately expand or collapse without animation
         for (ModuleRenderer renderer : renderers) {
            renderer.openProgress = renderer.extended ? 1f : 0f;
         }
      }

      private void updateAnimation() {
         long currentTime = System.currentTimeMillis();
         float targetProgress = extended ? 1f : 0f;

         // Use interpolation for smooth animation
         float delta = (currentTime - lastToggleTime) / (float) ANIMATION_DURATION;
         openProgress = extended ?
                 Math.min(1, openProgress + delta) :
                 Math.max(0, openProgress - delta);

         // Add elastic effect
         if (Math.abs(openProgress - targetProgress) > 0.01f) {
            openProgress += (targetProgress - openProgress) * 0.2f;
         }
      }
   }

   public class ModuleRenderer implements Wrapper {
      public Module module;
      public Frame parent;
      public int offset;
      public List<Component> components;
      public boolean extended;
      private static final int COMPONENT_HEIGHT = 20;
      float openProgress;
      private long lastToggleTime;

      public ModuleRenderer(Module module, Frame parent, int offset) {
         this.module = module;
         this.parent = parent;
         this.offset = offset;
         this.extended = false;
         this.openProgress = 0f;
         this.lastToggleTime = 0;
         components = new ArrayList<>();

         int valueOffset = COMPONENT_HEIGHT;
         List<Value> values = Naven.getInstance().getValueManager().getValuesByHasValue(module);
         if (values != null) {
            for (Value value : values) {
               if (!value.isVisible()) continue;

               switch (value.getValueType()) {
                  case BOOLEAN:
                     components.add(new BoolValueComponent(value, this, valueOffset));
                     break;
                  case FLOAT:
                     components.add(new NumberValueComponent(value, this, valueOffset));
                     break;
                  case MODE:
                     components.add(new ModeValueComponent(value, this, valueOffset));
                     break;
               }
               valueOffset += COMPONENT_HEIGHT;
            }
         }
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, int x, int y, int width, int height) {
         // Update animation progress
         updateAnimation();

         // Draw module background
         RoundedUtils.drawRoundedRect(guiGraphics.pose(), x, y, width, height, 0.0F,
                 new Color(0, 0, 0, 100));

         // Prepare module name
         int textOffset = (int) (COMPONENT_HEIGHT / 2 - Fonts.harmony.getHeight(false, 0.35f) / 2);
         HUD hud = (HUD) Naven.getInstance().getModuleManager().getModule(HUD.class);
         String moduleName;
         moduleName = hud.lang.isCurrentMode("Chinese") ? module.getCNname() : module.getName();
         float scaleFactor = 1.0f;

         // Adjust scale if name is too long
         int moduleNameWidth = (int) Fonts.harmony.getWidth(moduleName, 0.35f);
         if (moduleNameWidth > width - 30) {
            scaleFactor = (float) (width - 30) / moduleNameWidth;
         }

         // Draw module name with scaling
         guiGraphics.pose().pushPose();
         guiGraphics.pose().translate(x + textOffset, y + textOffset, 0);
         guiGraphics.pose().scale(scaleFactor, scaleFactor, 1.0f);

         // Choose color based on module state
         int textColor = module.isEnabled() ? Color.WHITE.getRGB() : new Color(128, 134, 141, 255).getRGB();
         Fonts.harmony.render(guiGraphics.pose(), moduleName, 10, 0, new Color(textColor), false, 0.35f);
         guiGraphics.pose().popPose();

         // Draw expand/collapse button
         if (!components.isEmpty()) {
            Fonts.harmony.render(guiGraphics.pose(),
                    extended ? "-" : "+",
                    x + width - 10,
                    y + textOffset,
                    Color.WHITE, false, 0.35f);
         }

         // Render components
         if (openProgress > 0) {
            int componentY = y + COMPONENT_HEIGHT;
            for (Component component : components) {
               if (componentY + COMPONENT_HEIGHT <= y + height) {
                  component.render(guiGraphics, mouseX, mouseY, delta, x, componentY, width, COMPONENT_HEIGHT);
                  componentY += COMPONENT_HEIGHT;
               } else {
                  break;
               }
            }
         }
      }

      private void updateAnimation() {
         openProgress = extended ? 1f : 0f;
      }

      public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
         if (isHovered(mouseX, mouseY, parent.x, parent.y + offset, parent.width, COMPONENT_HEIGHT)) {
            if (mouseButton == 0) {
               module.setEnabled(!module.isEnabled());
            } else if (mouseButton == 1 && !components.isEmpty()) {
               extended = !extended;
               lastToggleTime = System.currentTimeMillis();
               parent.updateButtons();
            }
         }
         if (extended) {
            int componentY = parent.y + offset + COMPONENT_HEIGHT;
            for (Component component : components) {
               if (mouseY > componentY && mouseY < componentY + COMPONENT_HEIGHT) {
                  component.mouseClicked(mouseX, mouseY, mouseButton);
               }
               componentY += COMPONENT_HEIGHT;
            }
         }
      }

      public void mouseReleased(double mouseX, double mouseY, int mouseButton) {
         if (extended) {
            int componentY = parent.y + offset + COMPONENT_HEIGHT;
            for (Component component : components) {
               if (mouseY > componentY && mouseY < componentY + COMPONENT_HEIGHT) {
                  component.mouseReleased(mouseX, mouseY, mouseButton);
               }
               componentY += COMPONENT_HEIGHT;
            }
         }
      }

      public boolean isHovered(double mouseX, double mouseY, int x, int y, int width, int height) {
         return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
      }

      public int getHeight() {
         return COMPONENT_HEIGHT + Math.round((extended ? components.size() * COMPONENT_HEIGHT : 0) * openProgress);
      }
   }

   public abstract class Component implements Wrapper {
      public Value value;
      public ModuleRenderer parent;
      public int offset;

      public Component(Value value, ModuleRenderer parent, int offset) {
         this.value = value;
         this.parent = parent;
         this.offset = offset;
      }

      public boolean shouldRender() {
         return value.isVisible();
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, int x, int y, int width, int height) {
         if (!shouldRender()) return;

         RoundedUtils.drawRoundedRect(guiGraphics.pose(), x, y, width, height, 0.0F,
                 new Color(0, 0, 0, 120));

         int textOffset = (int) (height / 2 - Fonts.opensans.getHeight(false, 0.35f) / 2);

         Fonts.opensans.render(guiGraphics.pose(), value.getName(), x + 7, y + textOffset, Color.WHITE, false, 0.35f);
      }

      public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      }

      public void mouseReleased(double mouseX, double mouseY, int mouseButton) {
      }

      public boolean isHovered(double mouseX, double mouseY, int x, int y, int width, int height) {
         return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
      }
   }

   public class BoolValueComponent extends Component {
      private final BooleanValue booleanValue;

      public BoolValueComponent(Value value, ModuleRenderer parent, int offset) {
         super(value, parent, offset);
         if (!(value instanceof BooleanValue)) {
            throw new IllegalArgumentException("BooleanValue required");
         }
         this.booleanValue = (BooleanValue) value;
      }

      @Override
      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, int x, int y, int width, int height) {
         super.render(guiGraphics, mouseX, mouseY, delta, x, y, width, height);

         String text = String.valueOf(booleanValue.getCurrentValue());

         // Draw the value with color indication
         Fonts.opensans.render(guiGraphics.pose(), text,
                 x + 7 + (int)Fonts.opensans.getWidth(booleanValue.getName() + ": ", 0.35f),
                 y + (height / 2F - Fonts.opensans.getHeight(false, 0.35f) / 2F),
                 booleanValue.getCurrentValue() ? Color.GREEN : Color.RED, false, 0.35f);

         // Draw the colon
         Fonts.opensans.render(guiGraphics.pose(), ": ",
                 x + 7 + (int)Fonts.opensans.getWidth(booleanValue.getName(), 0.35f),
                 y + (height / 2F - Fonts.opensans.getHeight(false, 0.35f) / 2F), Color.WHITE, false, 0.35f);
      }

      @Override
      public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
         if (isHovered(mouseX, mouseY, parent.parent.x, parent.parent.y + parent.offset + offset,
                 parent.parent.width, parent.parent.height) && mouseButton == 0) {
            booleanValue.setCurrentValue(!booleanValue.getCurrentValue());
            // Refresh state
            parent.parent.refreshModules();
         }
      }
   }

   public class ModeValueComponent extends Component {
      private final ModeValue modeValue;

      public ModeValueComponent(Value value, ModuleRenderer parent, int offset) {
         super(value, parent, offset);
         if (!(value instanceof ModeValue)) {
            throw new IllegalArgumentException("ModeValue required");
         }
         this.modeValue = (ModeValue) value;
      }

      @Override
      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, int x, int y, int width, int height) {
         super.render(guiGraphics, mouseX, mouseY, delta, x, y, width, height);

         String text = modeValue.getCurrentMode();

         // Draw the mode value
         Fonts.opensans.render(guiGraphics.pose(), text,
                 x + 7 + (int)Fonts.opensans.getWidth(modeValue.getName() + ": ", 0.35f),
                 y + (height / 2F - Fonts.opensans.getHeight(false, 0.35f) / 2F), Color.WHITE, false, 0.35f);

         // Draw the colon
         Fonts.opensans.render(guiGraphics.pose(), ": ",
                 x + 7 + (int)Fonts.opensans.getWidth(modeValue.getName(), 0.35f),
                 y + (height / 2F - Fonts.opensans.getHeight(false, 0.35f) / 2F), Color.WHITE, false, 0.35f);
      }

      @Override
      public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
         if (isHovered(mouseX, mouseY, parent.parent.x, parent.parent.y + parent.offset + offset,
                 parent.parent.width, parent.parent.height) && mouseButton == 0) {

            String[] modes = modeValue.getValues();
            if (modes == null || modes.length == 0) return;

            // 使用 getCurrentValue() 获取当前索引，然后循环到下一个
            int currentIndex = modeValue.getCurrentValue();
            int nextIndex = (currentIndex + 1) % modes.length;

            // 设置新值
            modeValue.setCurrentValue(nextIndex);
            // Refresh state
            parent.parent.refreshModules();
         }
      }
   }

   public class NumberValueComponent extends Component {
      private final FloatValue numValue;
      private boolean sliding = false;

      public NumberValueComponent(Value value, ModuleRenderer parent, int offset) {
         super(value, parent, offset);
         if (!(value instanceof FloatValue)) {
            throw new IllegalArgumentException("FloatValue required");
         }
         this.numValue = (FloatValue) value;
      }

      @Override
      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, int x, int y, int width, int height) {
         super.render(guiGraphics, mouseX, mouseY, delta, x, y, width, height);

         // Adjust parameters: right shift 3 pixels and adjust width
         final int xOffset = 3;
         final int adjustedWidth = width - xOffset;

         // Progress bar calculation
         float progress = (numValue.getCurrentValue() - numValue.getMinValue())
                 / (numValue.getMaxValue() - numValue.getMinValue());
         int renderWidth = (int) (progress * adjustedWidth);

         // Draw progress bar
         RoundedUtils.drawRoundedRect(guiGraphics.pose(),
                 x + xOffset,
                 y,
                 renderWidth,
                 height,
                 2.0F,
                 new Color(255, 255, 255, 140));

         // Sliding logic
         if (sliding) {
            double diff = MathUtils.clamp(mouseX - x, 0, width);
            float newValue = (float) (diff / width)
                    * (numValue.getMaxValue() - numValue.getMinValue())
                    + numValue.getMinValue();

            // Round to decimal
            numValue.setCurrentValue((float) MathUtils.roundToPlace(newValue, 2));
         }

         // Format current value
         float currentValue = numValue.getCurrentValue();
         String text = currentValue == (int) currentValue ?
                 String.valueOf((int) currentValue) :
                 String.valueOf(MathUtils.roundToPlace(currentValue, 2));

         // Text rendering
         Fonts.opensans.render(guiGraphics.pose(), text,
                 x + 7 + (int)Fonts.opensans.getWidth(numValue.getName() + ": ", 0.35f),
                 y + (height / 2F - Fonts.opensans.getHeight(false, 0.35f) / 2F), Color.WHITE, false, 0.35f);

         Fonts.opensans.render(guiGraphics.pose(), ": ",
                 x + 7 + (int)Fonts.opensans.getWidth(numValue.getName(), 0.35f),
                 y + (height / 2F - Fonts.opensans.getHeight(false, 0.35f) / 2F), Color.WHITE, false, 0.35f);
      }

      @Override
      public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
         if (isHovered(mouseX, mouseY, parent.parent.x, parent.parent.y + parent.offset + offset,
                 parent.parent.width, parent.parent.height) && mouseButton == 0) {
            sliding = true;
         }
      }

      @Override
      public void mouseReleased(double mouseX, double mouseY, int mouseButton) {
         sliding = false;
      }
   }
}