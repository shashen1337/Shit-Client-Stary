package shopstray.wtf.ui.hud.impl;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.utils.ColorUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.values.ValueBuilder;
import shopstray.wtf.values.impl.FloatValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ModuleInfo(
        name = "Effects",
        CNname = "药水效果",
        description = "Displays potion effects on the HUD",
        category = Category.HUD
)
public class Effects extends Module {
    public FloatValue xPos = ValueBuilder.create(this, "X")
            .setDefaultFloatValue(100F)
            .setFloatStep(1F)
            .setMinFloatValue(0F)
            .setMaxFloatValue(2000F)
            .build()
            .getFloatValue();

    public FloatValue yPos = ValueBuilder.create(this, "Y")
            .setDefaultFloatValue(80F)
            .setFloatStep(1F)
            .setMinFloatValue(0F)
            .setMaxFloatValue(2000F)
            .build()
            .getFloatValue();

    private final Map<MobEffect, Integer> potionMaxDurations = new HashMap<>();
    List<MobEffectInstance> effects = new ArrayList<>();
    private int maxString = 0;

    // 为EditHUD添加的方法 - 获取X坐标
    public float getX() {
        return xPos.getCurrentValue();
    }

    // 为EditHUD添加的方法 - 获取Y坐标
    public float getY() {
        return yPos.getCurrentValue();
    }

    public void setPosition(float x, float y) {
        xPos.setCurrentValue(x);
        yPos.setCurrentValue(y);
    }

    @EventTarget
    public void onShader(EventShader event) {
        PoseStack stack = event.getStack();
        double x = 1 * getX();
        double y = 1 * getY();
//        EditColor editColor = (EditColor) Client.getInstance().getModuleManager().getModule(EditColor.class);
//        Color fcolor = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);
        float width = !this.effects.isEmpty() ?
                (float) Math.max(50 + Fonts.opensans.getWidth(this.get(this.effects.get(this.effects.size() - 1)), 0.35),
                        60 + Fonts.opensans.getWidth(this.get(this.effects.get(this.effects.size() - 1)), 0.35)) : 0.0f;
        float height = this.effects.size() * 25;

        RoundedUtils.drawRoundedRect(event.getStack(), x, y - 17, (int) width, 17 + height, 3, new Color(0, 0, 0, 100));
    }

    @EventTarget
    public void drawHUD(EventRender2D event) {
        // 获取玩家药水效果 - 1.20.1方式
        double x = 1 * getX();
        double y = 1 * getY();

        //获取主题颜色
        EditColor editColor = (EditColor) Naven.getInstance().getModuleManager().getModule(EditColor.class);
        Color fcolor = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1, 75, 2);
        Color scolor = ColorUtils.colorSwitch(editColor.getFirstColor(), editColor.getSecondColor(), 2000.0F, 1000, 75, 2);

        this.effects = mc.player.getActiveEffects().stream()
                .sorted(Comparator.comparingInt(it -> (int) Fonts.opensans.getWidth(this.get(it), 0.35)))
                .collect(Collectors.toList());

        int offsetX = 21;
        int offsetY = 14;
        int i2 = 16;

        // 清理过期的药水效果
        ArrayList<MobEffect> needRemove = new ArrayList<>();
        for (Map.Entry<MobEffect, Integer> entry : this.potionMaxDurations.entrySet()) {
            if (mc.player.getEffect(entry.getKey()) != null) continue;
            needRemove.add(entry.getKey());
        }
        for (MobEffect effect : needRemove) {
            this.potionMaxDurations.remove(effect);
        }

        // 更新药水最大持续时间
        for (MobEffectInstance effect : this.effects) {
            MobEffect potion = effect.getEffect();
            if (this.potionMaxDurations.containsKey(potion) &&
                    this.potionMaxDurations.get(potion) >= effect.getDuration()) continue;
            this.potionMaxDurations.put(potion, effect.getDuration());
        }

        // 直接计算宽度和高度，不使用动画
        float width = !this.effects.isEmpty() ?
                (float) Math.max(50 + Fonts.opensans.getWidth(this.get(this.effects.get(this.effects.size() - 1)), 0.35),
                        60 + Fonts.opensans.getWidth(this.get(this.effects.get(this.effects.size() - 1)), 0.35)) : 0.0f;
        float height = this.effects.size() * 25;

        // 直接绘制标题，不使用缩放动画
        if (this.effects.isEmpty()) {
            Fonts.opensans.render(event.getStack(), "Potion Example",
                    (float) x + 50.0f - (float) (Fonts.opensans.getWidth("Potion Example", 0.35f) / 2),
                    y + 15 - Fonts.opensans.getHeight(true, 0.35) / 2,
                    new Color(255, 255, 255, 60), true, 0.35f);
        }

        if (this.effects.isEmpty()) {
            this.maxString = 0;
        }

        if (!this.effects.isEmpty()) {
            int l = 24;

            // 绘制边框和背景
            RoundedUtils.drawRoundedRect(event.getStack(), x, y - 17, (int) width, 17 + height, 4, new Color(0, 0, 0, 90));
            RoundedUtils.drawRoundedRect(event.getStack(), x + 3, y - 17 + 3, (int) width - 6, 17 + height - 6, 4, new Color(0, 0, 0, 50));

            // 绘制"Potion"标题
            Fonts.harmony.render(event.getStack(), "Potion", (float)x + 6.0f, y - 15 + 4, Color.WHITE, true, 0.4f);

            // 绘制每个药水效果
            for (MobEffectInstance potioneffect : this.effects) {
                MobEffect potion = potioneffect.getEffect();

                // 绘制药水名称
                String s1 = this.get(potioneffect);
                Fonts.harmony.render(event.getStack(), s1, (float)(x + offsetX) - 2.0f, y + i2 - offsetY + 4, Color.white, true, 0.35f);

                // 绘制持续时间进度条
                float progress = (float)potioneffect.getDuration() / this.potionMaxDurations.get(potion).floatValue();
                RoundedUtils.drawGradientRectL2R(event.getStack(), (float) (x + 6), (float) (y + i2 - offsetY + 16),
                        progress * (float)(width - 12.0f), 2.0f, fcolor.getRGB(), scolor.getRGB());

                i2 += l;

                if (this.maxString >= mc.font.width(s1)) continue;
                this.maxString = mc.font.width(s1);
            }
        }

    }

    private String get(MobEffectInstance potioneffect) {
        MobEffect potion = potioneffect.getEffect();
        String s1 = I18n.get(potion.getDescriptionId());
        s1 = s1 + " " + this.intToRomanByGreedy(potioneffect.getAmplifier() + 1);
        return s1;
    }

    // 保留罗马数字转换方法
    private String intToRomanByGreedy(int num) {
        int[] values = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] symbols = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < values.length && num >= 0; ++i) {
            while (values[i] <= num) {
                num -= values[i];
                stringBuilder.append(symbols[i]);
            }
        }
        return stringBuilder.toString();
    }
}