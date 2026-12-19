package com.AI.PDFIntrection.Controller;

import com.AI.PDFIntrection.DTO.DocumentResponseFormat;
import com.AI.PDFIntrection.Service.DocumnetService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

//This Class Act controller for PDF which is upload to generate Vector of PDF

@RestController
public class DocumentController {

    DocumnetService service;
    public DocumentController(DocumnetService service){this.service = service;}

    @PostMapping("pdfUpload")
    public DocumentResponseFormat uploadPdf(@RequestParam("file") MultipartFile file) throws IOException {
        return service.uploadPdf(file);
    }
}
