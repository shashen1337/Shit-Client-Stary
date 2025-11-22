package shopstray.wtf.ui.hud;

import shopstray.wtf.modules.ModuleManager;
import shopstray.wtf.ui.hud.impl.*;

public class HUDManager {

    public static void init() {
        ModuleManager.registerModule(
                new Effects(),
                new EditColor(),
                new InventoryHud(),
                new ModuleList(),
                new FontWatermark(),
                new SessionHUD(),
                new TargetHud(),
                new EditHUD()
        );
    }
}
