package shopstray.wtf.ui.clickgui.compact;

import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.events.impl.EventShader;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleManager;
import shopstray.wtf.modules.impl.render.ClickGUIModule;
import shopstray.wtf.modules.impl.render.HUD;
import shopstray.wtf.ui.hud.impl.*;
import shopstray.wtf.utils.*;
import shopstray.wtf.utils.renderer.Fonts;
import shopstray.wtf.values.Value;
import shopstray.wtf.values.impl.BooleanValue;
import shopstray.wtf.values.impl.FloatValue;
import shopstray.wtf.values.impl.ModeValue;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import java.awt.Color;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;

public class CompactClickGUI extends Screen {
    private static final Minecraft mc = Minecraft.getInstance();

    // 窗口设置
    public static float windowX = 100.0F;
    public static float windowY = 100.0F;
    public static float windowWidth = 800.0F;
    public static float windowHeight = 450.0F;

    // 颜色配置
    private static final Color BACKGROUND_COLOR = new Color(15, 15, 25, 220);
    private static final Color SIDEBAR_COLOR = new Color(25, 25, 35, 240);
    private static final Color ACCENT_COLOR = new Color(64, 128, 255);
    private static final Color ENABLED_COLOR = new Color(76, 175, 80);
    private static final Color DISABLED_COLOR = new Color(120, 120, 120);
    private static final Color HOVER_COLOR = new Color(255, 255, 255, 30);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color SECONDARY_TEXT_COLOR = new Color(180, 180, 180);
    private static final Color SETTINGS_BG_COLOR = new Color(30, 30, 40, 200);
    private static final Color SETTINGS_ITEM_BG = new Color(40, 40, 50, 180);
    private static final Color SETTINGS_ITEM_HOVER = new Color(50, 50, 60, 200);
    private static final Color CLOSE_BUTTON_COLOR = new Color(220, 80, 80);
    private static final Color CLOSE_BUTTON_HOVER = new Color(255, 100, 100);

    // HUD模块列表
    private List<Module> hudModules = new ArrayList<>();

    // UI状态
    private Category selectedCategory = Category.COMBAT;
    private Module selectedModule = null;
    private Module bindingModule = null;

    // 动画系统
    private SmoothAnimationTimer windowAnimation = new SmoothAnimationTimer(200.0F);
    private SmoothAnimationTimer sidebarAnimation = new SmoothAnimationTimer(150.0F);
    private SmoothAnimationTimer contentAnimation = new SmoothAnimationTimer(180.0F);
    private SmoothAnimationTimer bindingAnimation = new SmoothAnimationTimer(120.0F);

    // 平滑滚动动画系统
    private SmoothScrollAnimation moduleScrollAnim = new SmoothScrollAnimation(0.15f);
    private SmoothScrollAnimation settingsScrollAnim = new SmoothScrollAnimation(0.15f);
    private SmoothScrollAnimation categoryScrollAnim = new SmoothScrollAnimation(0.15f);

    // 交互状态
    private int[] dragMousePosition = new int[]{-1, -1};
    private boolean isDraggingWindow = false;
    private boolean isResizingWindow = false;
    private boolean mouseDown = false;

    // 可见区域管理
    private float moduleListVisibleHeight = 0.0F;
    private float settingsVisibleHeight = 0.0F;
    private float totalModuleHeight = 0.0F;
    private float totalSettingsHeight = 0.0F;
    private boolean isScrollingSettings = false;

    // 悬停状态
    private Category hoveringCategory = null;
    private Module hoveringModule = null;
    private Value hoveringValue = null;
    private FloatValue draggingFloatValue = null;

    // 数据缓存
    private HashMap<Category, List<Module>> modulesByCategory;
    private HashMap<Module, SmoothAnimationTimer> moduleToggleAnimations = new HashMap<>();
    private HashMap<Value, SmoothAnimationTimer> valueAnimations = new HashMap<>();

    // 模块设置窗口状态
    private HashMap<Module, SettingsWindowState> moduleSettingsWindows = new HashMap<>();
    private boolean isDraggingSettingsWindow = false;
    private Module draggedSettingsWindow = null;
    private int[] settingsWindowDragStart = new int[]{-1, -1};

    // 惯性滚动系统
    private float moduleScrollVelocity = 0.0f;
    private float settingsScrollVelocity = 0.0f;
    private float categoryScrollVelocity = 0.0f;
    private long lastScrollTime = System.currentTimeMillis();

    // 模块设置窗口状态类
    private static class SettingsWindowState {
        public float x = 300.0F;
        public float y = 150.0F;
        public float width = 400.0F;
        public float height = 300.0F;
        public boolean isOpen = false;
        public float totalSettingsHeight = 0.0F;
        public boolean isScrolling = false;
        public int scrollDragStartY = -1;
        public SmoothScrollAnimation scrollAnim = new SmoothScrollAnimation(0.2f);
    }

    // 平滑滚动动画类
    public static class SmoothScrollAnimation {
        private float current;
        private float target;
        private final float smoothness;
        private long lastUpdateTime;

        public SmoothScrollAnimation(float smoothness) {
            this.smoothness = Math.max(0.01f, Math.min(1.0f, smoothness));
            this.lastUpdateTime = System.currentTimeMillis();
            this.current = 0.0f;
            this.target = 0.0f;
        }

        public void update(boolean enabled) {
            if (!enabled) {
                current = target;
                return;
            }

            long currentTime = System.currentTimeMillis();
            float deltaTime = (currentTime - lastUpdateTime) / 16.0f;
            deltaTime = Math.min(deltaTime, 2.0f);

            float difference = target - current;
            float movement = difference * smoothness * deltaTime;

            if (Math.abs(difference) < 0.5f) {
                current = target;
            } else {
                current += movement;
            }

            lastUpdateTime = currentTime;
        }

        public void setTarget(float target) {
            this.target = target;
        }

        public float getCurrent() {
            return current;
        }

        public float getTarget() {
            return target;
        }

        public void setCurrent(float current) {
            this.current = current;
        }
    }

    private Rect2i currentSettingItemRect = null;

    public CompactClickGUI() {
        super(Component.nullToEmpty("Stray Client"));
        initializeAnimations();
        initializeHudModules();
    }

    private void initializeHudModules() {
        if (Naven.getInstance() == null || Naven.getInstance().getModuleManager() == null) {
            return;
        }

        List<Module> allModules = Naven.getInstance().getModuleManager().getModules();
        if (allModules != null) {
            for (Module module : allModules) {
                if (module != null && isHudModule(module)) {
                    hudModules.add(module);
                }
            }
        }
    }

    private boolean isHudModule(Module module) {
        String moduleName = module.getName().toLowerCase();
        return moduleName.contains("hud") ||
                moduleName.contains("watermark") ||
                moduleName.contains("inventory") ||
                moduleName.contains("session") ||
                moduleName.contains("spectrum") ||
                moduleName.contains("target") ||
                moduleName.contains("effects") ||
                moduleName.contains("modulelist") ||
                module.getCategory() == Category.HUD;
    }

