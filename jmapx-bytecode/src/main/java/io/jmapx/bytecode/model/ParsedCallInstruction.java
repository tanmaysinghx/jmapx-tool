package io.jmapx.bytecode.model;

import io.jmapx.api.graph.CallType;

public record ParsedCallInstruction(
        String targetOwner,
        String targetName,
        String targetDescriptor,
        CallType callType,
        boolean isInterfaceCall
) {}
