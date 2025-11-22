package shopstray.wtf.ui.hud.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;
import shopstray.wtf.Naven;
import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventMouseClick;
import shopstray.wtf.events.impl.EventRender2D;
import shopstray.wtf.modules.Category;
import shopstray.wtf.modules.Module;
import shopstray.wtf.modules.ModuleInfo;
import shopstray.wtf.modules.ModuleManager;
import shopstray.wtf.utils.RenderUtils;
import shopstray.wtf.utils.RoundedUtils;
import shopstray.wtf.utils.renderer.Fonts;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@ModuleInfo(
        name = "EditHUD",
        CNname = "HUD编辑",
        description = "Open chat to drag HUD components with the mouse",
        category = Category.HUD
)
public class EditHUD extends Module {
    private static final float MIN_BOUNDS_WIDTH = 40.0F;
    private static final float MIN_BOUNDS_HEIGHT = 24.0F;
    private static final List<HudElementAdapter<?>> ADAPTERS = List.of(
            new HudElementAdapter<>(
                    SessionHUD.class,
                    new PositionAccessor<SessionHUD>() {
                        @Override
                        public float getX(SessionHUD module) {
                            return module.getX();
                        }

                        @Override
                        public float getY(SessionHUD module) {
                            return module.getY();
                        }

                        @Override
                        public void setPosition(SessionHUD module, float x, float y) {
                            module.setPosition(x, y);
                        }
                    },
                    EditHUD::computeSessionBounds
            ),
            new HudElementAdapter<>(
                    InventoryHud.class,
                    new PositionAccessor<InventoryHud>() {
                        @Override
                        public float getX(InventoryHud module) {
                            return module.getX();
                        }

                        @Override
                        public float getY(InventoryHud module) {
                            return module.getY();
                        }

                        @Override
                        public void setPosition(InventoryHud module, float x, float y) {
                            module.setPosition(x, y);
                        }
                    },
                    EditHUD::computeInventoryBounds
            ),
            new HudElementAdapter<>(
                    Effects.class,
                    new PositionAccessor<Effects>() {
                        @Override
                        public float getX(Effects module) {
                            return module.getX();
                        }

                        @Override
                        public float getY(Effects module) {
                            return module.getY();
                        }

                        @Override
                        public void setPosition(Effects module, float x, float y) {
                            module.setPosition(x, y);
                        }
                    },
                    EditHUD::computeEffectsBounds
            ),
            new HudElementAdapter<>(
                    TargetHud.class,
                    new PositionAccessor<TargetHud>() {
                        @Override
                        public float getX(TargetHud module) {
                            return module.getX();
                        }

                        @Override
                        public float getY(TargetHud module) {
                            return module.getY();
                        }

                        @Override
                        public void setPosition(TargetHud module, float x, float y) {
                            module.setPosition(x, y);
                        }
                    },
                    EditHUD::computeTargetHudBounds
            ),
            new HudElementAdapter<>(
                    ModuleList.class,
                    new PositionAccessor<ModuleList>() {
                        @Override
                        public float getX(ModuleList module) {
                            return module.getX();
                        }

                        @Override
                        public float getY(ModuleList module) {
                            return module.getY();
                        }

                        @Override
                        public void setPosition(ModuleList module, float x, float y) {
                            module.setPosition(x, y);
                        }
                    },
                    EditHUD::computeModuleListBounds
            )
    );

    private final List<HudElement> elements = new ArrayList<>();
    private Module draggingModule;
    private HudElement draggingElement;
    private float dragOffsetX;
    private float dragOffsetY;
    private boolean wasLeftPressed;

    public EditHUD() {
        this.setEnabled(true);
    }

    @EventTarget
    public void onRender(EventRender2D event) {
        if (!this.isEnabled()) {
            return;
        }

        if (!(mc.screen instanceof ChatScreen)) {
            stopDragging();
            elements.clear();
            wasLeftPressed = false;
            return;
        }

        refreshElements();
        PoseStack poseStack = event.getStack();
        float mouseX = getScaledMouseX();
        float mouseY = getScaledMouseY();

        boolean isLeftPressed = isLeftMouseButtonDown();
        if (isLeftPressed && !wasLeftPressed) {
            attemptStartDragging(mouseX, mouseY);
        } else if (!isLeftPressed && wasLeftPressed && draggingElement != null) {
            stopDragging();
        }
        wasLeftPressed = isLeftPressed;

        if (draggingElement != null) {
            updateDragging(mouseX, mouseY);
        }

        for (HudElement element : elements) {
            float x = element.getX();
            float y = element.getY();
            float width = element.getWidth();
            float height = element.getHeight();
            boolean hovered = isInside(mouseX, mouseY, x, y, width, height);
            boolean isDragging = draggingElement != null && draggingElement.module == element.module;

            Color fillColor = hovered || isDragging
                    ? new Color(30, 144, 255, 80)
                    : new Color(0, 0, 0, 60);
            Color borderColor = hovered || isDragging
                    ? new Color(120, 200, 255, 140)
                    : new Color(255, 255, 255, 90);

            RoundedUtils.drawRoundedRect(poseStack, x - 2.0F, y - 2.0F, width + 4.0F, height + 4.0F, 4.0F, fillColor);
            drawBorder(poseStack, x - 2.0F, y - 2.0F, width + 4.0F, height + 4.0F, borderColor);

            float labelX = x + 4.0F;
            float labelY = y - 10.0F;
            Fonts.harmony.render(poseStack, element.displayName, labelX, labelY, Color.WHITE, false, 0.35F);
        }
    }

