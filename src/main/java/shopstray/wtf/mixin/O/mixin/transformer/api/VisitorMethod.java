package shopstray.wtf.mixin.O.mixin.transformer.api;

import org.objectweb.asm.MethodVisitor;
import shopstray.wtf.mixin.O.mixin.MixinLoader;

public class VisitorMethod extends MethodVisitor {
    private final String[] target;

    public VisitorMethod(String[] target) {
        super(MixinLoader.ASM_API);
        this.target = target;
    }

    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
        target[0] = owner + "." + name + descriptor;
    }

    public String[] getTarget() {
        return target;
    }
}
