package shopstray.wtf.utils;

/**
 * 锚点位置枚举
 * 用于HUD组件的定位系统
 */
public enum AnchorPosition {
    TOP_LEFT(0.0F, 0.0F),
    TOP_CENTER(0.5F, 0.0F),
    TOP_RIGHT(1.0F, 0.0F),
    MIDDLE_LEFT(0.0F, 0.5F),
    MIDDLE_CENTER(0.5F, 0.5F),
    MIDDLE_RIGHT(1.0F, 0.5F),
    BOTTOM_LEFT(0.0F, 1.0F),
    BOTTOM_CENTER(0.5F, 1.0F),
    BOTTOM_RIGHT(1.0F, 1.0F);

    private final float x;
    private final float y;

    AnchorPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}