    @EventTarget
    public void onMouseClick(EventMouseClick event) {
        if (!this.isEnabled()) {
            return;
        }

        if (event.getKey() != 0) {
            return;
        }

        if (!(mc.screen instanceof ChatScreen)) {
            if (event.isState()) {
                stopDragging();
            }
            return;
        }

        refreshElements();
        float mouseX = getScaledMouseX();
        float mouseY = getScaledMouseY();

        if (!event.isState()) { // mouse press (state=false means pressed)
            attemptStartDragging(mouseX, mouseY);
        } else { // release (state=true)
            stopDragging();
        }
    }

    private void refreshElements() {
        elements.clear();
        HudElement newDragging = null;

        for (HudElementAdapter<?> adapter : ADAPTERS) {
            HudElement element = adapter.create(mc);
            if (element == null) {
                continue;
            }
            elements.add(element);
            if (draggingModule != null && element.module == draggingModule) {
                newDragging = element;
            }
        }

        if (draggingModule != null && newDragging == null) {
            stopDragging();
        } else if (newDragging != null) {
            draggingElement = newDragging;
        }
    }

    private void attemptStartDragging(float mouseX, float mouseY) {
        for (int i = elements.size() - 1; i >= 0; i--) {
            HudElement element = elements.get(i);
            if (isInside(mouseX, mouseY, element.getX(), element.getY(), element.getWidth(), element.getHeight())) {
                draggingModule = element.module;
                draggingElement = element;
                dragOffsetX = mouseX - element.getX();
                dragOffsetY = mouseY - element.getY();
                break;
            }
        }
    }

    private void updateDragging(float mouseX, float mouseY) {
        if (draggingElement == null) {
            return;
        }

        float width = draggingElement.getWidth();
        float height = draggingElement.getHeight();
        float screenWidth = mc.getWindow().getGuiScaledWidth();
        float screenHeight = mc.getWindow().getGuiScaledHeight();

        float targetX = mouseX - dragOffsetX;
        float targetY = mouseY - dragOffsetY;

        float clampedX = clamp(targetX, 0.0F, Math.max(0.0F, screenWidth - width));
        float clampedY = clamp(targetY, 0.0F, Math.max(0.0F, screenHeight - height));

        draggingElement.setPosition(clampedX, clampedY);
    }

    private void stopDragging() {
        if (draggingElement != null) {
            persistHudPositions();
        }
        draggingModule = null;
        draggingElement = null;
        wasLeftPressed = false;
    }

    private boolean isLeftMouseButtonDown() {
        long windowHandle = mc.getWindow().getWindow();
        boolean handlerPressed = mc.mouseHandler.isLeftPressed();

        if (windowHandle == 0L) {
            return handlerPressed;
        }

        int glfwState = GLFW.glfwGetMouseButton(windowHandle, GLFW.GLFW_MOUSE_BUTTON_LEFT);
        boolean glfwPressed = glfwState == GLFW.GLFW_PRESS;

        return handlerPressed || glfwPressed;
    }

    private void persistHudPositions() {
        Naven.getInstance().getFileManager().save();
    }

    private static Bounds computeSessionBounds(SessionHUD module, Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        float nameWidth = 80.0F;
        if (player != null) {
            nameWidth = (float) Fonts.harmony.getWidth(player.getName().getString(), 0.4F);
        }
        float width = Math.max(130.0F, 130.0F + nameWidth);
        float height = 68.0F;
        return new Bounds(width, height);
    }

    private static Bounds computeInventoryBounds(InventoryHud module, Minecraft minecraft) {
        int paddingX = 4;
        float width = 162.0F + paddingX + 6.0F;
        float fontHeight = (float) Fonts.bold.getHeight(false, 0.4F);
        float height = (float) (60.0F + fontHeight + 4.0F) + 6.0F;
        return new Bounds(width, height);
    }

