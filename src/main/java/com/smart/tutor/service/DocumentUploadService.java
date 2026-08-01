package com.smart.tutor.service;

import com.smart.tutor.dto.ChapterDTO;
import com.smart.tutor.dto.GeneratedChapterDraft;
import com.smart.tutor.dto.GeneratedDocumentStructure;
import com.smart.tutor.dto.UploadedLearningMaterialDTO;
import com.smart.tutor.model.Chapter;
import com.smart.tutor.model.Subject;
import com.smart.tutor.model.Topic;
import com.smart.tutor.model.UploadedLearningMaterial;
import com.smart.tutor.repository.ChapterRepository;
import com.smart.tutor.repository.SubjectRepository;
import com.smart.tutor.repository.TopicRepository;
import com.smart.tutor.repository.UploadedLearningMaterialRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Learning Planner Mode 3: "Upload College Material".
 *
 * Extraction is real, not a stub: PDFBox for .pdf (already a dependency,
 * previously only used for PDF *export* -- see pom.xml's note), Apache POI
 * for .pptx/.docx. The extracted text is truncated before it ever reaches
 * the LLM (see MAX_TEXT_CHARS) since a full textbook chapter can run well
 * past what's safe to send in one prompt; this is a real, deliberate
 * limitation worth knowing about for very large uploads, not a hidden bug.
 *
 * Same rule as LearnAnyTopicService/SemesterLearningService: the extracted
 * structure becomes real `subjects`/`chapters`/`topics` rows (source =
 * UPLOADED_MATERIAL) rather than a parallel document-only schema -- see
 * V22's migration comment for why. A Topic only gets a Concept (and
 * therefore becomes launchable into tutoring) the same lazy way
 * SemesterLearningService.launchTopic does it, on first launch.
 */
@Service
public class DocumentUploadService {

    /** Conservative cap on how much extracted text gets sent to the LLM in one call. */
    private static final int MAX_TEXT_CHARS = 12_000;

    private final UploadedLearningMaterialRepository materialRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final TopicRepository topicRepository;
    private final LlmGateway llmGateway;
    private final PromptLibrary promptLibrary;

    public DocumentUploadService(UploadedLearningMaterialRepository materialRepository,
                                  SubjectRepository subjectRepository, ChapterRepository chapterRepository,
                                  TopicRepository topicRepository, LlmGateway llmGateway,
                                  PromptLibrary promptLibrary) {
        this.materialRepository = materialRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.topicRepository = topicRepository;
        this.llmGateway = llmGateway;
        this.promptLibrary = promptLibrary;
    }

    /**
     * Synchronous end-to-end: extract -> analyze -> persist. Kept
     * synchronous (not queued/async) to match this codebase's existing
     * LLM-call-inside-a-request pattern (e.g. LearnAnyTopicService,
     * SemesterLearningService.getOrGenerateTopics both call the LLM
     * in-request too) rather than introducing a new async job
     * infrastructure just for this one mode.
     */
    @Transactional
    public UploadedLearningMaterialDTO uploadAndAnalyze(Long studentId, MultipartFile file) {
        UploadedLearningMaterial.FileType fileType = resolveFileType(file.getOriginalFilename());

        UploadedLearningMaterial material = new UploadedLearningMaterial();
        material.setStudentId(studentId);
        material.setFileName(file.getOriginalFilename());
        material.setFileType(fileType);
        material.setFileSizeBytes(file.getSize());
        material.setStatus(UploadedLearningMaterial.Status.PROCESSING);
        material = materialRepository.save(material);

        try {
            String extractedText = extractText(file, fileType);
            material.setExtractedText(extractedText);

            if (extractedText == null || extractedText.isBlank()) {
                material.setStatus(UploadedLearningMaterial.Status.FAILED);
                material.setFailureReason("No readable text could be extracted from this file.");
                return UploadedLearningMaterialDTO.from(materialRepository.save(material));
            }

            String truncated = extractedText.length() > MAX_TEXT_CHARS
                    ? extractedText.substring(0, MAX_TEXT_CHARS)
                    : extractedText;

            GeneratedDocumentStructure structure = llmGateway.getStructuredResponse(
                    promptLibrary.get("document_structure_extraction_system"),
                    "Document filename: " + file.getOriginalFilename() + "\n\nExtracted content:\n" + truncated,
                    GeneratedDocumentStructure.class,
                    fallbackStructure(file.getOriginalFilename()));

            Subject subject = resolveSubject(structure.getSubjectName());
            int topicCount = persistChaptersAndTopics(subject, structure.getChapters());

            material.setSubjectId(subject.getId());
            material.setChapterCount(structure.getChapters() != null ? structure.getChapters().size() : 0);
            material.setTopicCount(topicCount);
            material.setStatus(UploadedLearningMaterial.Status.ANALYZED);
            material.setAnalyzedAt(LocalDateTime.now());
            return UploadedLearningMaterialDTO.from(materialRepository.save(material));

        } catch (Exception e) {
            material.setStatus(UploadedLearningMaterial.Status.FAILED);
            material.setFailureReason(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
            return UploadedLearningMaterialDTO.from(materialRepository.save(material));
        }
    }

    public List<UploadedLearningMaterialDTO> listForStudent(Long studentId) {
        return materialRepository.findByStudentIdOrderByUploadedAtDesc(studentId).stream()
                .map(UploadedLearningMaterialDTO::from).toList();
    }

    /** Detail view: the material plus the chapters (with nested topics available via the normal chapter/topic endpoints) it produced. */
    public UploadedLearningMaterialDTO getWithChapters(Long materialId) {
        UploadedLearningMaterial material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("No uploaded material with id " + materialId));
        UploadedLearningMaterialDTO dto = UploadedLearningMaterialDTO.from(material);
        if (material.getSubjectId() != null) {
            dto.setChapters(chapterRepository.findBySubjectIdOrderByUnitNumberAsc(material.getSubjectId())
                    .stream().map(ChapterDTO::from).toList());
        }
        return dto;
    }

