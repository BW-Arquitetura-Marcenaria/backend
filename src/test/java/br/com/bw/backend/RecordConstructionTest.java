package br.com.bw.backend;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RecordConstructionTest {

    @TestFactory
    Stream<DynamicTest> everyProjectRecordCanBeConstructed() throws Exception {
        Path projectClasses = Path.of(System.getProperty("user.dir"),
                "target", "classes", "br", "com", "bw", "backend");
        List<DynamicTest> tests = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(projectClasses)) {
            paths.filter(path -> path.toString().endsWith(".class"))
                    .forEach(path -> {
                        String className = "br.com.bw.backend."
                                + projectClasses.relativize(path).toString()
                                .replace(path.getFileSystem().getSeparator(), ".")
                                .replaceAll("\\.class$", "");
                        try {
                            Class<?> type = Class.forName(className);
                            if (type.isRecord()) {
                                tests.add(DynamicTest.dynamicTest(type.getName(), () -> assertRecordCanBeConstructed(type)));
                            }
                        } catch (ClassNotFoundException e) {
                            throw new IllegalStateException("Could not load DTO class " + className, e);
                        }
                    });
        }

        return tests.stream();
    }

    private static void assertRecordCanBeConstructed(Class<?> type) throws Exception {
        RecordComponent[] components = type.getRecordComponents();
        Class<?>[] parameterTypes = new Class<?>[components.length];
        Object[] values = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            parameterTypes[i] = components[i].getType();
            values[i] = defaultValue(parameterTypes[i]);
        }

        Constructor<?> constructor = type.getDeclaredConstructor(parameterTypes);
        constructor.setAccessible(true);
        Object record = constructor.newInstance(values);

        assertNotNull(record);
        for (int i = 0; i < components.length; i++) {
            var accessor = components[i].getAccessor();
            accessor.setAccessible(true);
            assertEquals(values[i], accessor.invoke(record));
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "test";
            }
            if (type == Optional.class) {
                return Optional.empty();
            }
            if (type.isEnum()) {
                Object[] values = type.getEnumConstants();
                return values.length == 0 ? null : values[0];
            }
            return null;
        }
        if (type == boolean.class) return false;
        if (type == char.class) return '\0';
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        throw new IllegalArgumentException("Unsupported primitive type: " + type);
    }
}
