package dev.javacourse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** 第 37～40 课：公开 API 的受控反射，不绕过封装。 */
public final class M10JvmDemo {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Operation {
    }

    public static final class Course {
        @Operation
        public String title() {
            return "Java 21";
        }

        public String year() {
            return "2026";
        }
    }

    private M10JvmDemo() {
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Course course = Course.class.getDeclaredConstructor().newInstance();
        for (Method method : Course.class.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Operation.class)) {
                if (!Modifier.isPublic(method.getModifiers()) || method.getParameterCount() != 0) {
                    throw new IllegalArgumentException("Operation 必须是公开无参方法");
                }
                try {
                    System.out.println(method.getName() + "=" + method.invoke(course));
                } catch (InvocationTargetException error) {
                    throw new IllegalStateException("操作执行失败：" + method.getName(), error.getCause());
                }
            }
        }
        System.out.println("javaFeature=" + Runtime.version().feature());
    }
}
