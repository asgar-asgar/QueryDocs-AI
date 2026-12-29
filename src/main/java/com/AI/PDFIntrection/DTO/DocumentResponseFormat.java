package com.AI.PDFIntrection.DTO;

public record DocumentResponseFormat(String message, String docId, String fileName, int pages, int chunks) {
}
