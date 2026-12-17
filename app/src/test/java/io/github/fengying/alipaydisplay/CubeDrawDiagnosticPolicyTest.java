package io.github.fengying.alipaydisplay;

import static org.junit.Assert.*;

import org.junit.Test;

public class CubeDrawDiagnosticPolicyTest {
    @Test
    public void onlyKnownStagesAreAccepted() {
        for (String stage : new String[] {"flush", "bind", "update", "existing"})
            assertTrue(CubeDrawDiagnostics.Policy.stage(stage));
        assertFalse(CubeDrawDiagnostics.Policy.stage("submit arbitrary"));
    }

    @Test
    public void everyReal57CommandCanvasFitsAndTruncationReasonsAreSeparate() {
        for (int count : new int[] {0, 1, 32, 57, 96}) {
            assertFalse(CubeDrawDiagnostics.Policy.commandTruncated(count));
            assertFalse(CubeDrawDiagnostics.Policy.budgetTruncated(count, count));
            assertTrue(CubeDrawDiagnostics.Policy.complete(count, count));
        }
        assertTrue(CubeDrawDiagnostics.Policy.commandTruncated(97));
        assertFalse(CubeDrawDiagnostics.Policy.budgetTruncated(97, 96));
        assertFalse(CubeDrawDiagnostics.Policy.complete(97, 96));
        assertFalse(CubeDrawDiagnostics.Policy.commandTruncated(57));
        assertTrue(CubeDrawDiagnostics.Policy.budgetTruncated(57, 32));
        assertFalse(CubeDrawDiagnostics.Policy.complete(57, 32));
    }

    @Test
    public void nodeHashesAreBoundedAndNeverReturnHostText() {
        String raw = "private-node-identifier";
        String hash = CubeDrawDiagnostics.Policy.hash(raw);
        assertTrue(hash.matches("[0-9a-f]{64}"));
        assertFalse(hash.contains(raw));
        assertEquals(hash, CubeDrawDiagnostics.Policy.hash(raw));
        assertEquals("unavailable", CubeDrawDiagnostics.Policy.hash(null));
        assertEquals("unavailable", CubeDrawDiagnostics.Policy.hash("x".repeat(257)));
    }

    @Test
    public void unrecognizedRolesCannotLeakDescriptions() {
        for (String privateText :
                new String[] {
                    "余额宝",
                    "余额 客户名称",
                    "基金1234.56",
                    "1234.56",
                    "余额1.00 收益2.00",
                    "https://example.invalid/private?account=one",
                    "任意账户信息",
                    "arbitrary；余额"
                }) {
            assertEquals("other", CubeDrawDiagnostics.Policy.role(privateText));
        }
    }
}
