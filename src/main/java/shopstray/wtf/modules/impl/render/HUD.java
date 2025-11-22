package shopstray.wtf.modules.impl.render;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.modules.impl.player.Blink;
import shopstray.wtf.modules.impl.player.Scaffold;
import shopstray.wtf.utils.ChatUtils;
import shopstray.wtf.utils.renderer.BlurUtils;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.utils.renderer.ShadowUtils;
import shopstray.wtf.utils.renderer.text.CustomTextRenderer;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.BooleanValue;

import shopstray.wtf.values.impl.FloatValue;
import org.lwjgl.opengl.GL11;
import shopstray.wtf.values.impl.ModeValue;

@ModuleInfo(
        name = "HUD",
        CNname = "视觉菜单",
        description = "Displays information on your screen",
        category = Category.RENDER
)
public class HUD extends Module {
    private boolean disableBlur = false;
    private boolean disableBloom = false;
    public ModeValue lang = ValueBuilder.create(this, "lang").setModes("English", "Chinese").build().getModeValue();
    private final BooleanValue blur = ValueBuilder.create(this, "Blur").setDefaultBooleanValue(false).build().getBooleanValue();
    private final FloatValue blurFPS = ValueBuilder.create(this, "Blur FPS")
            .setVisibility(this.blur::getCurrentValue)
            .setFloatStep(1.0F)
            .setDefaultFloatValue(90.0F)
            .setMinFloatValue(15.0F)
            .setMaxFloatValue(120.0F)
            .build()
            .getFloatValue();
    private final FloatValue strength = ValueBuilder.create(this, "Blur Strength")
            .setVisibility(this.blur::getCurrentValue)
            .setDefaultFloatValue(2.0F)
            .setMinFloatValue(0.0F)
            .setMaxFloatValue(19.0F)
            .setFloatStep(1.0F)
            .build()
            .getFloatValue();
    private final BooleanValue bloom = ValueBuilder.create(this, "Bloom").setDefaultBooleanValue(false).build().getBooleanValue();
    private final FloatValue bloomFPS = ValueBuilder.create(this, "Bloom FPS")
            .setVisibility(this.bloom::getCurrentValue)
            .setFloatStep(1.0F)
            .setDefaultFloatValue(90.0F)
            .setMinFloatValue(15.0F)
            .setMaxFloatValue(120.0F)
            .build()
            .getFloatValue();
    public BooleanValue moduleToggleSound = ValueBuilder.create(this, "Module Toggle Sound").setDefaultBooleanValue(true).build().getBooleanValue();
    public BooleanValue notification = ValueBuilder.create(this, "Notification").setDefaultBooleanValue(true).build().getBooleanValue();

    @EventTarget
    public void notification(EventRender2D e) {
        if (this.notification.getCurrentValue()) {
            Naven.getInstance().getNotificationManager().onRender(e);
        }
    }

    @EventTarget
    public void onShaders(EventShader e) {
        if (this.notification.getCurrentValue()) {
            Naven.getInstance().getNotificationManager().onRenderShader(e);
        }
    }

//   @EventTarget
//   public void onShader(EventShader e) {
//      if (this.notification.getCurrentValue() && e.getType() == EventType.SHADOW) {
//         //Client.getInstance().getNotificationManager().onRenderShadow(e);
//      }
//
//   }

    @EventTarget
    public void render(EventRender2D e) {
        CustomTextRenderer font1 = Fonts.opensans;

        if (Naven.getInstance().getModuleManager().getModule(Scaffold.class).isEnabled())
            return;

        if (Naven.getInstance().getModuleManager().getModule(Blink.class).isEnabled())
            return;
    }

    @EventTarget(0)
    public void onRender(EventRender2D e) {
        if (this.blur.getCurrentValue() && !this.disableBlur) {
            GL11.glGetError();
            BlurUtils.onRenderAfterWorld(e, this.blurFPS.getCurrentValue(), (int)this.strength.getCurrentValue());
            if (GL11.glGetError() != 0) {
                ChatUtils.addChatMessage("Disabling blur due to error.");
                this.disableBlur = true;
            }
        }

        if (this.bloom.getCurrentValue() && !this.disableBloom) {
            GL11.glGetError();
            ShadowUtils.onRenderAfterWorld(e, this.bloomFPS.getCurrentValue());
            if (GL11.glGetError() != 0) {
                ChatUtils.addChatMessage("Disabling bloom due to error.");
                this.disableBloom = true;
            }
        }
    }

}