    private void initializeAnimations() {
        if (Naven.getInstance() == null ||
                Naven.getInstance().getModuleManager() == null ||
                Naven.getInstance().getValueManager() == null) {
            return;
        }

        List<Module> modules = Naven.getInstance().getModuleManager().getModules();
        if (modules != null) {
            for (Module module : modules) {
                if (module != null) {
                    moduleToggleAnimations.put(module, new SmoothAnimationTimer(0.0F, 255.0F));
                    moduleSettingsWindows.put(module, new SettingsWindowState());
                }
            }
        }

        List<Value> values = Naven.getInstance().getValueManager().getValues();
        if (values != null) {
            for (Value value : values) {
                if (value != null) {
                    valueAnimations.put(value, new SmoothAnimationTimer(0.0F));
                }
            }
        }

        modulesByCategory = new HashMap<>();
        for (Category category : Category.values()) {
            List<Module> categoryModules = Naven.getInstance().getModuleManager().getModulesByCategory(category);
            modulesByCategory.put(category, categoryModules != null ? categoryModules : new ArrayList<>());
        }
    }

    @Override
    public void onClose() {
        if (Naven.getInstance() != null && Naven.getInstance().getFileManager() != null) {
            Naven.getInstance().getFileManager().save();
        }
        if (Naven.getInstance() != null && Naven.getInstance().getEventManager() != null) {
            Naven.getInstance().getEventManager().unregister(this);
        }
        ModuleManager.getModule(ClickGUIModule.class).setEnabled(false);
        super.onClose();
    }

    @Override
    protected void init() {
        if (Naven.getInstance() != null && Naven.getInstance().getEventManager() != null) {
            Naven.getInstance().getEventManager().register(this);
        }
        windowAnimation.value = 0.0F;
        windowAnimation.target = 255.0F;
    }

    @EventTarget
    public void onShader(EventShader event) {
        if (mc.screen == this) {
            RoundedUtils.drawRoundedRect(event.getStack(), windowX - 10, windowY - 10,
                    windowWidth + 20, windowHeight + 20, 10, new Color(0, 0, 0, 80));
        }
    }

    @EventTarget
    public void onRender(EventRender2D e) {
        if (mc.screen == this) {
            RoundedUtils.drawRoundedRect(e.getStack(), windowX - 10, windowY - 10,
                    windowWidth + 20, windowHeight + 20, 10, new Color(0, 0, 0, 80));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        PoseStack stack = g.pose();

        updateAnimations();

        drawMainWindow(stack, mouseX, mouseY);
        drawSidebar(stack, mouseX, mouseY);
        drawContentArea(stack, mouseX, mouseY);
        drawAllSettingsWindows(stack, mouseX, mouseY);


        if (bindingModule != null) {
            drawBindingOverlay(stack);
        }

        handleInteractions(mouseX, mouseY);
    }

    // 原有的核心方法
    private void updateAnimations() {
        windowAnimation.update(true);
        sidebarAnimation.update(true);
        contentAnimation.update(true);
        bindingAnimation.update(true);

        moduleScrollAnim.update(true);
        settingsScrollAnim.update(true);
        categoryScrollAnim.update(true);

        for (SettingsWindowState windowState : moduleSettingsWindows.values()) {
            if (windowState != null) {
                windowState.scrollAnim.update(true);
            }
        }

        updateInertialScroll();

        for (Module module : new ArrayList<>(moduleToggleAnimations.keySet())) {
            SmoothAnimationTimer anim = moduleToggleAnimations.get(module);
            if (anim != null && module != null) {
                anim.target = module.isEnabled() ? 255.0F : 0.0F;
                anim.update(true);
            }
        }
    }

    private void updateInertialScroll() {
        long currentTime = System.currentTimeMillis();
        float deltaTime = (currentTime - lastScrollTime) / 1000.0f;
        lastScrollTime = currentTime;

        if (deltaTime > 0.1f) deltaTime = 0.1f;

        if (Math.abs(moduleScrollVelocity) > 0.1f) {
            float newScroll = moduleScrollAnim.getTarget() + moduleScrollVelocity * deltaTime;
            float contentHeight = windowHeight - 90;
            float maxScroll = Math.max(0, totalModuleHeight - contentHeight);
            newScroll = MathHelper.clamp(newScroll, 0, maxScroll);
            moduleScrollAnim.setTarget(newScroll);

            moduleScrollVelocity *= Math.pow(0.1f, deltaTime);
            if (Math.abs(moduleScrollVelocity) < 0.1f) moduleScrollVelocity = 0;
        }

        if (Math.abs(settingsScrollVelocity) > 0.1f) {
            float newScroll = settingsScrollAnim.getTarget() + settingsScrollVelocity * deltaTime;
            float contentHeight = windowHeight - 105;
            float maxScroll = Math.max(0, totalSettingsHeight - contentHeight);
            newScroll = MathHelper.clamp(newScroll, 0, maxScroll);
            settingsScrollAnim.setTarget(newScroll);

            settingsScrollVelocity *= Math.pow(0.1f, deltaTime);
            if (Math.abs(settingsScrollVelocity) < 0.1f) settingsScrollVelocity = 0;
        }

        if (Math.abs(categoryScrollVelocity) > 0.1f) {
            float newScroll = categoryScrollAnim.getTarget() + categoryScrollVelocity * deltaTime;
            categoryScrollAnim.setTarget(Math.max(0, newScroll));

            categoryScrollVelocity *= Math.pow(0.1f, deltaTime);
            if (Math.abs(categoryScrollVelocity) < 0.1f) categoryScrollVelocity = 0;
        }
    }

    private void drawMainWindow(PoseStack stack, int mouseX, int mouseY) {
        float alpha = windowAnimation.value / 255.0F;

        RoundedUtils.drawRoundedRect(stack, windowX, windowY, windowWidth, windowHeight, 8.0F,
                new Color(BACKGROUND_COLOR.getRed(), BACKGROUND_COLOR.getGreen(),
                        BACKGROUND_COLOR.getBlue(), (int)(BACKGROUND_COLOR.getAlpha() * alpha)));

        RoundedUtils.drawRoundedRect(stack, windowX, windowY, windowWidth, 35, 8.0F,
                new Color(SIDEBAR_COLOR.getRed(), SIDEBAR_COLOR.getGreen(),
                        SIDEBAR_COLOR.getBlue(), (int)(SIDEBAR_COLOR.getAlpha() * alpha)));

        Fonts.bold.render(stack, "Stray Client", windowX + 20, windowY + 10,
                new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.4);

        Fonts.opensans.render(stack, Naven.CLIENT_VERSION, windowX + windowWidth - 50, windowY + 12,
                new Color(SECONDARY_TEXT_COLOR.getRed(), SECONDARY_TEXT_COLOR.getGreen(),
                        SECONDARY_TEXT_COLOR.getBlue(), (int)(180 * alpha)), false, 0.35);
    }

    private void drawSidebar(PoseStack stack, int mouseX, int mouseY) {
        float sidebarWidth = 200.0F;
        float alpha = sidebarAnimation.value / 255.0F;

        RoundedUtils.drawRoundedRect(stack, windowX, windowY + 35, sidebarWidth, windowHeight - 35, 0.0F,
                new Color(SIDEBAR_COLOR.getRed(), SIDEBAR_COLOR.getGreen(),
                        SIDEBAR_COLOR.getBlue(), (int)(SIDEBAR_COLOR.getAlpha() * alpha)));

        float categoryAreaY = windowY + 50;
        float categoryAreaHeight = windowHeight - 85;

        enableScissor(windowX, categoryAreaY, sidebarWidth, categoryAreaHeight);

        float currentCategoryScroll = categoryScrollAnim.getCurrent();
        float categoryY = categoryAreaY - currentCategoryScroll;
        hoveringCategory = null;

        for (Category category : Category.values()) {
            boolean isSelected = category == selectedCategory;
            boolean isHovering = isMouseOver(mouseX, mouseY, windowX + 10, categoryY, sidebarWidth - 20, 30);

            if (isHovering && categoryY >= categoryAreaY && categoryY <= categoryAreaY + categoryAreaHeight) {
                hoveringCategory = category;
            }

            boolean isVisible = categoryY + 30 >= categoryAreaY && categoryY <= categoryAreaY + categoryAreaHeight;
            if (isVisible) {
                Color bgColor = isSelected ? ACCENT_COLOR :
                        isHovering ? HOVER_COLOR : new Color(0, 0, 0, 0);
                RoundedUtils.drawRoundedRect(stack, windowX + 10, categoryY, sidebarWidth - 20, 30, 6.0F,
                        new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), (int)(bgColor.getAlpha() * alpha)));

//                Fonts.icons.render(stack, category.getIcon(), windowX + 20, categoryY + 7,
//                        new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.35);

                Fonts.opensans.render(stack, category.getDisplayName(), windowX + 45, categoryY + 9,
                        new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.4);
            }

            categoryY += 35;
        }

