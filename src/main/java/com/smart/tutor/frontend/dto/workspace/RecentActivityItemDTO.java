package com.smart.tutor.frontend.dto.workspace;

import java.time.LocalDateTime;

public record RecentActivityItemDTO(String type, String description, LocalDateTime timestamp) {
}
