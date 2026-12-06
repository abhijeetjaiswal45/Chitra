package com.chitra.service;

import com.chitra.dto.SecurityAdvisoryDto;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;

@Service
public class PdfGeneratorService {
    private static final Logger log = LoggerFactory.getLogger(PdfGeneratorService.class);

    public String createAdvisoryPdf(SecurityAdvisoryDto data, String outputPath) throws Exception {
        File outputFile = new File(outputPath);
        if (outputFile.getParentFile() != null) {
            outputFile.getParentFile().mkdirs();
        }

        Document document = new Document(PageSize.LETTER, 40, 40, 40, 40);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            // Fonts
            Font govTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(15, 23, 42));
            Font govSubFont = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, new Color(100, 116, 139));
            Font mainTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(15, 23, 42));
            Font sectionHeadingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11.5f, new Color(30, 41, 59));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, new Color(51, 65, 85));
            Font boldBodyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, new Color(51, 65, 85));
            Font iocFont = FontFactory.getFont(FontFactory.COURIER, 9.0f, new Color(51, 65, 85));
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 8.0f, new Color(148, 163, 184));

            boolean isCritical = "critical".equalsIgnoreCase(data.getSeverity());
            Color severityColor = isCritical ? new Color(220, 38, 38) : new Color(217, 119, 6);
            Font severityFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, severityColor);

            // 1. Header Banner Box
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{65f, 35f});

            PdfPCell leftHeader = new PdfPCell();
            leftHeader.setBorder(Rectangle.NO_BORDER);
            Paragraph govTitle = new Paragraph("NATIONAL CYBERSECURITY ADVISORY", govTitleFont);
            Paragraph govSub = new Paragraph("GOVERNMENT OF INDIA // SOVEREIGN INTELLIGENCE RELEASE", govSubFont);
            leftHeader.addElement(govTitle);
            leftHeader.addElement(govSub);
            headerTable.addCell(leftHeader);

            PdfPCell rightHeader = new PdfPCell();
            rightHeader.setBorder(Rectangle.NO_BORDER);
            rightHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph sevPara = new Paragraph("SEVERITY: " + (data.getSeverity() != null ? data.getSeverity().toUpperCase() : "HIGH"), severityFont);
            sevPara.setAlignment(Element.ALIGN_RIGHT);
            Paragraph idPara = new Paragraph("ID: " + (data.getAdvisoryId() != null ? data.getAdvisoryId() : "CHITRA-ADV-2026-01"), govSubFont);
            idPara.setAlignment(Element.ALIGN_RIGHT);
            rightHeader.addElement(sevPara);
            rightHeader.addElement(idPara);
            headerTable.addCell(rightHeader);

            document.add(headerTable);

            // Separator line
            LineSeparator line = new LineSeparator(1.5f, 100, new Color(203, 213, 225), Element.ALIGN_CENTER, -2);
            document.add(new Chunk(line));
            document.add(new Paragraph(" "));

            // Main Advisory Title
            Paragraph titlePara = new Paragraph(data.getTitle() != null ? data.getTitle() : "Security Advisory", mainTitleFont);
            titlePara.setSpacingAfter(10f);
            document.add(titlePara);

            // Metadata Table
            PdfPTable metaTable = new PdfPTable(4);
            metaTable.setWidthPercentage(100);
            metaTable.setWidths(new float[]{18f, 32f, 18f, 32f});

            addMetaCell(metaTable, "Classification:", boldBodyFont, true);
            addMetaCell(metaTable, data.getClassificationTier() != null ? data.getClassificationTier() : "PUBLIC", bodyFont, false);
            addMetaCell(metaTable, "Date Published:", boldBodyFont, true);
            addMetaCell(metaTable, data.getPublishedDate() != null ? data.getPublishedDate() : "2026-09-17", bodyFont, false);

            document.add(metaTable);
            document.add(new Paragraph(" "));

            // Section 1: Threat & Vulnerability Overview
            document.add(new Paragraph("1. Threat & Vulnerability Overview", sectionHeadingFont));
            Paragraph threatPara = new Paragraph(data.getThreatOverview() != null ? data.getThreatOverview() : "Security assessment identified perimeter device vulnerabilities.", bodyFont);
            threatPara.setSpacingAfter(8f);
            document.add(threatPara);

            // Section 2: Target & Affected Systems
            document.add(new Paragraph("2. Target & Affected Systems", sectionHeadingFont));
            if (data.getAffectedSystems() != null && !data.getAffectedSystems().isEmpty()) {
                for (String sys : data.getAffectedSystems()) {
                    document.add(new Paragraph("•   " + sys, bodyFont));
                }
            } else {
                document.add(new Paragraph("•   Perimeter network devices and firmware gateways", bodyFont));
            }
            document.add(new Paragraph(" "));

            // Section 3: Indicators of Compromise (IoC)
            document.add(new Paragraph("3. Verified Indicators of Compromise (IoC)", sectionHeadingFont));
            if (data.getIndicatorsOfCompromise() != null && !data.getIndicatorsOfCompromise().isEmpty()) {
                for (String ioc : data.getIndicatorsOfCompromise()) {
                    document.add(new Paragraph("•   " + ioc, iocFont));
                }
            } else {
                document.add(new Paragraph("•   Anomalous outbound telemetry observed on standard control ports", iocFont));
            }
            document.add(new Paragraph(" "));

            // Section 4: Statutory Remediation & Immediate Action Checklist
            document.add(new Paragraph("4. Statutory Remediation & Immediate Action Checklist", sectionHeadingFont));
            if (data.getMitigationSteps() != null && !data.getMitigationSteps().isEmpty()) {
                int stepIdx = 1;
                for (String step : data.getMitigationSteps()) {
                    Paragraph stepPara = new Paragraph();
                    stepPara.add(new Chunk("[" + stepIdx + "] ", boldBodyFont));
                    stepPara.add(new Chunk(step, bodyFont));
                    document.add(stepPara);
                    stepIdx++;
                }
            } else {
                document.add(new Paragraph("[1] Apply vendor firmware and security updates immediately.", bodyFont));
            }
            document.add(new Paragraph(" "));

            // Footer
            LineSeparator footerLine = new LineSeparator(0.5f, 100, new Color(226, 232, 240), Element.ALIGN_CENTER, -2);
            document.add(new Chunk(footerLine));
            String tier = data.getClassificationTier() != null ? data.getClassificationTier().toUpperCase() : "PUBLIC";
            Paragraph footerPara = new Paragraph(
                    "NITROUS ENGINE SOVEREIGN GENERATION // SECURITY DIRECTIVE // STRICT CLASSIFICATION: " + tier,
                    footerFont
            );
            footerPara.setAlignment(Element.ALIGN_CENTER);
            footerPara.setSpacingBefore(6f);
            document.add(footerPara);

            document.close();
        }

        log.info("Successfully generated PDF advisory at {}", outputPath);
        return outputPath;
    }

    private void addMetaCell(PdfPTable table, String text, Font font, boolean isHeader) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(248, 250, 252));
        cell.setBorderColor(new Color(226, 232, 240));
        cell.setPadding(6f);
        table.addCell(cell);
    }
}
