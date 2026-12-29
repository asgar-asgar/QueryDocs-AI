# QueryDocs-AI

A Spring Boot REST API that lets you upload a PDF and ask questions about it in plain English.

It finds the parts of the PDF that are closest to your question and asks an AI model to answer using only those parts. This method is known as Retrieval-Augmented Generation (RAG).

## Features

- Upload a PDF through a REST API
- Checks the file name and file header before reading it
- Rejects empty files, PDFs with no readable text, and PDFs over 100 pages
- Splits text into small chunks and turns each chunk into an embedding (a list of numbers that captures meaning)
- Saves embeddings to a local JSON file, so they remain after a restart
- Answers questions using the most relevant chunks

## Tech Stack

| Part | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0, Spring AI 2.1.0 |
| Answer model | `openai/gpt-oss-120b` on Groq |
| Embedding model | Google `gemini-embedding-001` (768 dimensions) |
| Vector store | Spring AI `SimpleVectorStore` (saved to a file) |
| Build tool | Maven |

## How It Works

**Upload**

`PDF → check file → read text → split into chunks (300 tokens) → create embeddings → save`

**Question**

`Question → create embedding → find up to 6 matching chunks (similarity 0.5 or higher) → send to model → answer`

## Getting Started

### Requirements

- JDK 21
- A [Groq API key](https://console.groq.com/keys)
- A [Gemini API key](https://aistudio.google.com/apikey)

### 1. Clone the project

```bash
git clone https://github.com/asgar-asgar/QueryDocs-AI.git
cd QueryDocs-AI
```

### 2. Set your API keys

Linux or macOS:

```bash
export GROQ_API_KEY=your_groq_key
export GEMINI_API_KEY=your_gemini_key
```

Windows PowerShell:

```powershell
$env:GROQ_API_KEY="your_groq_key"
$env:GEMINI_API_KEY="your_gemini_key"
```

### 3. Run the app

Linux or macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The app starts at `http://localhost:8080`.

## API

### Upload a PDF

`POST /pdfUpload` (form field: `file`)

```bash
curl -F "file=@notes.pdf" http://localhost:8080/pdfUpload
```

Example response:

```json
{
  "message": "Suceesfully PDF uploaded!",
  "fileName": "notes.pdf",
  "pages": 12,
  "chunks": 34
}
```

### Ask a question

`GET /question?query=...`

```bash
curl -G http://localhost:8080/question --data-urlencode "query=What is the main topic?"
```

Example response:

```json
{
  "query": "What is the main topic?",
  "answer": "The document is mainly about ...",
  "chunk": 6
}
```

`chunk` is the number of text chunks used to answer.

### Errors

```json
{ "error": "Please upload valid PDF file!" }
```

| Status | When |
|---|---|
| 400 | Invalid PDF, no readable text, over 100 pages, blank question, or question over 2000 characters |
| 500 | Any other failure, currently including files over 20 MB |

## Project Structure

```
src/main/java/com/AI/PDFIntrection
├── Config       # Vector store setup
├── Controller   # API endpoints
├── DTO          # Response formats
├── Exception    # Error handling
└── Service      # PDF processing and question answering
```

## Known Limitations

- All uploaded PDFs share one store, so an answer can mix content from different files
- Uploading the same PDF twice stores its chunks twice
- No login or user separation
- Scanned (image-only) PDFs are not supported
- The file-based store is meant for learning and small demos, not production
- Simultaneous uploads are not handled safely

## Planned Improvements

- Search within a selected document
- Prevent duplicate uploads
- Show source page numbers with answers
- Move to a database-backed vector store such as PGvector
- Add tests for upload and question handling
