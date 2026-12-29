package com.AI.PDFIntrection.Service;

import com.AI.PDFIntrection.DTO.QueryResponseFormat;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QueryProcessongService {
    VectorStore vectorStore;
    ChatClient chatClient;

    public QueryProcessongService(VectorStore vectorStore, ChatClient.Builder chatClient)
    {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient.build();
    }


    public QueryResponseFormat queryProcess(String query, String docId)
    {
        if (query == null || query.isBlank())
        {
            throw new IllegalArgumentException("Write a Query!");
        }

        // Checking Document is id wheater it is alread existed or not
        if (docId == null || !docId.matches("[a-f0-9]{64}"))
            throw new IllegalArgumentException("Invalid document ID!");

        if (query.length() > 2000) throw new IllegalArgumentException("Question cannot exceed 2000 characters!");


        var filter = new org.springframework.ai.vectorstore.filter.FilterExpressionBuilder()
                .eq("docId", docId).build();

        //Generating SerachRequest obj to pass in SimilaritySearch for efficient vector Comparison
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(6)
                .similarityThreshold(0.5)
                .filterExpression(filter)
                .build();





        List<Document> documents = vectorStore.similaritySearch(request);

        if (documents == null || documents.isEmpty())
        {
            return new QueryResponseFormat(
                    query,
                    "No relevant information found in the uploaded document.",
                    0
            );
        }

        //converting given vector resonse into String form
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        String prompt = """
            You are a document-based question-answering assistant.

            Answer the user's question using ONLY the provided context.

            RULES:
            1. Understand exactly what the user is asking.
            2. Answer only the specific question.
            3. Do not include unrelated information.
            4. Do not invent information.
            5. If information is unavailable, say so.
            6. Keep the answer concise and clear.

            CONTEXT:
            %s

            USER QUESTION:
            %s

            Provide the direct answer:
            """.formatted(context, query);


        // Passing prompt and generated vector inforation to LLM for response
        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return new QueryResponseFormat(query, answer, documents.size());
    }


}
