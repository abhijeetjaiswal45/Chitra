package com.chitra.service;

import com.chitra.dto.PresentationDeckDto;
import com.chitra.dto.SlideContentDto;
import org.apache.poi.sl.usermodel.ShapeType;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.xslf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.FileOutputStream;

@Service
public class PptxGeneratorService {
    private static final Logger log = LoggerFactory.getLogger(PptxGeneratorService.class);

    // 16:9 standard dimensions in points: 13.333 inches * 72 = 960, 7.5 inches * 72 = 540
    private static final int SLIDE_WIDTH = 960;
    private static final int SLIDE_HEIGHT = 540;

    public String createDeck(PresentationDeckDto data, String outputPath) throws Exception {
        File outputFile = new File(outputPath);
        if (outputFile.getParentFile() != null) {
            outputFile.getParentFile().mkdirs();
        }

        try (XMLSlideShow ppt = new XMLSlideShow()) {
            ppt.setPageSize(new Dimension(SLIDE_WIDTH, SLIDE_HEIGHT));

            // 1. Cover / Title Slide
            createCoverSlide(ppt, data);

            // 2. Content Slides
            if (data.getSlides() != null) {
                for (SlideContentDto slideData : data.getSlides()) {
                    createContentSlide(ppt, data, slideData);
                }
            }

            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                ppt.write(out);
            }
        }

