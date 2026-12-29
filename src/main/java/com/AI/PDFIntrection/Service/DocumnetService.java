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
    private final SimpleVectorStore vectorStore;
    public DocumnetService(SimpleVectorStore simpleVectorStore){this.vectorStore=simpleVectorStore;}

    public DocumentResponseFormat uploadPdf(MultipartFile file) throws IOException {
        //Validate uploaded file
        if(file == null ||file.isEmpty()) throw new IllegalArgumentException("Please Upload Pdf With Content!");
        String fileName = file.getOriginalFilename();
        if(fileName == null || !fileName.toLowerCase().endsWith(".pdf")) throw new IllegalArgumentException("Please upload valid PDF file!");


        //Checking file .pdf
        if(!isValidPDF(file.getBytes())) throw new IllegalArgumentException("Invalid PDF content. Please upload a valid PDF!");

        //Convert pdf into spring resources
        ByteArrayResource resource = new ByteArrayResource(file.getBytes());

        // Read PDF file
        List<Document> pages;
        try
        {
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            pages = pdfReader.read();

        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to read PDF. File may be corrupted or password-protected.");
        }

        if(pages.size() > 100) throw new IllegalArgumentException("We can't process more than 100 pages!");

        //check is there any content in pages
        boolean hasText = pages.stream()
                .anyMatch(page -> page.getText() != null
                && !page.getText().isBlank());

        if(!hasText) throw new IllegalArgumentException("PDF contains no extractable text!");



        //Create a unique ID for the document
        String docId;
        try {
            var sha = java.security.MessageDigest.getInstance("SHA-256");
            docId = java.util.HexFormat.of().formatHex(sha.digest(file.getBytes()));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }



        // Store data in custom data type
        List<Document> documents = new ArrayList<>();

        for (Document page : pages)
        {
            Map<String, Object> metadata = new HashMap<>(page.getMetadata());
            metadata.put("source", fileName);

            Document document = new Document(page.getText(), metadata);
            documents.add(document);
        }

        //Split Doucumet into smaller chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(300).build();

        List<Document> chunks = splitter.split(documents);


        // Checking chunks
        if (chunks.isEmpty()) {
            throw new IllegalArgumentException(
                    "No readable content found in PDF!"
            );
        }

        //
        List<Document> tagged = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            Map<String, Object> meta = new HashMap<>(chunks.get(i).getMetadata());
            meta.put("docId", docId);
            // Same ID on re-upload, so it overwrites instead of duplicating
            tagged.add(new Document(docId + "-" + i, chunks.get(i).getText(), meta));
        }
        vectorStore.add(tagged);

        // Save vectors permanently
        File directory = new File("data");
        if (!directory.exists()) {
            directory.mkdirs();
        }
        vectorStore.save(new File(directory, "vector-store.json"));


        return new DocumentResponseFormat(
                "Suceesfully PDF uploaded!",
                docId,
                fileName,
                pages.size(),
                chunks.size()
        );
    }



    // Method for checking .pdf file extension
    private boolean isValidPDF(byte[] content)
    {
        if(content==null || content.length<5) return false;

        String header = new String(
                content,
                0,
                5,
                java.nio.charset.StandardCharsets.US_ASCII
        );
        return header.equals("%PDF-");
    }


}
