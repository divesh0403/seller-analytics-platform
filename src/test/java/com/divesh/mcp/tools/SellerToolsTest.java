package com.divesh.mcp.tools;

import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.McpTool;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Reproduces P0 bug #2: {@code getSellerDetails} has no {@link McpTool}
 * annotation, so it is never registered as an MCP tool and is unreachable.
 */
class SellerToolsTest {

    @Test
    void getSellerDetailsShouldBeExposedAsAnMcpTool() throws Exception {
        Method method = SellerTools.class.getMethod("getSellerDetails", String.class);

        assertNotNull(method.getAnnotation(McpTool.class),
                "getSellerDetails must be annotated with @McpTool to be registered");
    }
}
