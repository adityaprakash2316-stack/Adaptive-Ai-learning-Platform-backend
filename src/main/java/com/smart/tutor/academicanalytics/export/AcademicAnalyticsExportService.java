package com.smart.tutor.academicanalytics.export;

import com.smart.tutor.academicanalytics.AcademicAnalyticsReport;
import com.smart.tutor.academicanalytics.HistoricalTrendPoint;
import com.smart.tutor.academicanalytics.PerformanceDistribution;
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
import java.util.ArrayList;
import java.util.List;

@Service
public class AcademicAnalyticsExportService {

    private static final float MARGIN = 50f;
    private static final float LEADING = 16f;
    private static final float FONT_SIZE = 11f;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public byte[] toPdf(AcademicAnalyticsReport report) {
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
            stream.showText("Academic Analytics Report");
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
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to render academic analytics PDF", e);
        }
    }

    public byte[] toCsv(AcademicAnalyticsReport report) {
        StringBuilder csv = new StringBuilder();
        csv.append("section,field,value\n");
        appendRow(csv, "scope", "type", report.scopeType().name());
        appendRow(csv, "scope", "id", String.valueOf(report.scopeId()));
        appendRow(csv, "scope", "name", report.scopeName());
        appendRow(csv, "kpi", "studentCount", String.valueOf(report.kpis().studentCount()));
        appendRow(csv, "kpi", "averageMastery", String.valueOf(report.kpis().averageMastery()));
        appendRow(csv, "kpi", "averageEngagement", String.valueOf(report.kpis().averageEngagement()));
        appendRow(csv, "kpi", "averageAccuracy", String.valueOf(report.kpis().averageAccuracy()));
        appendRow(csv, "kpi", "atRiskRate", String.valueOf(report.kpis().atRiskRate()));
        if (report.attendance() != null) {
            appendRow(csv, "attendance", "rate", String.valueOf(report.attendance().attendanceRate()));
        }
        appendRow(csv, "outcomes", "goalCompletionRate", String.valueOf(report.learningOutcomes().goalCompletionRate()));
        appendRow(csv, "predictive", "projected30Day", String.valueOf(report.predictive().projectedAverageMasteryIn30Days()));

        for (PerformanceDistribution.Bucket bucket : report.performanceDistribution().masteryBuckets()) {
            appendRow(csv, "distribution", bucket.label(), String.valueOf(bucket.count()));
        }
        for (HistoricalTrendPoint point : report.historicalTrend()) {
            appendRow(csv, "historicalTrend", point.weekStarting().toString(), String.valueOf(point.averageMastery()));
        }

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

    private static List<String> buildLines(AcademicAnalyticsReport report) {
        List<String> lines = new ArrayList<>();
        lines.add("Scope: " + report.scopeType() + " - " + report.scopeName());
        lines.add("Generated: " + report.generatedAt().format(TIMESTAMP_FORMAT));
        lines.add("");
        lines.add(String.format("Students: %d  Mastery: %.0f%%  Engagement: %.0f%%  Accuracy: %.0f%%",
                report.kpis().studentCount(), report.kpis().averageMastery() * 100,
                report.kpis().averageEngagement() * 100, report.kpis().averageAccuracy() * 100));
        lines.add(String.format("At-risk: %d (%.0f%%)", report.kpis().atRiskCount(), report.kpis().atRiskRate() * 100));
        lines.add("");
        if (report.attendance() != null) {
            lines.add(String.format("Attendance rate: %.0f%%", report.attendance().attendanceRate() * 100));
            lines.add("");
        }
        lines.add(String.format("Goal completion rate: %.0f%% (%d/%d goals)",
                report.learningOutcomes().goalCompletionRate() * 100, report.learningOutcomes().completedGoals(),
                report.learningOutcomes().totalGoals()));
        lines.add("");
        lines.add("Performance distribution:");
        report.performanceDistribution().masteryBuckets()
                .forEach(b -> lines.add(" - " + b.label() + ": " + b.count() + " student(s)"));
        lines.add("");
        lines.add(String.format("Predicted 30-day mastery: %.0f%% (current %.0f%%)",
                report.predictive().projectedAverageMasteryIn30Days() * 100,
                report.predictive().currentAverageMastery() * 100));
        return lines;
    }

    private static String sanitize(String text) {
        return text.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
