/*
 * Copyright 2024-2026 Embabel Pty Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.embabel.example.loom;

import com.embabel.agent.api.common.Ai;
import com.embabel.agent.api.tool.Tool;
import com.embabel.agent.spi.support.springai.SpringAiMcpToolFactory;
import com.embabel.agent.tools.mcp.McpToolFactory;
import com.embabel.common.ai.model.LlmOptions;
import com.embabel.example.common.Effort;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

/**
 * Looks up saved team decisions through the remote {@code loom_search} MCP tool.
 * {@link #search} calls the tool directly; {@link #ask} hands it to the LLM.
 */
@Component
@Profile("loom")
public class LoomDecisions {

    static final String SEARCH_TOOL = "loom_search";

    private final Ai ai;
    private final McpToolFactory mcpToolFactory;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public LoomDecisions(Ai ai, List<McpSyncClient> mcpSyncClients) {
        this.ai = ai;
        this.mcpToolFactory = new SpringAiMcpToolFactory(mcpSyncClients);
    }

    public String search(String query) {
        Tool searchDecisions = mcpToolFactory.requiredToolByName(SEARCH_TOOL);
        var result = searchDecisions.call(jsonMapper.writeValueAsString(Map.of("query", query)));
        if (result instanceof Tool.Result.Text text) {
            return text.getContent();
        }
        return result.toString();
    }

    public String ask(String question) {
        return ai
                .withLlm(LlmOptions.withDefaultLlm().withThinking(Effort.LOW))
                .withTool(mcpToolFactory.requiredToolByName(SEARCH_TOOL))
                .generateText("""
                        Answer the question below from the team decisions saved in Loom.
                        Use the %s tool to find them and say which decisions you relied on.
                        If the search finds nothing relevant, say so instead of guessing.
                        Question: %s
                        """.formatted(SEARCH_TOOL, question));
    }
}
