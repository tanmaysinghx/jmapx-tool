package io.jmapx.bytecode.asm;

import io.jmapx.bytecode.model.ParsedAnnotation;
import io.jmapx.bytecode.model.ParsedClass;
import io.jmapx.bytecode.model.ParsedField;
import io.jmapx.bytecode.model.ParsedMethod;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AsmClassVisitor extends ClassVisitor {

    private final String originArchive;
    private String className;
    private String internalName;
    private String packageName;
    private int accessFlags;
    private int classVersion;
    private String superClass;
    private final List<String> interfaces = new ArrayList<>();
    private final List<AsmMethodVisitor> methodVisitors = new ArrayList<>();
    private final List<ParsedField> fields = new ArrayList<>();
    private final List<ParsedAnnotation> annotations = new ArrayList<>();
    private String sourceFile;

    public AsmClassVisitor(String originArchive) {
        super(Opcodes.ASM9);
        this.originArchive = originArchive == null ? "" : originArchive;
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        this.classVersion = version;
        this.accessFlags = access;
        this.internalName = name;
        this.className = internalToDotNotation(name);
        this.packageName = extractPackageName(this.className);
        this.superClass = superName != null ? internalToDotNotation(superName) : null;
        if (interfaces != null) {
            Arrays.stream(interfaces)
                    .map(AsmClassVisitor::internalToDotNotation)
                    .forEach(this.interfaces::add);
        }
    }

    @Override
    public void visitSource(String source, String debug) {
        this.sourceFile = source;
    }

    @Override
    public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
        Map<String, Object> values = new HashMap<>();
        String className = descriptorToClassName(descriptor);
        annotations.add(new ParsedAnnotation(descriptor, className, values));
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override
            public void visit(String attrName, Object value) {
                values.put(attrName, value);
            }
        };
    }

    @Override
    public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
        List<ParsedAnnotation> fieldAnnotations = new ArrayList<>();
        fields.add(new ParsedField(name, descriptor, access, fieldAnnotations));
        return new FieldVisitor(Opcodes.ASM9) {
            @Override
            public AnnotationVisitor visitAnnotation(String annDesc, boolean visible) {
                Map<String, Object> values = new HashMap<>();
                fieldAnnotations.add(new ParsedAnnotation(annDesc, descriptorToClassName(annDesc), values));
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override
                    public void visit(String attrName, Object val) {
                        values.put(attrName, val);
                    }
                };
            }
        };
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        AsmMethodVisitor mv = new AsmMethodVisitor(name, descriptor, access);
        methodVisitors.add(mv);
        return mv;
    }

    public ParsedClass toParsedClass() {
        List<ParsedMethod> methods = methodVisitors.stream()
                .map(AsmMethodVisitor::toParsedMethod)
                .toList();

        return new ParsedClass(
                className,
                internalName,
                packageName,
                accessFlags,
                classVersion,
                Optional.ofNullable(superClass),
                interfaces,
                methods,
                fields,
                annotations,
                Optional.ofNullable(sourceFile),
                originArchive
        );
    }

    private static String internalToDotNotation(String internalName) {
        if (internalName == null) return "";
        return internalName.replace('/', '.');
    }

    private static String extractPackageName(String className) {
        int lastDot = className.lastIndexOf('.');
        return lastDot > 0 ? className.substring(0, lastDot) : "";
    }

    private static String descriptorToClassName(String descriptor) {
        if (descriptor == null) return "";
        if (descriptor.startsWith("L") && descriptor.endsWith(";")) {
            return descriptor.substring(1, descriptor.length() - 1).replace('/', '.');
        }
        return descriptor;
    }
}
