package br.com.bw.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ControllerInstantiationTest {

    @Test
    void instantiateAllControllersWithMocks() throws Exception {
        File src = new File(System.getProperty("user.dir"), "src/main/java/br/com/bw/backend/controller");
        List<File> files = new ArrayList<>();
        walk(src, files);

        for (File f : files) {
            if (!f.getName().endsWith(".java")) continue;
            String rel = src.toPath().relativize(f.toPath()).toString();
            String className = "br.com.bw.backend.controller." + rel.replace(File.separatorChar, '.').replaceAll("\\.java$", "");
            if (className.contains("$")) continue;

            Class<?> cls = Class.forName(className);
            Constructor<?>[] ctors = cls.getConstructors();
            Object instance;
            if (ctors.length == 0) {
                instance = cls.getDeclaredConstructor().newInstance();
            } else {
                Constructor<?> ctor = ctors[0];
                Class<?>[] pts = ctor.getParameterTypes();
                Object[] args = new Object[pts.length];
                for (int i = 0; i < pts.length; i++) {
                    Class<?> pt = pts[i];
                    if (pt.isPrimitive()) {
                        if (pt == boolean.class) args[i] = false;
                        else if (pt == byte.class) args[i] = (byte) 0;
                        else if (pt == short.class) args[i] = (short) 0;
                        else if (pt == int.class) args[i] = 0;
                        else if (pt == long.class) args[i] = 0L;
                        else if (pt == float.class) args[i] = 0f;
                        else if (pt == double.class) args[i] = 0d;
                        else args[i] = 0;
                    } else if (pt == String.class) {
                        args[i] = "test";
                    } else if (pt == BigDecimal.class) {
                        args[i] = BigDecimal.ZERO;
                    } else {
                        try {
                            args[i] = Mockito.mock(pt);
                        } catch (Exception e) {
                            args[i] = null;
                        }
                    }
                }
                instance = ctor.newInstance(args);
            }
            assertNotNull(instance, () -> "Could not instantiate controller: " + className);
        }
    }

    private static void walk(File dir, List<File> out) {
        File[] arr = dir.listFiles();
        if (arr == null) return;
        for (File f : arr) {
            if (f.isDirectory()) walk(f, out);
            else out.add(f);
        }
    }
}
