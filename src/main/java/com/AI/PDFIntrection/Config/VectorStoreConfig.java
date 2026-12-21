
package com.AI.PDFIntrection.Config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

// This Class is Act as vector DB beacause we don't use PostgreDB so this Class will help to store data in vector form

@Configuration
public class VectorStoreConfig {

    private static final String STORE_PATH =
            "data/vector-store.json";

    @Bean
    public SimpleVectorStore vectorStore(@Qualifier("googleGenAiTextEmbedding") EmbeddingModel embeddingModel) {

        SimpleVectorStore store =
                SimpleVectorStore.builder(embeddingModel).build();

        File file = new File(STORE_PATH);

        // Load previously stored vectors
        if (file.exists() && file.length() > 0) {
            store.load(file);
            System.out.println("Previous vectors loaded!");
        } else {
            System.out.println("No valid vector store found. Starting fresh.");
        }


        return store;
    }
}
