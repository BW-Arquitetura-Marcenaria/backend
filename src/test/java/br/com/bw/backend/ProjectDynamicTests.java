package br.com.bw.backend;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ProjectDynamicTests {

    @TestFactory
    Stream<DynamicTest> loadAllProjectClasses() {
        File src = new File(System.getProperty("user.dir"), "src/main/java/br/com/bw/backend");
        List<DynamicTest> tests = new ArrayList<>();
        if (!src.exists()) return tests.stream();

        List<File> files = new ArrayList<>();
        walk(src, files);
        for (File f : files) {
            if (!f.getName().endsWith(".java")) continue;
            String rel = src.toPath().relativize(f.toPath()).toString();
            if (rel.contains("/" + "test")) continue;
            String className = "br.com.bw.backend." + rel.replace(File.separatorChar, '.').replaceAll("\\.java$", "");
            if (className.contains("$")) continue; // skip inner classes

            tests.add(DynamicTest.dynamicTest("load:" + className, () -> {
                Class<?> c = Class.forName(className);
                assertNotNull(c);
            }));
        }

        return tests.stream();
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
