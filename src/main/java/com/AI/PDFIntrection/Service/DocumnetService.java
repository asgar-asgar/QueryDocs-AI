package com.AI.PDFIntrection.Service;

import com.AI.PDFIntrection.DTO.DocumentResponseFormat;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

@Service
public class DocumnetService {
    SimpleVectorStore vectorStore;
    public DocumnetService(SimpleVectorStore simpleVectorStore){this.vectorStore=simpleVectorStore;}

    public DocumentResponseFormat uploadPdf(MultipartFile file) throws IOException {
        //Validate uploaded file
        String fileName = file.getOriginalFilename();
        if(file == null ||file.isEmpty()) throw new IllegalArgumentException("Please Upload Pdf With Content!");
        if(fileName == null || !fileName.toLowerCase().endsWith(".pdf")) throw new IllegalArgumentException("Please upload correct PDF file!");

        //Convert pdf into spring resources
        ByteArrayResource resource = new ByteArrayResource(file.getBytes());

        // Read PDF file
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
        List<Document> pages = pdfReader.read();

        if(pages.isEmpty()) throw new IllegalArgumentException("Can't read text in pdf!");

        // Store data in custom data type
        List<Document> documents = new ArrayList<>();

        for (Document page : pages)
        {
            Map<String, Object> metadata = new HashMap<>(page.getMetadata());
            metadata.put("source:", fileName);

            Document document = new Document(page.getText(), metadata);
            documents.add(document);
        }

        //Split Doucumet into smaller chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(300).build();

        List<Document> chunks = splitter.split(documents);

        vectorStore.add(chunks);


        // Save vectors permanently
        File directory = new File("data");
        if (!directory.exists()) {
            directory.mkdirs();
        }
        vectorStore.save(new File(directory, "vector-store.json"));


         return new DocumentResponseFormat(
                "Suceesfully PDF uploaded!",
                fileName,
                pages.size(),
                chunks.size()
        );
    }


}