    private Subject resolveSubject(String subjectName) {
        String name = (subjectName == null || subjectName.isBlank()) ? "Uploaded Material" : subjectName.trim();
        return subjectRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Subject subject = new Subject();
            subject.setName(name);
            return subjectRepository.save(subject);
        });
    }

    private int persistChaptersAndTopics(Subject subject, List<GeneratedChapterDraft> chapterDrafts) {
        if (chapterDrafts == null) return 0;
        int topicCount = 0;
        int unit = 1;
        for (GeneratedChapterDraft chapterDraft : chapterDrafts) {
            if (chapterDraft.getName() == null || chapterDraft.getName().isBlank()) continue;

            Chapter chapter = new Chapter();
            chapter.setSubjectId(subject.getId());
            chapter.setName(chapterDraft.getName().trim());
            chapter.setUnitNumber(unit++);
            chapter.setDescription(chapterDraft.getDescription());
            chapter = chapterRepository.save(chapter);

            if (chapterDraft.getTopics() != null) {
                for (var topicDraft : chapterDraft.getTopics()) {
                    if (topicDraft.getName() == null || topicDraft.getName().isBlank()) continue;
                    Topic topic = new Topic();
                    topic.setChapterId(chapter.getId());
                    topic.setName(topicDraft.getName().trim());
                    topic.setDescription(topicDraft.getDescription());
                    topic.setDifficulty(normalizeDifficulty(topicDraft.getDifficulty()));
                    topic.setSource(Topic.Source.UPLOADED_MATERIAL);
                    topicRepository.save(topic);
                    topicCount++;
                }
            }
        }
        return topicCount;
    }

    private String extractText(MultipartFile file, UploadedLearningMaterial.FileType fileType) throws IOException {
        return switch (fileType) {
            case PDF -> extractPdfText(file);
            case PPTX -> extractPptxText(file);
            case DOCX -> extractDocxText(file);
        };
    }

    private String extractPdfText(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            return new PDFTextStripper().getText(document);
        }
    }

    private String extractPptxText(MultipartFile file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (XMLSlideShow ppt = new XMLSlideShow(file.getInputStream())) {
            for (XSLFSlide slide : ppt.getSlides()) {
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape textShape) {
                        sb.append(textShape.getText()).append("\n");
                    }
                }
            }
        }
        return sb.toString();
    }

    private String extractDocxText(MultipartFile file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (XWPFDocument doc = new XWPFDocument(file.getInputStream())) {
            for (XWPFParagraph paragraph : doc.getParagraphs()) {
                sb.append(paragraph.getText()).append("\n");
            }
        }
        return sb.toString();
    }

    private UploadedLearningMaterial.FileType resolveFileType(String originalFilename) {
        String name = originalFilename == null ? "" : originalFilename.toLowerCase(Locale.ROOT);
        if (name.endsWith(".pdf")) return UploadedLearningMaterial.FileType.PDF;
        if (name.endsWith(".pptx") || name.endsWith(".ppt")) return UploadedLearningMaterial.FileType.PPTX;
        if (name.endsWith(".docx") || name.endsWith(".doc")) return UploadedLearningMaterial.FileType.DOCX;
        throw new IllegalArgumentException(
                "Unsupported file type: " + originalFilename + ". Supported: .pdf, .pptx, .docx");
    }

    private GeneratedDocumentStructure fallbackStructure(String fileName) {
        // Used only if the LLM call itself fails/malforms -- one chapter
        // named after the file so the upload still produces something
        // usable rather than throwing, matching LearnAnyTopicService's and
        // SemesterLearningService's same fallback-over-failure pattern.
        GeneratedChapterDraft chapter = new GeneratedChapterDraft();
        chapter.setName(fileName != null ? fileName : "Uploaded Material");
        chapter.setDescription("Auto-generated placeholder chapter -- re-upload to retry analysis.");
        chapter.setTopics(List.of());
        return new GeneratedDocumentStructure("Uploaded Material", List.of(chapter));
    }

    private String normalizeDifficulty(String difficulty) {
        if (difficulty == null) return "MEDIUM";
        String upper = difficulty.trim().toUpperCase(Locale.ROOT);
        return switch (upper) {
            case "EASY", "MEDIUM", "HARD" -> upper;
            default -> "MEDIUM";
        };
    }
}