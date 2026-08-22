package io.jmapx.api;

import io.jmapx.api.graph.CallEdge;
import io.jmapx.api.graph.CallType;
import io.jmapx.api.graph.MethodReference;
import io.jmapx.api.graph.ResolutionConfidence;
import io.jmapx.api.model.ClassInfo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JMapXApiTest {

    @Test
    @DisplayName("ClassInfo record creates clean immutable state")
    void testClassInfoRecord() {
        ClassInfo classInfo = new ClassInfo(
                "com.example.CustomerService",
                "com.example",
                1,
                java.util.Optional.of("java.lang.Object"),
                List.of("com.example.CustomerInterface"),
                List.of(),
                List.of(),
                List.of(),
                java.util.Optional.of("CustomerService.java"),
                false,
                false,
                false
        );

        assertThat(classInfo.className()).isEqualTo("com.example.CustomerService");
        assertThat(classInfo.packageName()).isEqualTo("com.example");
        assertThat(classInfo.superClass()).contains("java.lang.Object");
        assertThat(classInfo.interfaces()).containsExactly("com.example.CustomerInterface");
    }

    @Test
    @DisplayName("CallEdge enforces immutable contracts")
    void testCallEdgeRecord() {
        MethodReference caller = new MethodReference("com.example.A", "foo", "()V");
        MethodReference callee = new MethodReference("com.example.B", "bar", "()V");

        CallEdge edge = new CallEdge(caller, callee, CallType.VIRTUAL, ResolutionConfidence.EXACT);

        assertThat(edge.caller().toCanonicalString()).isEqualTo("com.example.A.foo()V");
        assertThat(edge.callee().toCanonicalString()).isEqualTo("com.example.B.bar()V");
        assertThat(edge.callType()).isEqualTo(CallType.VIRTUAL);
        assertThat(edge.confidence()).isEqualTo(ResolutionConfidence.EXACT);
    }

    @Test
    @DisplayName("JMapX facade throws IllegalStateException if no provider is present")
    void testJMapXProviderMissing() {
        assertThatThrownBy(() -> JMapX.analyze(java.nio.file.Path.of("test.jar")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No JMapXProvider implementation found");
    }
}
