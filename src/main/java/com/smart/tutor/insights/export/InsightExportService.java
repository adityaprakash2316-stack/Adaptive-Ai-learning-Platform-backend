package com.smart.tutor.insights.export;

import com.smart.tutor.insights.InsightsMetrics;
import com.smart.tutor.insights.PersonalizedLearningReport;
import com.smart.tutor.insights.TopicInsight;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class InsightExportService {

    private static final float MARGIN = 50f;
    private static final float LEADING = 16f;
    private static final float FONT_SIZE = 11f;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final InsightsMetrics metrics;

    public InsightExportService(InsightsMetrics metrics) {
        this.metrics = metrics;
    }

    public byte[] toPdf(PersonalizedLearningReport report) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            List<String> lines = buildLines(report);

            PDPageContentStream stream = new PDPageContentStream(document, page);
            float y = page.getMediaBox().getHeight() - MARGIN;
            float pageBottom = MARGIN;

            stream.beginText();
            stream.setFont(bold, 16f);
            stream.newLineAtOffset(MARGIN, y);
            stream.showText("Personalized Learning Report");
            stream.endText();
            y -= LEADING * 2;

            stream.setFont(font, FONT_SIZE);
            for (String line : lines) {
                if (y < pageBottom) {
                    stream.close();
                    PDPage nextPage = new PDPage();
                    document.addPage(nextPage);
                    page = nextPage;
                    stream = new PDPageContentStream(document, page);
                    stream.setFont(font, FONT_SIZE);
                    y = page.getMediaBox().getHeight() - MARGIN;
                }
                stream.beginText();
                stream.newLineAtOffset(MARGIN, y);
                stream.showText(sanitize(line));
                stream.endText();
                y -= LEADING;
            }
            stream.close();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            metrics.recordExport();
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to render insight report PDF", e);
        }
    }

    public byte[] toCsv(PersonalizedLearningReport report) {
        StringBuilder csv = new StringBuilder();
        csv.append("section,field,value\n");
        appendRow(csv, "summary", "insightId", report.insightId());
        appendRow(csv, "summary", "studentId", String.valueOf(report.studentId()));
        appendRow(csv, "summary", "headline", report.progress().headline());
        appendRow(csv, "summary", "masteryScore", String.valueOf(report.progress().mastery().value()));
        appendRow(csv, "summary", "engagementScore", String.valueOf(report.progress().engagement().value()));
        appendRow(csv, "summary", "accuracyScore", String.valueOf(report.progress().accuracy().value()));
        appendRow(csv, "summary", "learningVelocity", String.valueOf(report.progress().learningVelocity().value()));
        appendRow(csv, "summary", "generatedAt", report.generatedAt().format(TIMESTAMP_FORMAT));

        for (TopicInsight t : report.weakTopics()) {
            appendRow(csv, "weakTopic", t.conceptName(), String.valueOf(t.masteryScore()));
        }
        for (TopicInsight t : report.strongTopics()) {
            appendRow(csv, "strongTopic", t.conceptName(), String.valueOf(t.masteryScore()));
        }
        appendRow(csv, "goals", "total", String.valueOf(report.goalAchievement().totalGoals()));
        appendRow(csv, "goals", "completed", String.valueOf(report.goalAchievement().completedGoals()));
        appendRow(csv, "goals", "onTrack", String.valueOf(report.goalAchievement().onTrackGoals()));
        appendRow(csv, "goals", "atRisk", String.valueOf(report.goalAchievement().atRiskGoals()));

        report.actionableInsights().forEach(a -> appendRow(csv, "actionableInsight", a.title(), a.description()));

        metrics.recordExport();
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void appendRow(StringBuilder csv, String section, String field, String value) {
        csv.append(escape(section)).append(',').append(escape(field)).append(',').append(escape(value)).append('\n');
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private static List<String> buildLines(PersonalizedLearningReport report) {
        List<String> lines = new java.util.ArrayList<>();
        lines.add("Student ID: " + report.studentId());
        lines.add("Generated: " + report.generatedAt().format(TIMESTAMP_FORMAT));
        lines.add(report.progress().headline());
        lines.add("");
        lines.add(String.format("Mastery: %.0f%%  Engagement: %.0f%%  Accuracy: %.0f%%",
                report.progress().mastery().value() * 100, report.progress().engagement().value() * 100,
                report.progress().accuracy().value() * 100));
        lines.add("");
        lines.add("Weak Topics:");
        report.weakTopics().forEach(t -> lines.add(" - " + t.conceptName() + " (" + Math.round(t.masteryScore() * 100) + "%)"));
        lines.add("");
        lines.add("Strong Topics:");
        report.strongTopics().forEach(t -> lines.add(" - " + t.conceptName() + " (" + Math.round(t.masteryScore() * 100) + "%)"));
        lines.add("");
        lines.add("Trend: " + report.trends().narrative());
        lines.add("");
        lines.add(String.format("Goals: %d total, %d completed, %d on track, %d at risk",
                report.goalAchievement().totalGoals(), report.goalAchievement().completedGoals(),
                report.goalAchievement().onTrackGoals(), report.goalAchievement().atRiskGoals()));
        lines.add("");
        lines.add("Actionable Insights:");
        report.actionableInsights().forEach(a -> lines.add(" - [" + a.priority() + "] " + a.title() + ": " + a.description()));
        return lines;
    }

    private static String sanitize(String text) {
        return text.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
