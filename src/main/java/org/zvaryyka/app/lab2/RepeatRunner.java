package org.zvaryyka.app.lab2;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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

    public String run(Object target, Predicate<Method> selection) {
        StringJoiner output = new StringJoiner("\n");
        for (Method method : findMethods(target.getClass())) {
            if (!selection.test(method)) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object[] arguments = createArguments(method.getParameterTypes(), new HashSet<>());
                int count = method.getAnnotation(Repeat.class).value();
                for (int i = 0; i < count; i++) {
                    Object result = method.invoke(target, arguments);
                    String line = result == null ? method.getName() + "(): вызван" : result.toString();
                    output.add("[%d/%d] %s".formatted(i + 1, count, line));
                }
            } catch (ReflectiveOperationException e) {
                System.err.println("Cannot invoke " + method.getName() + ": " + e);
            }
        }
        return output.toString();
    }

    private Object[] createArguments(Class<?>[] types, Set<Class<?>> constructing)
            throws ReflectiveOperationException {
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            arguments[i] = createValue(types[i], constructing);
        }
        return arguments;
    }

    private Object createValue(Class<?> type, Set<Class<?>> constructing)
            throws ReflectiveOperationException {
        if (type.isPrimitive()) {
            return Array.get(Array.newInstance(type, 1), 0);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants.length > 0) {
                return constants[0];
            }
            throw new InstantiationException("No enum constants for " + type.getTypeName());
        }
        if (!constructing.add(type)) {
            throw new InstantiationException("Cyclic constructor dependency for " + type.getTypeName());
        }
        try {
            Constructor<?>[] constructors = type.getDeclaredConstructors();
            Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));
            ReflectiveOperationException lastFailure = null;
            for (Constructor<?> constructor : constructors) {
                try {
                    if (!constructor.trySetAccessible()) {
                        throw new IllegalAccessException("Cannot access " + constructor);
                    }
                    return constructor.newInstance(createArguments(constructor.getParameterTypes(), constructing));
                } catch (ReflectiveOperationException e) {
                    lastFailure = e;
                }
            }
            throw new ReflectiveOperationException("Cannot create argument of type " + type.getTypeName(), lastFailure);
        } finally {
            constructing.remove(type);
        }
    }
}
