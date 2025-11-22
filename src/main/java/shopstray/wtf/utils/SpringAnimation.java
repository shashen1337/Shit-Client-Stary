package shopstray.wtf.utils;

/**
 * iOS风格的弹性动画（Spring Animation）
 * 提供类似iOS的果冻效果和丝滑的非线性动画
 * 使用临界阻尼算法，确保一次轻微回弹后快速收敛
 */
public class SpringAnimation {
    private float currentValue;
    private float targetValue;
    private float velocity;

    // iOS风格的弹性参数
    private float dampingRatio = 0.85F;  // 阻尼比（0-1），0.85表示轻微欠阻尼，允许一次回弹
    private float stiffness = 200.0F;    // 刚度系数，控制回弹速度
    private float mass = 1.0F;           // 质量，影响惯性

    // 原始参数（用于快速切换后恢复）
    private float originalStiffness = 200.0F;
    private boolean isBoosted = false;   // 是否处于加速状态

    // 阈值，当接近目标值时停止动画
    private static final float THRESHOLD = 0.01F;
    private static final float VELOCITY_THRESHOLD = 0.05F;

    public SpringAnimation(float initialValue) {
        this.currentValue = initialValue;
        this.targetValue = initialValue;
        this.velocity = 0.0F;
        this.originalStiffness = this.stiffness;
    }

    public SpringAnimation(float initialValue, float targetValue) {
        this.currentValue = initialValue;
        this.targetValue = targetValue;
        this.velocity = 0.0F;
        this.originalStiffness = this.stiffness;
    }

    /**
     * 更新动画
     * 使用改进的弹簧-阻尼系统，实现iOS风格的平滑动画
     */
    public void update() {
        if (AnimationUtils.delta <= 0) return;

        float deltaTime = Math.min(AnimationUtils.delta / 1000.0F, 0.016F); // 转换为秒，限制最大deltaTime

        // 计算距离目标值的差值
        float displacement = targetValue - currentValue;

        // 如果已经非常接近目标值，直接设置为目标值
        if (Math.abs(displacement) < THRESHOLD && Math.abs(velocity) < VELOCITY_THRESHOLD) {
            currentValue = targetValue;
            velocity = 0.0F;
            // 如果处于加速状态，恢复原始刚度
            if (isBoosted) {
                stiffness = originalStiffness;
                isBoosted = false;
            }
            return;
        }

        // 如果处于加速状态且接近目标，恢复原始刚度
        if (isBoosted && Math.abs(displacement) < Math.abs(targetValue) * 0.2F) {
            stiffness = originalStiffness;
            isBoosted = false;
        }

        // 计算自然频率（omega）
        float omega = (float) Math.sqrt(stiffness / mass);

        // 计算临界阻尼系数
        float criticalDamping = 2.0F * omega * mass;

        // 实际阻尼系数（基于阻尼比）
        float dampingCoefficient = dampingRatio * criticalDamping;

        // 使用改进的弹簧-阻尼系统
        // F = -kx - cv (胡克定律 + 阻尼)
        // a = F/m = -(k/m)x - (c/m)v
        float springAcceleration = omega * omega * displacement;
        float dampingAcceleration = (dampingCoefficient / mass) * velocity;
        float acceleration = springAcceleration - dampingAcceleration;

        // 更新速度和位置（使用半隐式欧拉法，更稳定）
        velocity += acceleration * deltaTime;
        currentValue += velocity * deltaTime;

        // 当接近目标时，增加阻尼以减少振荡
        // 如果位移很小但速度仍然较大，说明可能过度回弹，增加阻尼
        if (Math.abs(displacement) < Math.abs(targetValue) * 0.1F && Math.abs(velocity) > 0.5F) {
            // 接近目标但速度仍然较大，应用额外阻尼
            velocity *= (1.0F - dampingRatio * 0.2F);
        }

        // 防止数值不稳定
        if (Float.isNaN(currentValue) || Float.isInfinite(currentValue)) {
            currentValue = targetValue;
            velocity = 0.0F;
        }
    }

    /**
     * 设置目标值
     */
    public void setTarget(float target) {
        this.targetValue = target;
    }

    /**
     * 获取当前值
     */
    public float getValue() {
        return currentValue;
    }

    /**
     * 获取目标值
     */
    public float getTarget() {
        return targetValue;
    }

    /**
     * 设置当前值（立即）
     */
    public void setValue(float value) {
        this.currentValue = value;
        this.velocity = 0.0F;
    }

    /**
     * 设置弹性参数（可选，用于微调动画效果）
     * @param dampingRatio 阻尼比（0-1），0.85表示轻微欠阻尼，允许一次轻微回弹
     * @param stiffness 刚度系数，控制回弹速度，值越大动画越快
     * @param mass 质量，影响惯性，值越大动画越慢
     */
    public void setSpringParams(float dampingRatio, float stiffness, float mass) {
        this.dampingRatio = MathUtils.clampValue(dampingRatio, 0.0F, 1.0F);
        this.stiffness = Math.max(1.0F, stiffness);
        this.mass = Math.max(0.1F, mass);
        // 更新原始刚度（如果还没有被加速过）
        if (!isBoosted) {
            this.originalStiffness = this.stiffness;
        }
    }

    /**
     * 检查动画是否完成
     */
    public boolean isFinished() {
        return Math.abs(currentValue - targetValue) < THRESHOLD && Math.abs(velocity) < VELOCITY_THRESHOLD;
    }

    /**
     * 重置动画状态
     */
    public void reset() {
        this.velocity = 0.0F;
    }

    /**
     * 获取当前速度
     */
    public float getVelocity() {
        return velocity;
    }

    /**
     * 设置速度（用于快速切换时加速动画）
     */
    public void setVelocity(float velocity) {
        this.velocity = velocity;
    }

    /**
     * 加速动画（在快速切换时使用）
     * 根据剩余距离动态计算速度，并临时增加刚度，让动画在中间位置也能快速响应
     */
    public void boostVelocity() {
        float displacement = targetValue - currentValue;
        if (displacement == 0) return;

        float direction = displacement > 0 ? 1.0F : -1.0F;
        float absDisplacement = Math.abs(displacement);

        // 保存原始刚度（如果还没有保存）
        if (!isBoosted) {
            originalStiffness = stiffness;
        }

        // 临时大幅增加刚度，让动画更快响应（特别是在中间位置）
        stiffness = originalStiffness * 2.5F;  // 增加到2.5倍
        isBoosted = true;

        // 根据剩余距离动态计算速度
        // 距离越远，初始速度越大，确保快速到达目标
        // 使用平方根函数，让速度增长更平滑
        float baseSpeed = (float) Math.sqrt(absDisplacement) * 8.0F;  // 基础速度基于距离
        float minSpeed = 80.0F;  // 最小速度，确保即使在中间位置也有足够速度
        float maxSpeed = 200.0F; // 最大速度，防止过快

        // 计算目标速度
        float targetSpeed = MathUtils.clampValue(baseSpeed, minSpeed, maxSpeed);

        // 检查当前速度方向
        float currentDirection = velocity > 0 ? 1.0F : (velocity < 0 ? -1.0F : 0.0F);

        if (currentDirection == 0 || currentDirection == direction) {
            // 同向或静止，使用目标速度和当前速度的较大值，并增强
            velocity = direction * Math.max(Math.abs(velocity), targetSpeed) * 1.3F;
        } else {
            // 反向，直接设置为目标速度（反转方向）
            velocity = direction * targetSpeed;
        }
    }
}

