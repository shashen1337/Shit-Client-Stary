package shopstray.wtf;

import shopstray.wtf.mixin.O.mixin.MixinLoader;
import shopstray.wtf.commands.CommandManager;
import shopstray.wtf.events.api.EventManager;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.api.types.EventType;
import shopstray.wtf.events.impl.EventRunTicks;
import shopstray.wtf.events.impl.EventShutdown;
import shopstray.wtf.files.FileManager;
import shopstray.wtf.modules.ModuleManager;
import shopstray.wtf.modules.impl.render.ClickGUIModule;
import shopstray.wtf.ui.notification.NotificationManager;
import shopstray.wtf.utils.*;
import shopstray.wtf.utils.auth.AuthUtils;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.utils.renderer.PostProcessRenderer;
import shopstray.wtf.utils.renderer.Shaders;
import shopstray.wtf.utils.rotation.RotationManager;
import shopstray.wtf.values.HasValueManager;
import shopstray.wtf.values.ValueManager;

import com.mojang.blaze3d.pipeline.RenderCall;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

public class Naven {
   public static final String CLIENT_VERSION = "b1";
   public static final String CLIENT_NAME = "Extreme";
   public static final String CLIENT_DISPLAY_NAME = "Extreme";
   private static Naven instance;
   private EventManager eventManager;
   private EventWrapper eventWrapper;
   private ValueManager valueManager;
   private HasValueManager hasValueManager;
   private RotationManager rotationManager;
   public ModuleManager moduleManager;
   private CommandManager commandManager;
   private FileManager fileManager;
   private NotificationManager notificationManager;
   public static float TICK_TIMER = 1.0F;
//   public static Queue<Runnable> skipTasks = new ConcurrentLinkedQueue<>();
   public static int skipTicks = 0;

   private Naven() {
      System.setProperty("sun.stdout.encoding", StandardCharsets.UTF_8.name());
      System.setProperty("file.encoding", StandardCharsets.UTF_8.name());
      System.setProperty("java.awt.headless", "false");
      instance = this;
      b();
   }

   public static void modRegister() {
      RenderSystem.recordRenderCall(new RenderCall() {
         @Override
         public void execute() {
            try {
               new Naven();
            } catch (Exception var1) {
               System.err.println("Failed to load client");
               var1.printStackTrace(System.err);
            }
         }
      });
   }

   private void b() {
      this.fileManager = new FileManager();
      this.eventManager = new EventManager();

      Shaders.init();
      PostProcessRenderer.init();

      try {
         Fonts.loadFonts();
      } catch (Exception e) {
         throw new RuntimeException(e);
      }

      this.eventWrapper = new EventWrapper();
      this.valueManager = new ValueManager();
      this.hasValueManager = new HasValueManager();
      this.moduleManager = new ModuleManager();
      this.rotationManager = new RotationManager();
      this.commandManager = new CommandManager();
      this.notificationManager = new NotificationManager();
      this.fileManager.load();
      this.moduleManager.getModule(ClickGUIModule.class).setEnabled(false);
      this.eventManager.register(getInstance());
      this.eventManager.register(this.eventWrapper);
      this.eventManager.register(new RotationManager());
      this.eventManager.register(new NetworkUtils());
      this.eventManager.register(new ServerUtils());
      this.eventManager.register(new EntityWatcher());
       this.eventManager.register(new AuthUtils());
      MinecraftForge.EVENT_BUS.addListener(eventWrapper::onClientChat);
      MixinLoader.init();
   }

   @EventTarget
   public void onShutdown(EventShutdown e) {
      this.fileManager.save();
      LogUtils.close();
   }

   @EventTarget(0)
   public void onEarlyTick(EventRunTicks e) {
      if (e.getType() == EventType.PRE) {
         TickTimeHelper.update();
      }
   }

   public static Naven getInstance() {
      return instance;
   }

   public EventManager getEventManager() {
      return this.eventManager;
   }

   public EventWrapper getEventWrapper() {
      return this.eventWrapper;
   }

   public ValueManager getValueManager() {
      return this.valueManager;
   }

   public HasValueManager getHasValueManager() {
      return this.hasValueManager;
   }

   public RotationManager getRotationManager() {
      return this.rotationManager;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public FileManager getFileManager() {
      return this.fileManager;
   }

   public NotificationManager getNotificationManager() {
      return this.notificationManager;
   }

    public Minecraft getMinecraft() {
       Minecraft minecraft = null;
       try {
          Class<?> classMinecraft = Class.forName("net.minecraft.client.Minecraft");
          for (Field field : classMinecraft.getDeclaredFields()) {
             if (field.getType() == classMinecraft) {
                field.setAccessible(true);
                minecraft = (Minecraft) field.get(null);
                field.setAccessible(false);
             }
          }
       } catch (Throwable e) {
          e.printStackTrace();
       }
       return minecraft;
    }
}
