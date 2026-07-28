package com.smart.tutor.lesson;

import com.smart.tutor.lesson.dto.LessonDTO;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Lesson Mapper (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>{@link LessonContent} -> {@link LessonDTO}, mirroring {@code
 * ConversationMapper#toDto(ConversationResponse)} from Chapter 10B. A future {@code
 * LessonController} is expected to call {@link #toDto(LessonContent)} directly from the {@code
 * /render} and {@code /next} handlers, the same way {@code ConversationController} calls {@code
 * ConversationMapper#toDto} itself rather than having {@code ConversationService} return a DTO.
 *
 * <p>{@link #toDto} flattens {@link LessonContent#module()}'s nested {@link LessonExample} and
 * {@link LessonVisualization} lists down to plain description strings for the wire -- {@code
 * codeSnippet} on a {@link LessonExample} is appended to its description when present, keeping
 * {@link LessonDTO#examples()} a single flat {@code List<String>} rather than exposing the
 * internal record shapes directly.
 */
@Component
public class LessonMapper {

    public LessonDTO toDto(LessonContent content) {
        LessonModule module = content.module();

        List<String> examples = module.examples().stream()
                .map(this::describeExample)
                .collect(Collectors.toList());
        List<String> visualAssets = module.visualAssets().stream()
                .map(v -> v.assetType() + ": " + v.description())
                .collect(Collectors.toList());

        return new LessonDTO(
                content.lessonId(),
                content.studentId(),
                content.sessionId(),
                content.currentLesson().name(),
                content.currentExecutionStep(),
                module.objective(),
                module.explanation().summary(),
                examples,
                visualAssets,
                module.codeSnippets(),
                module.practiceInstructions(),
                module.estimatedDurationMinutes(),
                module.difficultyLevel(),
                module.expectedOutcome(),
                content.timestamp());
    }

    private String describeExample(LessonExample example) {
        if (example.codeSnippet() == null) {
            return example.title() + ": " + example.description();
        }
        return example.title() + ": " + example.description() + " [" + example.codeSnippet() + "]";
    }
}