    private static Bounds computeEffectsBounds(Effects module, Minecraft minecraft) {
        int effectCount = minecraft.player != null ? minecraft.player.getActiveEffects().size() : 0;
        float width = effectCount > 0 ? 170.0F : 140.0F;
        float height = 17.0F + Math.max(effectCount, 1) * 25.0F;
        return new Bounds(width, height);
    }

    private static Bounds computeTargetHudBounds(TargetHud module, Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        String displayName = player != null ? player.getName().getString() : "Player";
        float width = Math.max(140.0F, (float) Fonts.harmony.getWidth(displayName, 0.35F) + 50.0F);
        float height = 40.0F;
        return new Bounds(width, height);
    }

    private static Bounds computeModuleListBounds(ModuleList module, Minecraft minecraft) {
        float width = 20.0F;
        float fontHeight = (float) Fonts.bold.getHeight(false, 0.4F);
        float height = (float) (70.0F + fontHeight + 4.0F) + 6.0F;
        return new Bounds(width, height);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static boolean isInside(float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private float getScaledMouseX() {
        double rawX = mc.mouseHandler.xpos();
        double windowWidth = Math.max(1.0D, mc.getWindow().getWidth());
        double scaledWidth = mc.getWindow().getGuiScaledWidth();
        return (float) (rawX * scaledWidth / windowWidth);
    }

    private float getScaledMouseY() {
        double rawY = mc.mouseHandler.ypos();
        double windowHeight = Math.max(1.0D, mc.getWindow().getHeight());
        double scaledHeight = mc.getWindow().getGuiScaledHeight();
        return (float) (rawY * scaledHeight / windowHeight);
    }

    private void drawBorder(PoseStack poseStack, float x, float y, float width, float height, Color color) {
        int argb = color.getRGB();
        RenderUtils.fillBound(poseStack, x, y, width, 1.0F, argb);
        RenderUtils.fillBound(poseStack, x, y + height - 1.0F, width, 1.0F, argb);
        RenderUtils.fillBound(poseStack, x, y, 1.0F, height, argb);
        RenderUtils.fillBound(poseStack, x + width - 1.0F, y, 1.0F, height, argb);
    }

    private record Bounds(float width, float height) {}

    private interface PositionAccessor<T extends Module> {
        float getX(T module);

        float getY(T module);

        void setPosition(T module, float x, float y);
    }

    private interface BoundsProvider<T extends Module> {
        Bounds compute(T module, Minecraft minecraft);
    }

    private static class HudElementAdapter<T extends Module> {
        private final Class<T> moduleClass;
        private final PositionAccessor<T> accessor;
        private final BoundsProvider<T> boundsProvider;

        private HudElementAdapter(Class<T> moduleClass, PositionAccessor<T> accessor, BoundsProvider<T> boundsProvider) {
            this.moduleClass = moduleClass;
            this.accessor = accessor;
            this.boundsProvider = boundsProvider;
        }

        private HudElement create(Minecraft minecraft) {
            T module = ModuleManager.getModule(moduleClass);
            if (module == null || !module.isEnabled()) {
                return null;
            }

            Bounds bounds = boundsProvider.compute(module, minecraft);
            if (bounds == null) {
                return null;
            }

            float width = Math.max(MIN_BOUNDS_WIDTH, bounds.width());
            float height = Math.max(MIN_BOUNDS_HEIGHT, bounds.height());

            Supplier<Float> xSupplier = () -> accessor.getX(module);
            Supplier<Float> ySupplier = () -> accessor.getY(module);
            PositionSetter positionSetter = (x, y) -> accessor.setPosition(module, x, y);
            String displayName = module.getPrettyName();
            return new HudElement(module, xSupplier, ySupplier, positionSetter, width, height, displayName);
        }
    }

    private interface PositionSetter {
        void set(float x, float y);
    }

    private static class HudElement {
        private final Module module;
        private final Supplier<Float> xSupplier;
        private final Supplier<Float> ySupplier;
        private final PositionSetter setter;
        private final float width;
        private final float height;
        private final String displayName;

        private HudElement(Module module, Supplier<Float> xSupplier, Supplier<Float> ySupplier, PositionSetter setter,
                           float width, float height, String displayName) {
            this.module = module;
            this.xSupplier = xSupplier;
            this.ySupplier = ySupplier;
            this.setter = setter;
            this.width = width;
            this.height = height;
            this.displayName = displayName;
        }

        private float getX() {
            return xSupplier.get();
        }

        private float getY() {
            return ySupplier.get();
        }

        private float getWidth() {
            return width;
        }

        private float getHeight() {
            return height;
        }

        private void setPosition(float x, float y) {
            setter.set(x, y);
        }
    }
}

