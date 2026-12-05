package br.com.bw.backend;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AllClassesExistTest {

    @Test
    void allClassesOnTargetAreLoadable() throws Exception {
        File target = new File(System.getProperty("user.dir"), "target/classes/br/com/bw/backend");
        List<String> notFound = new ArrayList<>();

        if (target.exists()) {
            List<File> classFiles = new ArrayList<>();
            walk(target, classFiles);
            for (File f : classFiles) {
                String rel = target.toPath().relativize(f.toPath()).toString();
                if (!rel.endsWith(".class")) continue;
                String className = "br.com.bw.backend." + rel.replace(File.separatorChar, '.').replaceAll("\\.class$", "");
                // skip inner classes
                if (className.contains("$")) continue;
                try {
                    Class.forName(className);
                } catch (Throwable t) {
                    notFound.add(className + ": " + t.getClass().getSimpleName() + " " + t.getMessage());
                }
            }
        }

        assertTrue(notFound.isEmpty(), () -> "Some classes failed to load: " + String.join(", ", notFound));
    }

    private static void walk(File dir, List<File> out) {
        for (File f : dir.listFiles()) {
            if (f.isDirectory()) walk(f, out);
            else out.add(f);
        }
    }
}
