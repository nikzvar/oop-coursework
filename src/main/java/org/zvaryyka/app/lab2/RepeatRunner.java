package org.zvaryyka.app.lab2;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Predicate;

public class RepeatRunner {
    public List<Method> findMethods(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Repeat.class))
                .filter(method -> Modifier.isProtected(method.getModifiers())
                        || Modifier.isPrivate(method.getModifiers()))
                .sorted(Comparator.comparing(Method::getName).thenComparing(Method::toGenericString))
                .toList();
    }

    public String run(Object target, Predicate<Method> selection) throws ReflectiveOperationException {
        StringJoiner output = new StringJoiner("\n");
        for (Method method : findMethods(target.getClass())) {
            if (!selection.test(method)) {
                continue;
            }
            method.setAccessible(true);
            Object[] arguments = createArguments(method.getParameterTypes());
            int count = method.getAnnotation(Repeat.class).value();
            for (int i = 0; i < count; i++) {
                Object result = method.invoke(target, arguments);
                String line = result == null ? method.getName() + "(): вызван" : result.toString();
                output.add("[%d/%d] %s".formatted(i + 1, count, line));
            }
        }
        return output.toString();
    }

    private Object[] createArguments(Class<?>[] types) throws ReflectiveOperationException {
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            Class<?> type = types[i];
            if (type.isPrimitive()) {
                arguments[i] = Array.get(Array.newInstance(type, 1), 0);
            } else if (type.isArray()) {
                arguments[i] = Array.newInstance(type.getComponentType(), 0);
            } else {
                arguments[i] = type.getDeclaredConstructor().newInstance();
            }
        }
        return arguments;
    }
}
