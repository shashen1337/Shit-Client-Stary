package shopstray.wtf.utils;

import net.minecraft.client.Minecraft;

/**
 * 位置类 - 使用锚点系统来避免窗口大小变化时的位置偏移
 * 参考了其他客户端的实现
 */
public class Position {

    private AnchorPosition anchor;
    private float x, y, width, height;
    private float scale;
    private final Minecraft mc;

    public Position(float x, float y, float width, float height) {
        this.mc = Minecraft.getInstance();
        setSize(width, height);
        setPosition(x, y);
        this.scale = 1.0F;
    }

    /**
     * 根据绝对位置设置锚点和相对偏移
     */
    public void setPosition(float x, float y) {
        float rightX = x + width;
        float bottomY = y + height;
        float screenWidth = getScreenWidth();
        float screenHeight = getScreenHeight();

        // 根据位置自动确定锚点
        if (x <= screenWidth / 3f && y <= screenHeight / 3f) {
            this.anchor = AnchorPosition.TOP_LEFT;
        } else if (rightX >= screenWidth / 3f * 2f && y <= screenHeight / 3f) {
            this.anchor = AnchorPosition.TOP_RIGHT;
        } else if (x <= screenWidth / 3f && bottomY >= screenHeight / 3f * 2f) {
            this.anchor = AnchorPosition.BOTTOM_LEFT;
        } else if (rightX >= screenWidth / 3f * 2f && bottomY >= screenHeight / 3f * 2f) {
            this.anchor = AnchorPosition.BOTTOM_RIGHT;
        } else if (y <= screenHeight / 3f) {
            this.anchor = AnchorPosition.TOP_CENTER;
        } else if (x <= screenWidth / 3f) {
            this.anchor = AnchorPosition.MIDDLE_LEFT;
        } else if (rightX >= screenWidth / 3f * 2f) {
            this.anchor = AnchorPosition.MIDDLE_RIGHT;
        } else if (bottomY >= screenHeight / 3f * 2f) {
            this.anchor = AnchorPosition.BOTTOM_CENTER;
        } else {
            this.anchor = AnchorPosition.MIDDLE_CENTER;
        }

        // 计算相对于锚点的偏移量
        this.x = x - getAnchorX(screenWidth) + getAnchorX(width);
        this.y = y - getAnchorY(screenHeight) + getAnchorY(height);
    }

    /**
     * 直接设置原始位置（不更新锚点）
     */
    public void setRawPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /**
     * 设置尺寸
     */
    public void setSize(float width, float height) {
        this.width = width * scale;
        this.height = height * scale;
    }

    /**
     * 更新尺寸并重新计算位置
     */
    public void updateSizePosition(float width, float height) {
        float x = getX();
        float y = getY();
        setSize(width, height);
        setPosition(x, y);
    }

    /**
     * 获取绝对X坐标
     */
    public float getX() {
        return x + getAnchorX(getScreenWidth()) - getAnchorX(width);
    }

    /**
     * 获取绝对Y坐标
     */
    public float getY() {
        return y + getAnchorY(getScreenHeight()) - getAnchorY(height);
    }

    /**
     * 获取原始X坐标（相对于锚点的偏移）
     */
    public float getRawX() {
        return x;
    }

    /**
     * 获取原始Y坐标（相对于锚点的偏移）
     */
    public float getRawY() {
        return y;
    }

    /**
     * 获取右边界X坐标
     */
    public float getRightX() {
        return getX() + width;
    }

    /**
     * 获取下边界Y坐标
     */
    public float getBottomY() {
        return getY() + height;
    }

    /**
     * 获取中心X坐标
     */
    public float getCenterX() {
        return getX() + width / 2f;
    }

    /**
     * 获取中心Y坐标
     */
    public float getCenterY() {
        return getY() + height / 2f;
    }

    /**
     * 获取宽度
     */
    public float getWidth() {
        return width;
    }

    /**
     * 获取高度
     */
    public float getHeight() {
        return height;
    }

    /**
     * 获取锚点
     */
    public AnchorPosition getAnchor() {
        return anchor;
    }

    /**
     * 设置锚点
     */
    public void setAnchor(AnchorPosition anchor) {
        this.anchor = anchor;
    }

    /**
     * 获取锚点的X偏移量
     */
    private float getAnchorX(float value) {
        return value * anchor.getX();
    }

    /**
     * 获取锚点的Y偏移量
     */
    private float getAnchorY(float value) {
        return value * anchor.getY();
    }

    /**
     * 获取屏幕宽度
     */
    private float getScreenWidth() {
        return mc.getWindow().getGuiScaledWidth();
    }

    /**
     * 获取屏幕高度
     */
    private float getScreenHeight() {
        return mc.getWindow().getGuiScaledHeight();
    }

    /**
     * 获取缩放比例
     */
    public float getScale() {
        return scale;
    }

    /**
     * 设置缩放比例
     */
    public void setScale(float scale) {
        this.scale = Math.max(0.2F, Math.min(5.0F, scale));
    }
}

