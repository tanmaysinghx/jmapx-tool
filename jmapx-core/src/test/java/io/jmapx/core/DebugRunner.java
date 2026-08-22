package io.jmapx.core;

import java.io.FileInputStream;
import org.objectweb.asm.ClassReader;

public class DebugRunner {
    public static void main(String[] args) {
        try (FileInputStream fis = new FileInputStream("test-apps/plain-java-app/target/classes/com/example/Customer.class")) {
            ClassReader reader = new ClassReader(fis);
            System.out.println("SUCCESS parsing class: " + reader.getClassName());
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
