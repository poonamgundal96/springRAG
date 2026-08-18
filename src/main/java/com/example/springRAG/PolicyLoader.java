package com.example.springRAG;


import jakarta.annotation.PostConstruct;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PolicyLoader {

    private final VectorStore vectorStore;

    public PolicyLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadPolicy() {

        System.out.println("================================");
        System.out.println("STARTING PDF INGESTION");
        System.out.println("================================");

        try {

            // 1. Check PDF
            ClassPathResource resource =
                    new ClassPathResource(
                            "policy/company-policy.pdf"
                    );

            System.out.println(
                    "PDF exists: " + resource.exists()
            );

            System.out.println(
                    "PDF path: " + resource.getPath()
            );

            if (!resource.exists()) {
                throw new RuntimeException(
                        "company-policy.pdf was not found!"
                );
            }

            // 2. Read PDF
            System.out.println("Reading PDF...");

            PagePdfDocumentReader reader =
                    new PagePdfDocumentReader(resource);

            List<Document> documents =
                    reader.read();

            System.out.println(
                    "PDF documents/pages: "
                            + documents.size()
            );

            if (documents.isEmpty()) {
                throw new RuntimeException(
                        "PDF contains no readable text!"
                );
            }

            // 3. Split text
            System.out.println("Splitting documents...");

            TokenTextSplitter splitter =
                    TokenTextSplitter.builder()
                            .withChunkSize(500)
                            .withMinChunkSizeChars(100)
                            .build();

            List<Document> chunks =
                    splitter.apply(documents);

            System.out.println(
                    "Chunks: " + chunks.size()
            );

            // 4. Create embeddings
            System.out.println(
                    "Creating embeddings using Ollama..."
            );

            vectorStore.add(chunks);

            System.out.println(
                    "Embeddings created successfully."
            );

            System.out.println(
                    "Company policy loaded successfully."
            );

            System.out.println("================================");

        }
        catch (Exception e) {

            System.err.println(
                    "================================"
            );

            System.err.println(
                    "PDF INGESTION FAILED"
            );

            System.err.println(
                    "================================"
            );

            e.printStackTrace();

            throw new RuntimeException(
                    "Failed to load company policy PDF",
                    e
            );
        }
    }
}
