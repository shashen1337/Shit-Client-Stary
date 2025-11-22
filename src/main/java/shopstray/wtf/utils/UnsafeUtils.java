package shopstray.wtf.utils;

import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.ProtectionDomain;

public class UnsafeUtils {
    public final static Unsafe unsafe;

    static {
        try {
            unsafe = getUnsafeInstance();
            if (unsafe == null) {
                throw new RuntimeException("Unable to get Unsafe instance");
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to get Unsafe instance", e);
        }
    }

    private static Unsafe getUnsafeInstance() throws NoSuchFieldException, IllegalAccessException, ClassNotFoundException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        return (Unsafe) theUnsafeField.get(null);
    }

    public static Object getObject(Object object,long offset) {
        return unsafe.getObject(object, offset);
    }

    public static long getFieldOffset(Field field) {
        return unsafe.objectFieldOffset(field);
    }

}