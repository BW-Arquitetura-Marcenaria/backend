package br.com.bw.backend.entity.converter;

import jakarta.persistence.AttributeConverter;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnumAttributeConvertersTest {

    @TestFactory
    Stream<DynamicTest> convertersRoundTripEveryEnumValue() throws Exception {
        Path classes = Path.of(System.getProperty("user.dir"), "target", "classes",
                "br", "com", "bw", "backend", "entity", "converter");
        List<DynamicTest> tests = new ArrayList<>();

        try (Stream<Path> paths = Files.list(classes)) {
            paths.filter(path -> path.toString().endsWith("Converter.class"))
                    .forEach(path -> {
                        String name = path.getFileName().toString().replace(".class", "");
                        try {
                            Class<?> converterType = Class.forName(
                                    "br.com.bw.backend.entity.converter." + name);
                            tests.add(DynamicTest.dynamicTest(name, () -> verifyConverter(converterType)));
                        } catch (ClassNotFoundException e) {
                            throw new IllegalStateException("Could not load converter " + name, e);
                        }
                    });
        }

        return tests.stream();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void verifyConverter(Class<?> converterType) throws Exception {
        AttributeConverter converter = (AttributeConverter) converterType.getDeclaredConstructor().newInstance();
        Class<? extends Enum> enumType = enumType(converterType);
        var toDatabase = converterType.getMethod("convertToDatabaseColumn", Object.class);
        var toEntity = converterType.getMethod("convertToEntityAttribute", Object.class);
        var getValue = enumType.getMethod("getValor");

        for (Object value : enumType.getEnumConstants()) {
            String databaseValue = (String) getValue.invoke(value);
            assertEquals(databaseValue, toDatabase.invoke(converter, value));
            assertEquals(value, toEntity.invoke(converter, databaseValue));
        }

        assertNull(toDatabase.invoke(converter, new Object[]{null}));
        assertNull(toEntity.invoke(converter, new Object[]{null}));
        InvocationTargetException failure = assertThrows(InvocationTargetException.class,
                () -> toEntity.invoke(converter, "__invalid_value__"));
        assertEquals(IllegalArgumentException.class, failure.getCause().getClass());
    }

    @SuppressWarnings("unchecked")
    private static Class<? extends Enum> enumType(Class<?> converterType) {
        for (Type implemented : converterType.getGenericInterfaces()) {
            if (implemented instanceof ParameterizedType parameterized
                    && parameterized.getRawType() == AttributeConverter.class) {
                return (Class<? extends Enum>) parameterized.getActualTypeArguments()[0];
            }
        }
        throw new IllegalArgumentException("Converter does not declare its enum type: " + converterType);
    }
}
