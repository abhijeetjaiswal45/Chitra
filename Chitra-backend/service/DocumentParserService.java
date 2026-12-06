package com.chitra.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentParserService {
    private static final Logger log = LoggerFactory.getLogger(DocumentParserService.class);

    public List<Map<String, Object>> extractTextFromFile(byte[] fileBytes, String filename) {
        String ext = "";
        if (filename != null && filename.contains(".")) {
            ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        }

        if ("pdf".equals(ext)) {
            return extractTextFromPdf(fileBytes);
        } else if ("docx".equals(ext) || "doc".equals(ext)) {
            return extractTextFromDocx(fileBytes);
        } else {
            String text = new String(fileBytes, StandardCharsets.UTF_8);
            List<Map<String, Object>> pages = new ArrayList<>();
            Map<String, Object> page = new HashMap<>();
            page.put("page_number", 1);
            page.put("content", text.trim());
            pages.add(page);
            return pages;
        }
    }

    public List<Map<String, Object>> extractTextFromPdf(byte[] pdfBytes) {
        List<Map<String, Object>> pagesData = new ArrayList<>();
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            int totalPages = document.getNumberOfPages();
            for (int i = 1; i <= totalPages; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String text = stripper.getText(document).trim();
                if (!text.isEmpty()) {
                    Map<String, Object> page = new HashMap<>();
                    page.put("page_number", i);
                    page.put("content", text);
                    pagesData.add(page);
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse PDF document: {}", e.getMessage(), e);
        }
        return pagesData;
    }

    public List<Map<String, Object>> extractTextFromDocx(byte[] docxBytes) {
        List<Map<String, Object>> pagesData = new ArrayList<>();
        try (ByteArrayInputStream bais = new ByteArrayInputStream(docxBytes);
             XWPFDocument doc = new XWPFDocument(bais)) {
            
            List<String> paragraphs = new ArrayList<>();
            for (XWPFParagraph p : doc.getParagraphs()) {
                String text = p.getText().trim();
                if (!text.isEmpty()) {
                    paragraphs.add(text);
                }
            }

            int chunkSize = 5;
            for (int i = 0; i < paragraphs.size(); i += chunkSize) {
                int end = Math.min(i + chunkSize, paragraphs.size());
                String chunk = String.join("\n\n", paragraphs.subList(i, end)).trim();
                if (!chunk.isEmpty()) {
                    Map<String, Object> page = new HashMap<>();
                    page.put("page_number", (i / chunkSize) + 1);
                    page.put("content", chunk);
                    pagesData.add(page);
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse DOCX document: {}", e.getMessage(), e);
        }
        return pagesData;
    }
}