        disableScissor();

        float totalCategoryHeight = Category.values().length * 35;
        if (totalCategoryHeight > categoryAreaHeight) {
            float scrollBarHeight = categoryAreaHeight * (categoryAreaHeight / totalCategoryHeight);
            float scrollBarY = categoryAreaY + (currentCategoryScroll / totalCategoryHeight) * categoryAreaHeight;

            boolean isScrolling = Math.abs(categoryScrollAnim.getTarget() - currentCategoryScroll) > 0.1f;
            Color scrollBarColor = isScrolling ? ACCENT_COLOR : new Color(200, 200, 200, 180);

            RoundedUtils.drawRoundedRect(stack, windowX + sidebarWidth - 6, scrollBarY, 4, scrollBarHeight, 2.0F,
                    new Color(scrollBarColor.getRed(), scrollBarColor.getGreen(),
                            scrollBarColor.getBlue(), (int)(scrollBarColor.getAlpha() * alpha)));
        }
    }

    private void drawContentArea(PoseStack stack, int mouseX, int mouseY) {
        float contentX = windowX + 210;
        float contentY = windowY + 50;
        float contentWidth = windowWidth - 220;
        float contentHeight = windowHeight - 60;
        float alpha = contentAnimation.value / 255.0F;

        moduleListVisibleHeight = contentHeight;
        settingsVisibleHeight = contentHeight;

        if (selectedCategory != null) {
            drawModuleList(stack, contentX, contentY, contentWidth, contentHeight, mouseX, mouseY, alpha);
        }
    }

    private void drawModuleList(PoseStack stack, float x, float y, float width, float height, int mouseX, int mouseY, float alpha) {
        Fonts.bold.render(stack, selectedCategory.getDisplayName() + " Modules", x, y,
                new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.4);

        float listStartY = y + 30;
        float listHeight = height - 30;

        List<Module> modules = modulesByCategory.get(selectedCategory);
        if (modules == null) {
            modules = new ArrayList<>();
        }

        hoveringModule = null;

        totalModuleHeight = modules.size() * 45;
        float maxScroll = Math.max(0, totalModuleHeight - listHeight);
        float currentModuleScroll = moduleScrollAnim.getCurrent();

        float moduleY = listStartY - currentModuleScroll;

        enableScissor(x, listStartY, width, listHeight);

        for (Module module : modules) {
            if (module == null) continue;

            boolean isVisible = moduleY + 40 >= listStartY && moduleY <= listStartY + listHeight;
            if (isVisible) {
                boolean isSelected = module == selectedModule;
                boolean isHovering = isMouseOver(mouseX, mouseY, x, moduleY, width, 40);

                if (isHovering) {
                    hoveringModule = module;
                }

                drawModuleCard(stack, module, x, moduleY, width, 40, isSelected, isHovering, alpha);
            }
            moduleY += 45;
        }

        disableScissor();

        if (totalModuleHeight > listHeight) {
            float scrollBarHeight = listHeight * (listHeight / totalModuleHeight);
            float scrollBarY = listStartY + (currentModuleScroll / totalModuleHeight) * listHeight;

            boolean isScrolling = Math.abs(moduleScrollAnim.getTarget() - currentModuleScroll) > 0.1f || Math.abs(moduleScrollVelocity) > 0.1f;
            Color scrollBarColor = isScrolling ? ACCENT_COLOR : new Color(200, 200, 200, 180);

            RoundedUtils.drawRoundedRect(stack, x + width + 3, scrollBarY, 4, scrollBarHeight, 2.0F,
                    new Color(scrollBarColor.getRed(), scrollBarColor.getGreen(),
                            scrollBarColor.getBlue(), (int)(scrollBarColor.getAlpha() * alpha)));
        }
    }

    private void drawModuleCard(PoseStack stack, Module module, float x, float y, float width, float height,
                                boolean isSelected, boolean isHovering, float alpha) {
        if (module == null) return;

        Color bgColor = isSelected ? new Color(ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(), ACCENT_COLOR.getBlue(), 60) :
                isHovering ? HOVER_COLOR : new Color(40, 40, 50, 150);
        RoundedUtils.drawRoundedRect(stack, x, y, width, height, 6.0F,
                new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), (int)(bgColor.getAlpha() * alpha)));

        String name;
        HUD hud = (HUD) Naven.getInstance().getModuleManager().getModule(HUD.class);
        if (hud.lang.isCurrentMode("English")) name = module.getName();
        else name = module.getCNname();

        Fonts.harmony.render(stack, name, x + 15, y + 12,
                new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.4);

        Fonts.opensans.render(stack, module.getDescription(), x + 15, y + 25,
                new Color(SECONDARY_TEXT_COLOR.getRed(), SECONDARY_TEXT_COLOR.getGreen(),
                        SECONDARY_TEXT_COLOR.getBlue(), (int)(180 * alpha)), false, 0.3);

        SmoothAnimationTimer toggleAnim = moduleToggleAnimations.get(module);
        if (toggleAnim == null) {
            toggleAnim = new SmoothAnimationTimer(module.isEnabled() ? 255.0F : 0.0F, 255.0F);
            moduleToggleAnimations.put(module, toggleAnim);
        }

        Color toggleColor = module.isEnabled() ? ENABLED_COLOR : DISABLED_COLOR;
        RoundedUtils.drawRoundedRect(stack, x + width - 50, y + 10, 35, 20, 10.0F,
                new Color(toggleColor.getRed(), toggleColor.getGreen(), toggleColor.getBlue(), (int)(toggleAnim.value * alpha / 255.0F)));

        float sliderX = module.isEnabled() ? x + width - 25 : x + width - 45;
        RoundedUtils.drawRoundedRect(stack, sliderX, y + 12, 16, 16, 8.0F,
                new Color(255, 255, 255, (int)(255 * alpha)));

        float switchWidth = 45;
        float switchHeight = 25;
        float switchX = x + width - switchWidth;
        float switchY = y + (height - switchHeight) / 2;

        Color trackColor = module.isEnabled() ? ACCENT_COLOR : new Color(80, 80, 90);
        RoundedUtils.drawRoundedRect(stack, switchX - 5, switchY, switchWidth, switchHeight, 12.0F,
                withAlpha(trackColor, (int)(255 * alpha)));

        SettingsWindowState windowState = moduleSettingsWindows.get(module);
        if (windowState != null && windowState.isOpen) {
            RoundedUtils.drawRoundedRect(stack, x + width - 70, y + 8, 6, 6, 3.0F,
                    new Color(64, 128, 255, (int)(255 * alpha)));
        }
    }

    private void drawAllSettingsWindows(PoseStack stack, int mouseX, int mouseY) {
        for (Module module : moduleSettingsWindows.keySet()) {
            SettingsWindowState windowState = moduleSettingsWindows.get(module);
            if (windowState != null && windowState.isOpen) {
                drawModuleSettingsWindow(stack, module, windowState, mouseX, mouseY);
            }
        }
    }

    private void drawModuleSettingsWindow(PoseStack stack, Module module, SettingsWindowState windowState,
                                          int mouseX, int mouseY) {
        if (module == null || windowState == null) return;

        float alpha = contentAnimation.value / 255.0F;
        float x = windowState.x;
        float y = windowState.y;
        float width = windowState.width;
        float height = windowState.height;

        boolean isTitleBarHovered = isMouseOver(mouseX, mouseY, x, y, width, 35);
        boolean isCloseButtonHovered = isMouseOver(mouseX, mouseY, x + width - 30, y + 10, 15, 15);

        RoundedUtils.drawRoundedRect(stack, x - 2, y - 2, width + 4, height + 4, 8.0F,
                new Color(0, 0, 0, (int)(80 * alpha)));

        RoundedUtils.drawRoundedRect(stack, x, y, width, height, 6.0F,
                withAlpha(SETTINGS_BG_COLOR, (int)(255 * alpha)));

        Color titleBarColor = isTitleBarHovered ? new Color(40, 40, 50) : new Color(35, 35, 45);
        RoundedUtils.drawRoundedRect(stack, x, y, width, 35, 6.0F,
                withAlpha(titleBarColor, (int)(255 * alpha)));

        Fonts.bold.render(stack, module.getName() + " Settings",
                x + 15, y + 12, withAlpha(TEXT_COLOR, (int)(255 * alpha)), false, 0.35f);

        Color closeButtonColor = isCloseButtonHovered ? CLOSE_BUTTON_HOVER : CLOSE_BUTTON_COLOR;
        RoundedUtils.drawRoundedRect(stack, x + width - 30, y + 10, 15, 15, 3.0F,
                withAlpha(closeButtonColor, (int)(255 * alpha)));

        Fonts.bold.render(stack, "x", x + width - 25, y + 10,
                withAlpha(Color.WHITE, (int)(255 * alpha)), false, 0.4f);

        String statusText = module.isEnabled() ? "Enabled" : "Disabled";
        Color statusColor = module.isEnabled() ? ENABLED_COLOR : DISABLED_COLOR;
        Fonts.opensans.render(stack, statusText, x + width - 100, y + 14,
                withAlpha(statusColor, (int)(255 * alpha)), false, 0.3f);

        drawSettingsListInWindow(stack, module, x, y + 40, width, height - 45, mouseX, mouseY, alpha);
    }

    private void drawSettingsListInWindow(PoseStack stack, Module module, float x, float y, float width, float height,
                                          int mouseX, int mouseY, float alpha) {
        List<Value> values = getVisibleValuesForModule(module);
        if (values.isEmpty()) {
            String emptyText = "No settings available";
            Fonts.opensans.render(stack, emptyText, x + width / 2 - Fonts.opensans.getWidth(emptyText, 0.35f) / 2,
                    y + height / 2 - 8, withAlpha(SECONDARY_TEXT_COLOR, (int)(180 * alpha)), false, 0.35f);
            return;
        }

        SettingsWindowState windowState = moduleSettingsWindows.get(module);
        if (windowState == null) return;

        float settingsStartY = y;
        float settingsHeight = height;
        float itemHeight = 45f;
        float spacing = 5f;

        windowState.totalSettingsHeight = values.size() * (itemHeight + spacing) - spacing;
        float maxScroll = Math.max(0, windowState.totalSettingsHeight - settingsHeight);

        float currentScroll = windowState.scrollAnim.getCurrent();
        windowState.scrollAnim.setTarget(MathHelper.clamp(windowState.scrollAnim.getTarget(), 0, maxScroll));

        float currentY = settingsStartY - currentScroll;
        hoveringValue = null;

        enableScissor(x, settingsStartY, width, settingsHeight);

        for (Value value : values) {
            if (value == null) continue;

            boolean isVisible = currentY + itemHeight >= settingsStartY && currentY <= settingsStartY + settingsHeight;
            if (isVisible) {
                boolean isHovering = isMouseOver(mouseX, mouseY, x + 10, currentY, width - 20, itemHeight);

                if (isHovering) {
                    hoveringValue = value;
                    currentSettingItemRect = new Rect2i((int)(x + 10), (int)currentY, (int)(width - 20), (int)itemHeight);
                }

                drawModernSettingItem(stack, value, x + 10, currentY, width - 20, itemHeight,
                        isHovering, mouseX, mouseY, alpha);
            }

            currentY += itemHeight + spacing;
        }

        disableScissor();

        if (windowState.totalSettingsHeight > settingsHeight) {
            drawSettingsScrollBarInWindow(stack, module, x, settingsStartY, width, settingsHeight, mouseX, mouseY, alpha);
        }
    }

    private void drawSettingsScrollBarInWindow(PoseStack stack, Module module, float x, float y, float width, float height,
                                               int mouseX, int mouseY, float alpha) {
        SettingsWindowState windowState = moduleSettingsWindows.get(module);
        if (windowState == null) return;

        float scrollBarWidth = 6;
        float scrollBarX = x + width - scrollBarWidth - 2;

        float scrollBarHeight = height * (height / windowState.totalSettingsHeight);
        scrollBarHeight = Math.max(20, Math.min(scrollBarHeight, height - 10));

        float currentScroll = windowState.scrollAnim.getCurrent();
        float scrollProgress = currentScroll / (windowState.totalSettingsHeight - height);
        float scrollBarY = y + scrollProgress * (height - scrollBarHeight);

        boolean isScrollBarHovered = isMouseOver(mouseX, mouseY, scrollBarX, scrollBarY, scrollBarWidth, scrollBarHeight);

        RoundedUtils.drawRoundedRect(stack, scrollBarX, y, scrollBarWidth, height, 3.0F,
                withAlpha(new Color(50, 50, 60), (int)(100 * alpha)));

        boolean isScrolling = windowState.isScrolling || Math.abs(windowState.scrollAnim.getTarget() - currentScroll) > 0.1f;
        Color scrollColor = isScrolling || isScrollBarHovered ? ACCENT_COLOR : new Color(150, 150, 160);
        RoundedUtils.drawRoundedRect(stack, scrollBarX, scrollBarY, scrollBarWidth, scrollBarHeight, 3.0F,
                withAlpha(scrollColor, (int)(200 * alpha)));
    }

    private List<Value> getVisibleValuesForModule(Module module) {
        if (Naven.getInstance() == null || Naven.getInstance().getValueManager() == null) {
            return new ArrayList<>();
        }

        List<Value> values = Naven.getInstance().getValueManager().getValuesByHasValue(module);
        if (values == null) return new ArrayList<>();

        return values.stream()
                .filter(Value::isVisible)
                .collect(Collectors.toList());
    }

    private void drawModernSettingItem(PoseStack stack, Value value, float x, float y, float width, float height,
                                       boolean isHovering, int mouseX, int mouseY, float alpha) {
        if (isHovering) {
            currentSettingItemRect = new Rect2i((int)x, (int)y, (int)width, (int)height);
        }

        Color bgColor = isHovering ? SETTINGS_ITEM_HOVER : SETTINGS_ITEM_BG;
        RoundedUtils.drawRoundedRect(stack, x, y, width, height, 4.0F, withAlpha(bgColor, (int)(255 * alpha)));

        Fonts.opensans.render(stack, value.getName(), x + 15, y + 10,
                withAlpha(TEXT_COLOR, (int)(255 * alpha)), false, 0.35f);

        if (value.getVisibility() != null && !value.getVisibility().get()) {
            Fonts.opensans.render(stack, value.getVisibility().toString(), x + 15, y + 25,
                    withAlpha(SECONDARY_TEXT_COLOR, (int)(180 * alpha)), false, 0.3f);
        }

        drawModernValueControl(stack, value, x, y, width, height, isHovering, mouseX, mouseY, alpha);
    }

    private void drawModernValueControl(PoseStack stack, Value value, float x, float y, float width, float height,
                                        boolean isHovering, int mouseX, int mouseY, float alpha) {
        float controlX = x + width - 150;
        float controlY = y + 10;
        float controlWidth = 135;
        float controlHeight = height - 20;

        switch (value.getValueType()) {
            case BOOLEAN:
                drawModernBooleanControl(stack, (BooleanValue) value, controlX, controlY, controlWidth, controlHeight, isHovering, alpha);
                break;
            case FLOAT:
                drawModernFloatControl(stack, (FloatValue) value, controlX, controlY, controlWidth, controlHeight, isHovering, mouseX, mouseY, alpha);
                break;
            case MODE:
                drawModernModeControl(stack, (ModeValue) value, controlX, controlY, controlWidth, controlHeight, isHovering, alpha);
                break;
            default:
                drawModernUnsupportedControl(stack, controlX, controlY, controlWidth, controlHeight, alpha);
                break;
        }
    }

    private void drawModernBooleanControl(PoseStack stack, BooleanValue value, float x, float y, float width, float height,
                                          boolean isHovering, float alpha) {
        boolean currentValue = value.getCurrentValue();
        float animProgress = getBooleanAnimation(value, currentValue);

        float switchWidth = 50;
        float switchHeight = 25;
        float switchX = x + width - switchWidth;
        float switchY = y + (height - switchHeight) / 2;

        Color trackColor = currentValue ? ENABLED_COLOR : new Color(80, 80, 90);
        RoundedUtils.drawRoundedRect(stack, switchX, switchY, switchWidth, switchHeight, 12.0F,
                withAlpha(trackColor, (int)(animProgress * alpha)));

        float sliderSize = switchHeight - 6;
        float sliderY = switchY + 3;
        float sliderX = currentValue ? switchX + switchWidth - sliderSize - 3 : switchX + 3;

        RoundedUtils.drawRoundedRect(stack, sliderX, sliderY, sliderSize, sliderSize, 6.0F,
                withAlpha(Color.WHITE, (int)(255 * alpha)));

        String stateText = currentValue ? "ON" : "OFF";
        Color textColor = currentValue ? Color.WHITE : SECONDARY_TEXT_COLOR;
        Fonts.opensans.render(stack, stateText, switchX - 25, y + height / 2 - 4,
                withAlpha(textColor, (int)(255 * alpha)), false, 0.3f);
    }

    private void drawModernFloatControl(PoseStack stack, FloatValue value, float x, float y, float width, float height,
                                        boolean isHovering, int mouseX, int mouseY, float alpha) {
        float currentValue = value.getCurrentValue();
        float minValue = value.getMinValue();
        float maxValue = value.getMaxValue();
        float percentage = (currentValue - minValue) / (maxValue - minValue);

        float sliderWidth = width - 40;
        float sliderX = x;
        float sliderY = y + height / 2 - 2;
        float trackHeight = 4;

        RoundedUtils.drawRoundedRect(stack, sliderX, sliderY, sliderWidth, trackHeight, 2.0F,
                withAlpha(new Color(60, 60, 70), (int)(255 * alpha)));

        RoundedUtils.drawRoundedRect(stack, sliderX, sliderY, sliderWidth * percentage, trackHeight, 2.0F,
                withAlpha(ACCENT_COLOR, (int)(255 * alpha)));

        float handleSize = 12;
        float handleX = sliderX + sliderWidth * percentage - handleSize / 2;
        float handleY = sliderY - (handleSize - trackHeight) / 2;

        boolean isHandleHovered = isMouseOver(mouseX, mouseY, handleX, handleY, handleSize, handleSize);
        boolean isTrackHovered = isMouseOver(mouseX, mouseY, sliderX, sliderY - 5, sliderWidth, trackHeight + 10);

        Color handleColor = (isHandleHovered || isTrackHovered) ? Color.WHITE : new Color(220, 220, 220);
        RoundedUtils.drawRoundedRect(stack, handleX, handleY, handleSize, handleSize, 6.0F,
                withAlpha(handleColor, (int)(255 * alpha)));

        String valueText = String.format("%.2f", currentValue);
        Fonts.opensans.render(stack, valueText, x + sliderWidth + 5, y + height / 2 - 4,
                withAlpha(SECONDARY_TEXT_COLOR, (int)(255 * alpha)), false, 0.3f);

        String rangeText = String.format("[%.1f-%.1f]", minValue, maxValue);
        Fonts.opensans.render(stack, rangeText, x, y - 15,
                withAlpha(SECONDARY_TEXT_COLOR, (int)(150 * alpha)), false, 0.25f);
    }

    private void drawModernModeControl(PoseStack stack, ModeValue value, float x, float y, float width, float height,
                                       boolean isHovering, float alpha) {
        String[] modes = value.getValues();
        int currentIndex = value.getCurrentValue();
        String currentMode = currentIndex >= 0 && currentIndex < modes.length ? modes[currentIndex] : "Unknown";

        float boxWidth = width;
        float boxHeight = 30;
        float boxX = x;
        float boxY = y + (height - boxHeight) / 2;

        RoundedUtils.drawRoundedRect(stack, boxX, boxY, boxWidth, boxHeight, 4.0F,
                withAlpha(new Color(50, 50, 60), (int)(200 * alpha)));

        Fonts.opensans.render(stack, currentMode, boxX + 10, boxY + boxHeight / 2 - 4,
                withAlpha(TEXT_COLOR, (int)(255 * alpha)), false, 0.35f);

        float arrowSpacing = 5;
        float arrowY = boxY + boxHeight / 2 - 6;

        if (currentIndex > 0) {
            Fonts.opensans.render(stack, "<", boxX + boxWidth - 45, arrowY,
                    withAlpha(SECONDARY_TEXT_COLOR, (int)(255 * alpha)), false, 0.3f);
        }

        if (currentIndex < modes.length - 1) {
            Fonts.opensans.render(stack, ">", boxX + boxWidth - 20, arrowY,
                    withAlpha(SECONDARY_TEXT_COLOR, (int)(255 * alpha)), false, 0.3f);
        }

        String modeCount = (currentIndex + 1) + "/" + modes.length;
        Fonts.opensans.render(stack, modeCount, boxX + boxWidth - 70, boxY + boxHeight / 2 - 4,
                withAlpha(SECONDARY_TEXT_COLOR, (int)(180 * alpha)), false, 0.3f);
    }

    private void drawModernUnsupportedControl(PoseStack stack, float x, float y, float width, float height, float alpha) {
        RoundedUtils.drawRoundedRect(stack, x, y, width, height, 4.0F,
                withAlpha(new Color(80, 30, 30), (int)(150 * alpha)));

        Fonts.opensans.render(stack, "Unsupported", x + 10, y + height / 2 - 4,
                withAlpha(Color.RED, (int)(255 * alpha)), false, 0.3f);
    }

    private float getBooleanAnimation(BooleanValue value, boolean currentValue) {
        SmoothAnimationTimer anim = valueAnimations.computeIfAbsent(value,
                k -> new SmoothAnimationTimer(currentValue ? 255.0F : 0.0F));

        anim.target = currentValue ? 255.0F : 0.0F;
        anim.update(true);
        return anim.value;
    }

    private Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                MathHelper.clamp(alpha, 0, 255));
    }

    private void drawBindingOverlay(PoseStack stack) {
        float alpha = bindingAnimation.value / 255.0F;

        RenderUtils.fill(stack, windowX, windowY, windowX + windowWidth, windowY + windowHeight,
                new Color(0, 0, 0, (int)(200 * alpha)).getRGB());

        float overlayWidth = 400;
        float overlayHeight = 150;
        float overlayX = windowX + (windowWidth - overlayWidth) / 2;
        float overlayY = windowY + (windowHeight - overlayHeight) / 2;

        RoundedUtils.drawRoundedRect(stack, overlayX, overlayY, overlayWidth, overlayHeight, 8.0F,
                new Color(BACKGROUND_COLOR.getRed(), BACKGROUND_COLOR.getGreen(),
                        BACKGROUND_COLOR.getBlue(), (int)(BACKGROUND_COLOR.getAlpha() * alpha)));

        String title = "Key Binding";
        String message = "Press any key to bind " + (bindingModule != null ? bindingModule.getName() : "module");
        String cancel = "Press ESC to cancel";

        Fonts.bold.render(stack, title, overlayX + overlayWidth / 2 - Fonts.bold.getWidth(title, 0.35) / 2,
                overlayY + 30, new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.5);

        Fonts.opensans.render(stack, message, overlayX + overlayWidth / 2 - Fonts.opensans.getWidth(message, 1.0) / 2,
                overlayY + 70, new Color(TEXT_COLOR.getRed(), TEXT_COLOR.getGreen(), TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.5);

        Fonts.opensans.render(stack, cancel, overlayX + overlayWidth / 2 - Fonts.opensans.getWidth(cancel, 0.8) / 2,
                overlayY + 100, new Color(SECONDARY_TEXT_COLOR.getRed(), SECONDARY_TEXT_COLOR.getGreen(),
                        SECONDARY_TEXT_COLOR.getBlue(), (int)(255 * alpha)), false, 0.3);
    }

    private void handleModuleSettingsScrollDrag(int mouseX, int mouseY, Module module) {
        SettingsWindowState windowState = moduleSettingsWindows.get(module);
        if (windowState == null || !windowState.isScrolling) return;

        float settingsStartY = windowState.y + 40;
        float settingsHeight = windowState.height - 45;

        float relativeY = mouseY - settingsStartY;
        float scrollPercentage = MathHelper.clamp(relativeY / settingsHeight, 0.0F, 1.0F);

        float maxScroll = Math.max(0, windowState.totalSettingsHeight - settingsHeight);
        windowState.scrollAnim.setTarget(scrollPercentage * maxScroll);
    }

    private void handleInteractions(int mouseX, int mouseY) {
        if (isDraggingWindow && mouseDown) {
            windowX += mouseX - dragMousePosition[0];
            windowY += mouseY - dragMousePosition[1];
            dragMousePosition[0] = mouseX;
            dragMousePosition[1] = mouseY;
        }

        if (isResizingWindow && mouseDown) {
            windowWidth = Math.max(600, windowWidth + mouseX - dragMousePosition[0]);
            windowHeight = Math.max(400, windowHeight + mouseY - dragMousePosition[1]);
            dragMousePosition[0] = mouseX;
            dragMousePosition[1] = mouseY;
        }

        if (draggingFloatValue != null && mouseDown) {
            handleFloatValueDrag(mouseX, mouseY);
        }

        if (isScrollingSettings && mouseDown) {
            handleSettingsScrollDrag(mouseX, mouseY);
        }

        if (isDraggingSettingsWindow && mouseDown && draggedSettingsWindow != null) {
            SettingsWindowState windowState = moduleSettingsWindows.get(draggedSettingsWindow);
            if (windowState != null) {
                windowState.x += mouseX - settingsWindowDragStart[0];
                windowState.y += mouseY - settingsWindowDragStart[1];
                settingsWindowDragStart[0] = mouseX;
                settingsWindowDragStart[1] = mouseY;
            }
        }

        for (Module module : moduleSettingsWindows.keySet()) {
            SettingsWindowState windowState = moduleSettingsWindows.get(module);
            if (windowState != null && windowState.isOpen && windowState.isScrolling) {
                handleModuleSettingsScrollDrag(mouseX, mouseY, module);
                break;
            }
        }
    }

    private void handleFloatValueDrag(int mouseX, int mouseY) {
        if (draggingFloatValue == null) return;

        if (currentSettingItemRect == null) return;

        float sliderX = currentSettingItemRect.getX() + (currentSettingItemRect.getWidth() - 150);
        float sliderWidth = 135 -  40;

        float relativeX = mouseX - sliderX;
        float percentage = MathHelper.clamp(relativeX / sliderWidth, 0.0F, 1.0F);

        float minValue = draggingFloatValue.getMinValue();
        float maxValue = draggingFloatValue.getMaxValue();
        float newValue = minValue + percentage * (maxValue - minValue);

        draggingFloatValue.setCurrentValue(newValue);
    }

    private void handleSettingsScrollDrag(int mouseX, int mouseY) {
        float contentX = windowX + 210;
        float contentY = windowY + 50;
        float contentWidth = windowWidth - 220;
        float contentHeight = windowHeight - 60;

        float settingsStartY = contentY + 50;
        float settingsHeight = contentHeight - 55;

        float relativeY = mouseY - settingsStartY;
        float scrollPercentage = MathHelper.clamp(relativeY / settingsHeight, 0.0F, 1.0F);

        settingsScrollAnim.setTarget(scrollPercentage * (totalSettingsHeight - settingsHeight));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        mouseDown = true;

        if (bindingModule != null) {
            if (button == 0) {
                bindingModule = null;
            }
            return true;
        }

        int mouseXi = (int) mouseX;
        int mouseYi = (int) mouseY;

        for (Module module : moduleSettingsWindows.keySet()) {
            SettingsWindowState windowState = moduleSettingsWindows.get(module);
            if (windowState != null && windowState.isOpen) {
                if (isMouseOver(mouseXi, mouseYi, windowState.x, windowState.y, windowState.width, windowState.height)) {
                    float closeButtonX = windowState.x + windowState.width - 30;
                    float closeButtonY = windowState.y + 10;
                    if (isMouseOver(mouseXi, mouseYi, closeButtonX, closeButtonY, 15, 15)) {
                        windowState.isOpen = false;
                        return true;
                    }

                    if (isModuleSettingsScrollBarHovered(mouseXi, mouseYi, module)) {
                        windowState.isScrolling = true;
                        windowState.scrollDragStartY = mouseYi;
                        return true;
                    }

                    if (isMouseOver(mouseXi, mouseYi, windowState.x, windowState.y, windowState.width, 35)) {
                        isDraggingSettingsWindow = true;
                        draggedSettingsWindow = module;
                        settingsWindowDragStart[0] = mouseXi;
                        settingsWindowDragStart[1] = mouseYi;
                        return true;
                    }

                    if (handleSettingsWindowContentClick(mouseXi, mouseYi, button, module, windowState)) {
                        return true;
                    }

                    return true;
                }
            }
        }

        for (Module module : moduleSettingsWindows.keySet()) {
            SettingsWindowState windowState = moduleSettingsWindows.get(module);
            if (windowState != null && windowState.isOpen) {
                float closeButtonX = windowState.x + windowState.width - 30;
                float closeButtonY = windowState.y + 10;

                if (isMouseOver(mouseXi, mouseYi, closeButtonX, closeButtonY, 15, 15)) {
                    windowState.isOpen = false;
                    return true;
                }

                if (isMouseOver(mouseXi, mouseYi, windowState.x, windowState.y, windowState.width, 35)) {
                    isDraggingSettingsWindow = true;
                    draggedSettingsWindow = module;
                    settingsWindowDragStart[0] = mouseXi;
                    settingsWindowDragStart[1] = mouseYi;
                    return true;
                }
            }
        }

        if (selectedModule != null && isSettingsScrollBarHovered(mouseXi, mouseYi)) {
            isScrollingSettings = true;
            return true;
        }

        if (hoveringCategory != null && button == 0) {
            selectedCategory = hoveringCategory;
            selectedModule = null;
            moduleScrollAnim.setTarget(0.0f);
            return true;
        }

        if (hoveringModule != null) {
            if (button == 1) {
                SettingsWindowState windowState = moduleSettingsWindows.get(hoveringModule);
                if (windowState != null) {
                    windowState.isOpen = true;
                    windowState.x = windowX + 100 + (moduleSettingsWindows.size() % 3) * 50;
                    windowState.y = windowY + 50 + (moduleSettingsWindows.size() % 3) * 30;
                    windowState.scrollAnim.setTarget(0.0f);
                }
            } else if (button == 0) {
                hoveringModule.toggle();
            } else if (button == 2) {
                bindingModule = hoveringModule;
                bindingAnimation.value = 0.0F;
                bindingAnimation.target = 255.0F;
            }
            return true;
        }

        if (hoveringValue != null && button == 0) {
            handleValueClick(hoveringValue, mouseX, mouseY);
            return true;
        }

        if (isMouseOver(mouseXi, mouseYi, windowX, windowY, windowWidth, 35)) {
            dragMousePosition[0] = mouseXi;
            dragMousePosition[1] = mouseYi;
            isDraggingWindow = true;
            return true;
        }

        if (isMouseOver(mouseXi, mouseYi, windowX + windowWidth - 20, windowY + windowHeight - 20, 20, 20)) {
            dragMousePosition[0] = mouseXi;
            dragMousePosition[1] = mouseYi;
            isResizingWindow = true;
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleSettingsWindowContentClick(int mouseX, int mouseY, int button, Module module, SettingsWindowState windowState) {
        List<Value> values = getVisibleValuesForModule(module);
        if (values.isEmpty()) {
            return false;
        }

        float settingsStartY = windowState.y + 40;
        float settingsHeight = windowState.height - 45;
        float itemHeight = 45f;
        float spacing = 5f;

        float currentScroll = windowState.scrollAnim.getCurrent();
        float currentY = settingsStartY - currentScroll;

        for (Value value : values) {
            if (value == null) continue;

            boolean isVisible = currentY + itemHeight >= settingsStartY && currentY <= settingsStartY + settingsHeight;
            if (isVisible) {
                boolean isHovering = isMouseOver(mouseX, mouseY, windowState.x + 10, currentY, windowState.width - 20, itemHeight);

                if (isHovering) {
                    handleValueClick(value, mouseX, mouseY);
                    return true;
                }
            }

            currentY += itemHeight + spacing;
        }

        return false;
    }

    private boolean isSettingsScrollBarHovered(int mouseX, int mouseY) {
        if (selectedModule == null) return false;

        float contentX = windowX + 210;
        float contentY = windowY + 50;
        float contentWidth = windowWidth - 220;
        float contentHeight = windowHeight - 60;

        float settingsStartY = contentY + 50;
        float settingsHeight = contentHeight - 55;

        if (totalSettingsHeight <= settingsHeight) return false;

        float scrollBarWidth = 6;
        float scrollBarX = contentX + contentWidth - scrollBarWidth - 2;

        float scrollBarHeight = settingsHeight * (settingsHeight / totalSettingsHeight);
        scrollBarHeight = Math.max(20, Math.min(scrollBarHeight, settingsHeight - 10));

        float currentScroll = settingsScrollAnim.getCurrent();
        float scrollProgress = currentScroll / (totalSettingsHeight - settingsHeight);
        float scrollBarY = settingsStartY + scrollProgress * (settingsHeight - scrollBarHeight);

        return isMouseOver(mouseX, mouseY, scrollBarX, scrollBarY, scrollBarWidth, scrollBarHeight);
    }

    private boolean isModuleSettingsScrollBarHovered(int mouseX, int mouseY, Module module) {
        SettingsWindowState windowState = moduleSettingsWindows.get(module);
        if (windowState == null || !windowState.isOpen) return false;

        float settingsStartY = windowState.y + 40;
        float settingsHeight = windowState.height - 45;

        if (windowState.totalSettingsHeight <= settingsHeight) return false;

        float scrollBarWidth = 6;
        float scrollBarX = windowState.x + windowState.width - scrollBarWidth - 2;

        float currentScroll = windowState.scrollAnim.getCurrent();
        float scrollBarHeight = settingsHeight * (settingsHeight / windowState.totalSettingsHeight);
        scrollBarHeight = Math.max(20, Math.min(scrollBarHeight, settingsHeight - 10));

        float scrollProgress = currentScroll / (windowState.totalSettingsHeight - settingsHeight);
        float scrollBarY = settingsStartY + scrollProgress * (settingsHeight - scrollBarHeight);

        return isMouseOver(mouseX, mouseY, scrollBarX, scrollBarY, scrollBarWidth, scrollBarHeight);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        currentSettingItemRect = null;
        mouseDown = false;
        isDraggingWindow = false;
        isResizingWindow = false;
        draggingFloatValue = null;
        isScrollingSettings = false;
        isDraggingSettingsWindow = false;
        draggedSettingsWindow = null;

        for (SettingsWindowState windowState : moduleSettingsWindows.values()) {
            if (windowState != null) {
                windowState.isScrolling = false;
                windowState.scrollDragStartY = -1;
            }

        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        if (bindingModule != null) {
            if (keyCode == 256) {
                bindingModule.setKey(0);
            } else {
                bindingModule.setKey(keyCode);
            }
            bindingModule = null;
            return true;
        }

        if (keyCode == 256) {
            this.onClose();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        currentSettingItemRect = null;
        mouseDown = false;
        isDraggingWindow = false;
        isResizingWindow = false;
        draggingFloatValue = null;
        isScrollingSettings = false;

        isDraggingSettingsWindow = false;
        draggedSettingsWindow = null;

        for (SettingsWindowState windowState : moduleSettingsWindows.values()) {
            if (windowState != null) {
                windowState.isScrolling = false;
                windowState.scrollDragStartY = -1;
            }
        }

        for (Module module : moduleSettingsWindows.keySet()) {
            SettingsWindowState windowState = moduleSettingsWindows.get(module);
            if (windowState != null && windowState.isOpen) {
                if (isMouseOver((int)mouseX, (int)mouseY, windowState.x, windowState.y + 40,
                        windowState.width, windowState.height - 45)) {
                    float newScroll = windowState.scrollAnim.getTarget() - (float)(delta * 25);
                    float maxScroll = Math.max(0, windowState.totalSettingsHeight - (windowState.height - 45));
                    windowState.scrollAnim.setTarget(MathHelper.clamp(newScroll, 0, maxScroll));
                    return true;
                }
            }
        }

        float contentX = windowX + 210;
        float contentY = windowY + 50;
        float contentWidth = windowWidth - 220;
        float contentHeight = windowHeight - 60;

        if (isMouseOver((int)mouseX, (int)mouseY, (int)contentX, (int)contentY + 30,
                (int)contentWidth, (int)contentHeight - 30)) {
            float currentScroll = moduleScrollAnim.getTarget();
            float newScroll = currentScroll - (float)(delta * 25);
            float maxScroll = Math.max(0, totalModuleHeight - (contentHeight - 30));
            moduleScrollAnim.setTarget(MathHelper.clamp(newScroll, 0, maxScroll));

            moduleScrollVelocity = (float)(-delta * 2);
            return true;
        }

        if (selectedModule != null && isMouseOver((int)mouseX, (int)mouseY, (int)contentX, (int)contentY + 50,
                (int)contentWidth, (int)contentHeight - 55)) {
            float currentScroll = settingsScrollAnim.getTarget();
            float newScroll = currentScroll - (float)(delta * 25);
            float maxScroll = Math.max(0, totalSettingsHeight - (contentHeight - 55));
            settingsScrollAnim.setTarget(MathHelper.clamp(newScroll, 0, maxScroll));

            settingsScrollVelocity = (float)(-delta * 2);
            return true;
        }

        if (isMouseOver((int)mouseX, (int)mouseY, (int)windowX, (int)windowY + 50, 200, (int)windowHeight - 85)) {
            float currentScroll = categoryScrollAnim.getTarget();
            float newScroll = currentScroll - (float)(delta * 25);
            categoryScrollAnim.setTarget(Math.max(0, newScroll));

            categoryScrollVelocity = (float)(-delta * 2);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private void handleValueClick(Value value, double mouseX, double mouseY) {
        if (value == null) return;

        switch (value.getValueType()) {
            case BOOLEAN:
                BooleanValue boolValue = value.getBooleanValue();
                if (boolValue != null) {
                    boolValue.setCurrentValue(!boolValue.getCurrentValue());
                }
                break;

            case FLOAT:
                FloatValue floatValue = value.getFloatValue();
                if (floatValue != null) {
                    draggingFloatValue = floatValue;
                    if (currentSettingItemRect != null) {
                        handleFloatValueDrag((int)mouseX, (int)mouseY);
                    }
                }
                break;

            case MODE:
                ModeValue modeValue = value.getModeValue();
                if (modeValue != null) {
                    String[] modes = modeValue.getValues();
                    int currentIndex = modeValue.getCurrentValue();

                    float contentX = windowX + 210;
                    float contentWidth = windowWidth - 220;
                    float settingsX = contentX + contentWidth / 2;

                    float controlX = settingsX + 10 + (contentWidth / 2 - 20) - 150;
                    float controlWidth = 135;

                    float arrowAreaWidth = 25;
                    float leftArrowX = controlX + controlWidth - 45;
                    float rightArrowX = controlX + controlWidth - 20;

                    if (mouseX >= leftArrowX && mouseX < leftArrowX + arrowAreaWidth && currentIndex > 0) {
                        modeValue.setCurrentValue(currentIndex - 1);
                    } else if (mouseX >= rightArrowX && mouseX < rightArrowX + arrowAreaWidth && currentIndex < modes.length - 1) {
                        modeValue.setCurrentValue(currentIndex + 1);
                    } else {
                        modeValue.setCurrentValue((currentIndex + 1) % modes.length);
                    }
                }
                break;
        }
    }

    private boolean isMouseOver(int mouseX, int mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public void SetDragPosition(int x, int y) {
        this.dragMousePosition[0] = x;
        this.dragMousePosition[1] = y;
    }

    private void enableScissor(float x, float y, float width, float height) {
        Minecraft.getInstance().getMainRenderTarget().enableStencil();
        RenderSystem.enableScissor((int)(x * getGuiScale()),
                (int)((Minecraft.getInstance().getWindow().getHeight() - (y + height) * getGuiScale())),
                (int)(width * getGuiScale()),
                (int)(height * getGuiScale()));
    }

    private void disableScissor() {
        RenderSystem.disableScissor();
    }

    private float getGuiScale() {
        return (float) Minecraft.getInstance().getWindow().getGuiScale();
    }
}