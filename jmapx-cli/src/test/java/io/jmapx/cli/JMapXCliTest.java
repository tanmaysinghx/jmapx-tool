package io.jmapx.cli;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;

class JMapXCliTest {

    @Test
    @DisplayName("Displays CLI help usage banner")
    void testCliHelp() {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        CommandLine cmd = new CommandLine(new JMapXCli());
        cmd.setOut(pw);
        cmd.setErr(pw);
        int exitCode = cmd.execute("--help");

        assertThat(exitCode).isEqualTo(0);
        String output = sw.toString();
        assertThat(output).contains("JMapX");
        assertThat(output).contains("analyze");
        assertThat(output).contains("classes");
        assertThat(output).contains("dependencies");
        assertThat(output).contains("inspect");
        assertThat(output).contains("export");
    }
}
