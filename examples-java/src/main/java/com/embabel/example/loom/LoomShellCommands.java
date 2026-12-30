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

import org.springframework.context.annotation.Profile;
import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;
import org.springframework.stereotype.Component;

@Component
@Profile("loom")
public record LoomShellCommands(LoomDecisions loomDecisions) {

    @Command(name = "loom-search", description = "Search saved team decisions in Loom")
    public String search(
            @Option(longName = "query", description = "what to search for", required = true) String query
    ) {
        return loomDecisions.search(query);
    }

    @Command(name = "loom-ask", description = "Answer a question from saved team decisions in Loom")
    public String ask(
            @Option(longName = "question", description = "question to answer", required = true) String question
    ) {
        return loomDecisions.ask(question);
    }
}
