package shopstray.wtf.modules;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventKey;
import shopstray.wtf.events.impl.EventMouseClick;
import shopstray.wtf.exceptions.NoSuchModuleException;
import shopstray.wtf.modules.impl.combat.*;
import shopstray.wtf.modules.impl.misc.*;
import shopstray.wtf.modules.impl.move.*;
import shopstray.wtf.modules.impl.player.*;
import shopstray.wtf.modules.impl.render.*;
import shopstray.wtf.ui.hud.HUDManager;
import shopstray.wtf.utils.Wrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager implements Wrapper {
    private static final Logger log = LogManager.getLogger(ModuleManager.class);
    private static final List<Module> modules = new ArrayList<>();
    private static final Map<Class<? extends Module>, Module> classMap = new HashMap<>();
    private static final Map<String, Module> nameMap = new HashMap<>();

    public ModuleManager() {
        try {
            this.initModules();
            this.modules.sort((o1, o2) -> o1.getName().compareToIgnoreCase(o2.getName()));
        } catch (Exception var2) {
            log.error("Failed to initialize modules", var2);
            throw new RuntimeException(var2);
        }

        Naven.getInstance().getEventManager().register(this);
    }

    private void initModules() {
        HUDManager.init();
        this.registerModule(
                new Aura(),
                new HUD(),
                new NameTags(),
                new ChestStealer(),
                new InventoryCleaner(),
                new Scaffold(),
                new AntiBots(),
                new Sprint(),
                new ChestESP(),
                new ClickGUIModule(),
//                new ESP2D(),
                new Teams(),
                new Glow(),
                new AutoMLG(),
                new ClientFriend(),
                new NoJumpDelay(),
                new FastPlace(),
                new AntiFireball(),
                new Animations(),
                new Stuck(),
                new ScoreboardSpoof(),
                new AutoTools(),
                new ViewClip(),
                new AutoWeapon(),
                new Disabler(),
                new Projectile(),
                new TimeChanger(),
                new FullBright(),
                new NameProtect(),
                new NoHurtCam(),
                new AutoClicker(),
                new AntiBlindness(),
                new AntiNausea(),
                new Scoreboard(),
                new PearlPrediction(),
                new Compass(),
                new Blink(),
                new FastWeb(),
//                new AutoL(),
                new MiddleClickPearl(),
                new AttackCrystal(),
                new NoRender(),
                new Eagle(),
                new SafeWalk(),
                new ItemPhysic(),
                new AimAssist(),
//                new MotionBlur(),
                new Helper(),
                new NoSlow(),
                new LongJump(),
                new BackTrack(),
                new MotionCamera(),
                new NoFall(),
                new SuperKnockBack()
        );
    }

    public static void registerModule(Module... modules) {
        for (Module module : modules) {
            registerModule(module);
        }
    }

    private static void registerModule(Module module) {
        module.initModule();
        modules.add(module);
        classMap.put((Class<? extends Module>) module.getClass(), module);
        nameMap.put(module.getName().toLowerCase(), module);
    }

    public List<Module> getModulesByCategory(Category category) {
        List<Module> modules = new ArrayList<>();

        for (Module module : this.modules) {
            if (module.getCategory() == category) {
                modules.add(module);
            }
        }

        return modules;
    }

    public static <T extends Module> T getModule(Class<T> clazz) {
        for (Module module : modules) {
            if (module.getClass().equals(clazz)) {
                return clazz.cast(module);
            }
        }
        return null;
    }

    public Module getModule(String name) {
        Module module = this.nameMap.get(name.toLowerCase());
        if (module == null) {
            throw new NoSuchModuleException();
        } else {
            return module;
        }
    }

    @EventTarget
    public void onKey(EventKey e) {
        if (e.isState() && mc.screen == null) {
            for (Module module : this.modules) {
                if (module.getKey() == e.getKey()) {
                    module.toggle();
                }
            }
        }
    }

    @EventTarget
    public void onKey(EventMouseClick e) {
        if (!e.isState() && (e.getKey() == 3 || e.getKey() == 4)) {
            for (Module module : this.modules) {
                if (module.getKey() == -e.getKey()) {
                    module.toggle();
                }
            }
        }
    }

    public List<Module> getModules() {
        return this.modules;
    }
}
