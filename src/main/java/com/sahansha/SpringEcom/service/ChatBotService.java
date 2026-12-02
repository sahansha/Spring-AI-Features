package com.sahansha.SpringEcom.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@Service
public class ChatBotService {

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private PgVectorStore pgVectorStore;

    @Autowired
    private ChatClient chatClient;

    public String getBotResponse(String userQuery) {

        try {
            String prompStringTemplate= Files.readString(
              resourceLoader.getResource("classpath:prompts/chatbot-rag-prompt.st")
                      .getFile()
                      .toPath()
            );

            String context=fetchSemanticContext(userQuery);

            PromptTemplate promptTemplate=new PromptTemplate(prompStringTemplate);
            Prompt prompt=promptTemplate.create(Map.of("context",context,"userQuery",userQuery));
            return chatClient.prompt(prompt).call().content();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String fetchSemanticContext(String userQuery) {
        List<Document> documents=pgVectorStore.similaritySearch(
          SearchRequest.builder()
                  .topK(5)
                  .query(userQuery)
                  .similarityThreshold(0.7f)
                  .build()
        );
        StringBuilder context=new StringBuilder();
        for(Document document:documents)
        {
            context.append(document.getFormattedContent()).append("\n");
        }
        return context.toString();
    }
}
