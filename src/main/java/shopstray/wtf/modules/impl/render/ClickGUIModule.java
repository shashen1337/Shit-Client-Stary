package shopstray.wtf.modules.impl.render;

import net.minecraft.client.gui.screens.Screen;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.ui.clickgui.compact.CompactClickGUI;
import shopstray.wtf.ui.clickgui.dropdown.DropdownClickGUI;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.ModeValue;

@ModuleInfo(
        name = "ClickGUI",
        CNname = "功能菜单",
        category = Category.RENDER,
        description = "The ClickGUI"
)
public class ClickGUIModule extends Module {
   public ModeValue Mode = ValueBuilder.create(this, "Mode").setModes("Dropdown", "Compact").build().getModeValue();
   private Screen currentGUI = null;
   private String lastMode = "";

   @Override
   protected void initModule() {
      super.initModule();
      this.setKey(344);
   }

   @Override
   public void onEnable() {
      if (currentGUI == null || !lastMode.equals(Mode.getCurrentMode())) {
         createGUI();
         lastMode = Mode.getCurrentMode();
      }

      if (currentGUI != null) {
         mc.setScreen(currentGUI);
      }
   }

   private void createGUI() {
      switch (Mode.getCurrentMode()) {
         case "Dropdown":
            currentGUI = new DropdownClickGUI();
            break;
         case "Compact":
            currentGUI = new CompactClickGUI();
            break;
         default:
            currentGUI = new DropdownClickGUI(); // 默认回退
            break;
      }
   }

   public void refreshGUI() {
      createGUI();
      lastMode = Mode.getCurrentMode();
   }

   @Override
   public void onDisable() {
      if (mc.screen == currentGUI) {
         mc.setScreen(null);
      }
   }
}