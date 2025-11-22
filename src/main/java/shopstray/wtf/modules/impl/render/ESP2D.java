//package shopstray.wtf.modules.impl.render;
//
//import net.minecraft.client.Camera;
//import net.minecraft.util.Mth;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.entity.player.Player;
//import net.minecraft.world.entity.item.ItemEntity;
//import net.minecraft.world.entity.monster.Monster;
//import net.minecraft.world.entity.monster.Slime;
//import net.minecraft.world.entity.animal.Animal;
//import net.minecraft.world.entity.npc.Villager;
//import net.minecraft.world.entity.animal.IronGolem;
//import net.minecraft.world.phys.AABB;
//import net.minecraft.world.phys.Vec3;
//import com.mojang.blaze3d.vertex.PoseStack;
//import net.minecraft.client.gui.GuiGraphics;
//import shopstray.wtf.events.api.EventTarget;
//import shopstray.wtf.events.impl.EventRender2D;
//import shopstray.wtf.modules.Category;
//import shopstray.wtf.modules.Module;
//import shopstray.wtf.modules.ModuleInfo;
//import shopstray.wtf.utils.RenderUtils;
//import shopstray.wtf.utils.ScreenProjector;
//import shopstray.wtf.values.ValueBuilder;
//import shopstray.wtf.values.impl.BooleanValue;
//import shopstray.wtf.values.impl.FloatValue;
//import shopstray.wtf.values.impl.ModeValue;
//
//import java.awt.*;
//import java.util.HashMap;
//import java.util.Map;
//
//@ModuleInfo(
//        name = "ESP2D",
//        CNname = "透视",
//        description = "ESP effect for entities",
//        category = Category.RENDER
//)
//public class ESP2D extends Module {
//    public BooleanValue players = ValueBuilder.create(this, "Players").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue animals = ValueBuilder.create(this, "Animals").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue mobs = ValueBuilder.create(this, "Mobs").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue invisible = ValueBuilder.create(this, "Invisible").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue passives = ValueBuilder.create(this, "Passives").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue droppedItems = ValueBuilder.create(this, "Dropped Items").setDefaultBooleanValue(false).build().getBooleanValue();
//    public BooleanValue health = ValueBuilder.create(this, "Health Bar").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue tags = ValueBuilder.create(this, "Tags").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue filled = ValueBuilder.create(this, "Filled").setDefaultBooleanValue(true).build().getBooleanValue();
//    public BooleanValue box = ValueBuilder.create(this, "Box").setDefaultBooleanValue(true).build().getBooleanValue();
//    ModeValue boxMode = ValueBuilder.create(this, "EspMode").setModes("Box", "Corners").build().getModeValue();
//    public final FloatValue thickness = ValueBuilder.create(this, "Thickness")
//            .setFloatStep(0.25F)
//            .setDefaultFloatValue(1.5F)
//            .setMinFloatValue(0.25F)
//            .setMaxFloatValue(5.0F)
//            .build()
//            .getFloatValue();
//
//    private final int black = new Color(0, 0, 0, 150).getRGB();
//
//     缓存实体的屏幕位置，避免每帧重新计算
//    private final Map<Entity, ScreenPosResult> entityPositions = new HashMap<>();
//
//    @EventTarget
//    public final void onRender2DEvent(final EventRender2D event) {
//        if (mc.level == null || mc.player == null) return;
//
//        PoseStack poseStack = event.getStack();
//        GuiGraphics guiGraphics = event.getGuiGraphics();
//
//         清空缓存
//        entityPositions.clear();
//
//         预计算所有实体的屏幕位置
//        for (Entity entity : mc.level.entitiesForRendering()) {
//            if (entity == mc.player) continue;
//            if (mc.player.distanceTo(entity) > 64) continue;
//
//            if (isValid(entity)) {
//                ScreenPosResult screenPos = calculateEntityScreenPos(entity);
//                if (screenPos != null && screenPos.isVisible()) {
//                    entityPositions.put(entity, screenPos);
//                }
//            }
//        }
//
//        poseStack.pushPose();
//
//         渲染所有缓存的实体
//        for (Map.Entry<Entity, ScreenPosResult> entry : entityPositions.entrySet()) {
//            renderEntityESP(poseStack, guiGraphics, entry.getKey(), entry.getValue());
//        }
//
//        poseStack.popPose();
//    }
//
//    private ScreenPosResult calculateEntityScreenPos(Entity entity) {
//         使用当前 tick 的位置（2D渲染不需要插值）
//        double x = entity.getX();
//        double y = entity.getY();
//        double z = entity.getZ();
//
//        double width = entity.getBbWidth() / 2.0;
//        double height = entity.getBbHeight();
//
//         创建包围盒
//        AABB aabb = new AABB(
//                x - width, y, z - width,
//                x + width, y + height, z + width
//        );
//
//        return getEntityScreenPosUsingProjector(aabb);
//    }
//
//    private ScreenPosResult getEntityScreenPosUsingProjector(AABB aabb) {
//        Vec3[] corners = getAABBCorners(aabb);
//        double minX = Double.MAX_VALUE;
//        double minY = Double.MAX_VALUE;
//        double maxX = Double.MIN_VALUE;
//        double maxY = Double.MIN_VALUE;
//        boolean visible = false;
//
//        for (Vec3 corner : corners) {
//             使用新的 ScreenProjector 工具类
//            Vec3 screenPos = ScreenProjector.projectToGui(corner.x, corner.y, corner.z);
//            if (screenPos != null) {
//                minX = Math.min(minX, screenPos.x);
//                minY = Math.min(minY, screenPos.y);
//                maxX = Math.max(maxX, screenPos.x);
//                maxY = Math.max(maxY, screenPos.y);
//                visible = true;
//            }
//        }
//
//        if (!visible) return null;
//        return new ScreenPosResult(minX, minY, maxX, maxY);
//    }
//
//    private Vec3[] getAABBCorners(AABB aabb) {
//        return new Vec3[] {
//                new Vec3(aabb.minX, aabb.minY, aabb.minZ),
//                new Vec3(aabb.minX, aabb.maxY, aabb.minZ),
//                new Vec3(aabb.maxX, aabb.minY, aabb.minZ),
//                new Vec3(aabb.maxX, aabb.maxY, aabb.minZ),
//                new Vec3(aabb.minX, aabb.minY, aabb.maxZ),
//                new Vec3(aabb.minX, aabb.maxY, aabb.maxZ),
//                new Vec3(aabb.maxX, aabb.minY, aabb.maxZ),
//                new Vec3(aabb.maxX, aabb.maxY, aabb.maxZ)
//        };
//    }
//
//    private void renderEntityESP(PoseStack poseStack, GuiGraphics guiGraphics, Entity entity, ScreenPosResult screenPos) {
//        double posX = screenPos.minX();
//        double posY = screenPos.minY();
//        double endPosX = screenPos.maxX();
//        double endPosY = screenPos.maxY();
//
//        final Color color = new Color(getColor(entity));
//        final double thicknessValue = thickness.getCurrentValue();
//
//         绘制填充框
//        if (filled.getCurrentValue()) {
//            drawRect(poseStack, posX, posY, endPosX, endPosY,
//                    new Color(color.getRed(), color.getGreen(), color.getBlue(), 80).getRGB());
//        }
//
//         绘制血条
//        if (health.getCurrentValue() && entity instanceof LivingEntity living) {
//            renderHealthBar(poseStack, living, posX, posY, endPosX, endPosY);
//        }
//
//         绘制标签
//        if (tags.getCurrentValue()) {
//            renderNameTag(poseStack, guiGraphics, entity, posX, posY, endPosX, endPosY);
//        }
//
//         绘制边框
//        if (box.getCurrentValue()) {
//            renderBox(poseStack, boxMode.getCurrentMode(), posX, posY, endPosX, endPosY, thicknessValue);
//        }
//    }
//
//    private void renderHealthBar(PoseStack poseStack, LivingEntity entity, double posX, double posY, double endPosX, double endPosY) {
//        float healthPercentage = entity.getHealth() / entity.getMaxHealth();
//        healthPercentage = Mth.clamp(healthPercentage, 0.0f, 1.0f);
//
//        double barWidth = 3;
//        double barHeight = endPosY - posY;
//        double healthHeight = barHeight * healthPercentage;
//
//         背景
//        drawRect(poseStack, posX - 6, posY, posX - 3, endPosY, new Color(0, 0, 0, 100).getRGB());
//         边框
//        drawOutline(poseStack, posX - 6, posY, barWidth, barHeight, 1, black);
//         血条
//        drawRect(poseStack, posX - 5.5, endPosY - healthHeight, posX - 3.5, endPosY, getHealthColor(entity));
//    }
//
//    private void renderNameTag(PoseStack poseStack, GuiGraphics guiGraphics, Entity entity, double posX, double posY, double endPosX, double endPosY) {
//        String name = entity instanceof ItemEntity item ?
//                item.getItem().getHoverName().getString() :
//                entity.getDisplayName().getString();
//
//        double centerX = posX + (endPosX - posX) / 2;
//        double textY = posY - 15;
//
//         背景
//        int textWidth = mc.font.width(name);
//        drawRect(poseStack, centerX - textWidth / 2 - 2, textY - 2,
//                centerX + textWidth / 2 + 2, textY + 10, new Color(0, 0, 0, 150).getRGB());
//
//         文本 - 使用 GuiGraphics 绘制
//        poseStack.pushPose();
//        poseStack.translate(centerX - textWidth / 2, textY, 0);
//        guiGraphics.drawString(mc.font, name, 0, 0, -1);
//        poseStack.popPose();
//    }
//
//    private void renderBox(PoseStack poseStack, String mode, double posX, double posY, double endPosX, double endPosY, double thickness) {
//        final int white = new Color(255, 255, 255).getRGB();
//        final int mainColor = getBoxColor();
//
//        switch (mode) {
//            case "Box" -> {
//                 简化边框绘制
//                drawOutline(poseStack, posX, posY, endPosX - posX, endPosY - posY, thickness, mainColor);
//            }
//            case "Corners" -> {
//                drawCornerBox(poseStack, posX, posY, endPosX, endPosY, thickness, mainColor);
//            }
//        }
//    }
//
//    private void drawCornerBox(PoseStack poseStack, double posX, double posY, double endPosX, double endPosY, double thickness, int color) {
//        double width = endPosX - posX;
//        double height = endPosY - posY;
//        double cornerLength = Math.min(width, height) * 0.3;
//
//         左上角
//        drawRect(poseStack, posX, posY, posX + cornerLength, posY + thickness, color);
//        drawRect(poseStack, posX, posY, posX + thickness, posY + cornerLength, color);
//
//         左下角
//        drawRect(poseStack, posX, endPosY - thickness, posX + cornerLength, endPosY, color);
//        drawRect(poseStack, posX, endPosY - cornerLength, posX + thickness, endPosY, color);
//
//         右上角
//        drawRect(poseStack, endPosX - cornerLength, posY, endPosX, posY + thickness, color);
//        drawRect(poseStack, endPosX - thickness, posY, endPosX, posY + cornerLength, color);
//
//         右下角
//        drawRect(poseStack, endPosX - cornerLength, endPosY - thickness, endPosX, endPosY, color);
//        drawRect(poseStack, endPosX - thickness, endPosY - cornerLength, endPosX, endPosY, color);
//    }
//
//     基础绘制方法
//    private void drawRect(PoseStack poseStack, double x, double y, double endX, double endY, int color) {
//        double left = Math.min(x, endX);
//        double right = Math.max(x, endX);
//        double top = Math.min(y, endY);
//        double bottom = Math.max(y, endY);
//
//        RenderUtils.drawRect(poseStack, (int) left, (int) top, (int) right, (int) bottom, color);
//    }
//
//    private void drawOutline(PoseStack poseStack, double x, double y, double width, double height, double lineWidth, int color) {
//         上边
//        drawRect(poseStack, x, y, x + width, y + lineWidth, color);
//         下边
//        drawRect(poseStack, x, y + height - lineWidth, x + width, y + height, color);
//         左边
//        drawRect(poseStack, x, y, x + lineWidth, y + height, color);
//         右边
//        drawRect(poseStack, x + width - lineWidth, y, x + width, y + height, color);
//    }
//
//    private int getColor(Entity entity) {
//         根据实体类型返回不同颜色
//        if (entity instanceof Player) return new Color(0, 100, 255).getRGB();
//        if (entity instanceof Monster) return new Color(255, 50, 50).getRGB();
//        if (entity instanceof Animal) return new Color(50, 255, 50).getRGB();
//        if (entity instanceof Villager || entity instanceof IronGolem) return new Color(255, 200, 0).getRGB();
//        if (entity instanceof ItemEntity) return new Color(200, 200, 200).getRGB();
//        return new Color(255, 255, 255).getRGB();
//    }
//
//    private int getBoxColor() {
//        return new Color(255, 255, 255).getRGB();
//    }
//
//    private int getHealthColor(LivingEntity entity) {
//        float ratio = Math.max(0.0F, Math.min(entity.getHealth(), entity.getMaxHealth()) / entity.getMaxHealth());
//        return Color.HSBtoRGB(ratio / 3.0F, 1.0F, 1.0f) | 0xFF000000;
//    }
//
//    private boolean isValid(Entity entity) {
//        if (entity instanceof LivingEntity living) {
//            return isValidType(living) && entity.isAlive() && (!entity.isInvisible() || invisible.getCurrentValue());
//        }
//        return droppedItems.getCurrentValue() && entity instanceof ItemEntity;
//    }
//
//    private boolean isValidType(LivingEntity entity) {
//        return (players.getCurrentValue() && entity instanceof Player) ||
//                (mobs.getCurrentValue() && (entity instanceof Monster || entity instanceof Slime)) ||
//                (passives.getCurrentValue() && (entity instanceof Villager || entity instanceof IronGolem)) ||
//                (animals.getCurrentValue() && entity instanceof Animal);
//    }
//
//     记录屏幕坐标的辅助类
//    private record ScreenPosResult(double minX, double minY, double maxX, double maxY) {
//        boolean isVisible() {
//            return minX != Double.MAX_VALUE && minY != Double.MAX_VALUE &&
//                    maxX != Double.MIN_VALUE && maxY != Double.MIN_VALUE;
//        }
//    }
//}