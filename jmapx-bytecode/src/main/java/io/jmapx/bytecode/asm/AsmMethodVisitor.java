package io.jmapx.bytecode.asm;

import io.jmapx.api.graph.CallType;
import io.jmapx.bytecode.model.ParsedAnnotation;
import io.jmapx.bytecode.model.ParsedCallInstruction;
import io.jmapx.bytecode.model.ParsedMethod;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AsmMethodVisitor extends MethodVisitor {

    private final String name;
    private final String descriptor;
    private final int accessFlags;
    private final List<ParsedAnnotation> annotations = new ArrayList<>();
    private final List<ParsedCallInstruction> callInstructions = new ArrayList<>();

    public AsmMethodVisitor(String name, String descriptor, int accessFlags) {
        super(Opcodes.ASM9);
        this.name = name;
        this.descriptor = descriptor;
        this.accessFlags = accessFlags;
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
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
        CallType callType = switch (opcode) {
            case Opcodes.INVOKEVIRTUAL -> CallType.VIRTUAL;
            case Opcodes.INVOKEINTERFACE -> CallType.INTERFACE;
            case Opcodes.INVOKESTATIC -> CallType.STATIC;
            case Opcodes.INVOKESPECIAL -> CallType.SPECIAL;
            default -> CallType.VIRTUAL;
        };

        String cleanOwner = internalToDotNotation(owner);
        callInstructions.add(new ParsedCallInstruction(cleanOwner, name, descriptor, callType, isInterface));
    }

    @Override
    public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle, Object... bootstrapMethodArguments) {
        String owner = internalToDotNotation(bootstrapMethodHandle.getOwner());
        callInstructions.add(new ParsedCallInstruction(owner, name, descriptor, CallType.DYNAMIC, false));
    }

    public ParsedMethod toParsedMethod() {
        return new ParsedMethod(name, descriptor, accessFlags, annotations, callInstructions);
    }

    private static String internalToDotNotation(String internalName) {
        if (internalName == null) return "";
        if (internalName.startsWith("[")) {
            return internalName;
        }
        return internalName.replace('/', '.');
    }

    private static String descriptorToClassName(String descriptor) {
        if (descriptor == null) return "";
        if (descriptor.startsWith("L") && descriptor.endsWith(";")) {
            return descriptor.substring(1, descriptor.length() - 1).replace('/', '.');
        }
        return descriptor;
    }
}
