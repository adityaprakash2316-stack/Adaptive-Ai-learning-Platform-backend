package com.smart.tutor.event;

/**
 * Lesson Audited Event (Chapter 10C -- Lesson Delivery Engine).
 *
 * <p>Fires once a lesson delivery track's {@code LessonAudit} row has been written, mirroring the
 * traceability role {@code ConversationAudit} plays relative to {@code ConversationHistory} in
 * Chapter 10B. Like {@code ConversationAuditRepository}, the service that would write that row --
 * a future {@code LessonAuditService} -- is a forward dependency not included in this batch; this
 * event type is provided ready to be published once that service lands. Expected call shape:
 * {@code new LessonAuditedEvent(audit.getTutorSessionId(), audit.getDeliveryCount(),
 * audit.getFinalLessonType())}.
 */
public record LessonAuditedEvent(String tutorSessionId, int deliveryCount, String finalLessonType) {
}
