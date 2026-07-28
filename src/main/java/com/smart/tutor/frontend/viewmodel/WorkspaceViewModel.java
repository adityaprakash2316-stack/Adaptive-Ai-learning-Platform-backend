package com.smart.tutor.frontend.viewmodel;

import com.smart.tutor.frontend.dto.student.StudentProfileDTO;

public record WorkspaceViewModel(
        StudentProfileDTO profile,
        SidebarViewModel sidebar,
        RecentActivityViewModel recentActivity,
        QuickActionsViewModel quickActions) {
}