        log.info("Successfully generated PowerPoint presentation at {}", outputPath);
        return outputPath;
    }

    private void createCoverSlide(XMLSlideShow ppt, PresentationDeckDto data) {
        XSLFSlide slide = ppt.createSlide();

        // Background Accent Card (Rounded rectangle)
        // Inches(0.8) -> 57.6, Inches(11.733) -> 844.8, Inches(5.9) -> 424.8
        XSLFAutoShape bgCard = slide.createAutoShape();
        bgCard.setShapeType(ShapeType.ROUND_RECT);
        bgCard.setAnchor(new Rectangle2D.Double(57, 57, 846, 426));
        bgCard.setFillColor(new Color(248, 250, 252)); // Slate 50
        bgCard.setLineColor(new Color(226, 232, 240)); // Slate 200

        // Classification Banner
        XSLFTextBox clsBox = slide.createTextBox();
        clsBox.setAnchor(new Rectangle2D.Double(86, 86, 785, 28));
        XSLFTextParagraph clsPara = clsBox.addNewTextParagraph();
        XSLFTextRun clsRun = clsPara.addNewTextRun();
        String tier = data.getClassificationTier() != null ? data.getClassificationTier().toUpperCase() : "PUBLIC";
        clsRun.setText("SOVEREIGN CLASSIFICATION // " + tier);
        clsRun.setFontSize(11.0);
        clsRun.setBold(true);
        if (tier.contains("RESTRICTED")) {
            clsRun.setFontColor(new Color(185, 28, 28));
        } else {
            clsRun.setFontColor(new Color(30, 64, 175));
        }

        // Deck Title
        XSLFTextBox titleBox = slide.createTextBox();
        titleBox.setAnchor(new Rectangle2D.Double(86, 130, 785, 160));
        XSLFTextParagraph titlePara = titleBox.addNewTextParagraph();
        XSLFTextRun titleRun = titlePara.addNewTextRun();
        titleRun.setText(data.getDeckTitle() != null ? data.getDeckTitle() : "Intelligence Briefing Deck");
        titleRun.setFontSize(36.0);
        titleRun.setBold(true);
        titleRun.setFontColor(new Color(15, 23, 42)); // Slate 900

        // Subtitle / Audience metadata
        XSLFTextParagraph subPara = titleBox.addNewTextParagraph();
        subPara.setSpaceBefore(12.0);
        XSLFTextRun subRun = subPara.addNewTextRun();
        String audience = data.getTargetAudience() != null ? data.getTargetAudience() : "Common Public";
        subRun.setText("Target Audience: " + audience + "  |  Engine: NITROUS sovereign GenAI (Spring Boot)");
        subRun.setFontSize(15.0);
        subRun.setFontColor(new Color(100, 116, 139)); // Slate 500

        // Summary Takeaway Box
        if (data.getSummaryTakeaway() != null && !data.getSummaryTakeaway().trim().isEmpty()) {
            XSLFTextBox sumBox = slide.createTextBox();
            sumBox.setAnchor(new Rectangle2D.Double(86, 310, 785, 120));
            XSLFTextParagraph sumPara = sumBox.addNewTextParagraph();
            XSLFTextRun sumRun = sumPara.addNewTextRun();
            sumRun.setText("Executive Takeaway: " + data.getSummaryTakeaway());
            sumRun.setFontSize(14.0);
            sumRun.setFontColor(new Color(51, 65, 85)); // Slate 700
        }
    }

    private void createContentSlide(XMLSlideShow ppt, PresentationDeckDto data, SlideContentDto slideData) {
        XSLFSlide slide = ppt.createSlide();

        // Slide Card Container (Rounded Rectangle)
        // Inches(0.6)=43, Inches(0.5)=36, Inches(12.133)=874, Inches(6.5)=468
        XSLFAutoShape card = slide.createAutoShape();
        card.setShapeType(ShapeType.ROUND_RECT);
        card.setAnchor(new Rectangle2D.Double(43, 36, 874, 468));
        card.setFillColor(Color.WHITE);
        card.setLineColor(new Color(226, 232, 240));

        // Header Category Chip
        if (slideData.getHeader() != null && !slideData.getHeader().trim().isEmpty()) {
            XSLFAutoShape chip = slide.createAutoShape();
            chip.setShapeType(ShapeType.ROUND_RECT);
            chip.setAnchor(new Rectangle2D.Double(72, 58, 200, 25));
            chip.setFillColor(new Color(238, 242, 255)); // Indigo 50
            chip.setLineColor(new Color(199, 210, 254)); // Indigo 200
            XSLFTextParagraph chipPara = chip.addNewTextParagraph();
            XSLFTextRun chipRun = chipPara.addNewTextRun();
            chipRun.setText(slideData.getHeader().toUpperCase());
            chipRun.setFontSize(9.5);
            chipRun.setBold(true);
            chipRun.setFontColor(new Color(79, 70, 229)); // Indigo 600
        }

        // Slide Title Header
        XSLFTextBox titleBox = slide.createTextBox();
        titleBox.setAnchor(new Rectangle2D.Double(72, 86, 814, 58));
        XSLFTextParagraph tp = titleBox.addNewTextParagraph();
        XSLFTextRun tr = tp.addNewTextRun();
        tr.setText(slideData.getTitle() != null ? slideData.getTitle() : "Overview");
        tr.setFontSize(24.0);
        tr.setBold(true);
        tr.setFontColor(new Color(30, 41, 59)); // Slate 800

        // Bullet points area (Left column)
        boolean hasMetric = slideData.getKeyMetric() != null && !slideData.getKeyMetric().trim().isEmpty();
        double contentWidth = hasMetric ? 547 : 814;

        XSLFTextBox contentBox = slide.createTextBox();
        contentBox.setAnchor(new Rectangle2D.Double(72, 150, contentWidth, 300));
        
        if (slideData.getBulletPoints() != null && !slideData.getBulletPoints().isEmpty()) {
            for (String point : slideData.getBulletPoints()) {
                XSLFTextParagraph bp = contentBox.addNewTextParagraph();
                bp.setSpaceAfter(10.0);
                XSLFTextRun br = bp.addNewTextRun();
                br.setText("▸  " + point);
                br.setFontSize(15.0);
                br.setFontColor(new Color(51, 65, 85));
            }
        }

        // Metric Highlight Card (Right column)
        if (hasMetric) {
            XSLFAutoShape mcard = slide.createAutoShape();
            mcard.setShapeType(ShapeType.ROUND_RECT);
            mcard.setAnchor(new Rectangle2D.Double(648, 158, 238, 252));
            mcard.setFillColor(new Color(241, 245, 249)); // Slate 100
            mcard.setLineColor(new Color(203, 213, 225)); // Slate 300

            XSLFTextBox mbox = slide.createTextBox();
            mbox.setAnchor(new Rectangle2D.Double(655, 180, 224, 200));

            XSLFTextParagraph mp = mbox.addNewTextParagraph();
            mp.setTextAlign(TextParagraph.TextAlign.CENTER);
            XSLFTextRun mr = mp.addNewTextRun();
            mr.setText(slideData.getKeyMetric());
            mr.setFontSize(36.0);
            mr.setBold(true);
            mr.setFontColor(new Color(37, 99, 235)); // Accent Blue

            XSLFTextParagraph lp = mbox.addNewTextParagraph();
            lp.setTextAlign(TextParagraph.TextAlign.CENTER);
            lp.setSpaceBefore(8.0);
            XSLFTextRun lr = lp.addNewTextRun();
            lr.setText(slideData.getMetricLabel() != null ? slideData.getMetricLabel() : "Key Indicator");
            lr.setFontSize(13.0);
            lr.setFontColor(new Color(100, 116, 139));
        }

        // Footer Clearance Strip
        XSLFTextBox footerBox = slide.createTextBox();
        footerBox.setAnchor(new Rectangle2D.Double(72, 468, 814, 28));
        XSLFTextParagraph fp = footerBox.addNewTextParagraph();
        XSLFTextRun fr = fp.addNewTextRun();
        String tier = data.getClassificationTier() != null ? data.getClassificationTier().toUpperCase() : "PUBLIC";
        fr.setText(tier + " // NITROUS ENGINE // SOVEREIGN GENERATION (SPRING BOOT)");
        fr.setFontSize(9.5);
        fr.setFontColor(new Color(148, 163, 184));

        // Speaker notes
        if (slideData.getSpeakerNotes() != null && !slideData.getSpeakerNotes().trim().isEmpty()) {
            try {
                XSLFNotes notesSlide = ppt.getNotesSlide(slide);
                for (XSLFShape s : notesSlide.getShapes()) {
                    if (s instanceof XSLFTextShape ts) {
                        ts.setText(slideData.getSpeakerNotes());
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }
}
