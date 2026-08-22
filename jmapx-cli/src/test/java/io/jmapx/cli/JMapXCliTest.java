package io.jmapx.cli;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;

class JMapXCliTest {

    @Test
    @DisplayName("Displays CLI help usage banner")
    void testCliHelp() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);

        CommandLine cmd = new CommandLine(new JMapXCli());
        cmd.setOut(ps);
        int exitCode = cmd.execute("--help");

        assertThat(exitCode).isEqualTo(0);
        assertThat(baos.toString()).contains("JMapX - Java Application Intelligence SDK");
        assertThat(baos.toString()).contains("analyze");
        assertThat(baos.toString()).contains("classes");
        assertThat(baos.toString()).contains("dependencies");
        assertThat(baos.toString()).contains("inspect");
        assertThat(baos.toString()).contains("export");
    }
}
