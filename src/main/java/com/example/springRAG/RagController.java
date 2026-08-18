package com.example.springRAG;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RagController {

    private final ChatClient chatClient;

    public RagController(
            ChatClient.Builder chatClientBuilder,
            VectorStore vectorStore) {

        QuestionAnswerAdvisor ragAdvisor =
                QuestionAnswerAdvisor
                        .builder(vectorStore)
                        .searchRequest(
                                SearchRequest.builder()
                                        .topK(3)
                                        .similarityThreshold(0.5)
                                        .build()
                        )
                        .build();

        this.chatClient =
                chatClientBuilder
                        .defaultAdvisors(ragAdvisor)
                        .build();
    }

    @GetMapping("/ask")
    public String ask(
            @RequestParam String question) {

        return chatClient
                .prompt()

                .system("""
                        You are a company HR assistant.

                        Answer the question using ONLY
                        the company policy.

                        Do not invent information.

                        If the answer is not available
                        in the company policy, respond:

                        "I don't know based on the
                        company policy."

                        Keep the answer short and clear.
                        """)

                .user(question)

                .call()

                .content();
    }
}

