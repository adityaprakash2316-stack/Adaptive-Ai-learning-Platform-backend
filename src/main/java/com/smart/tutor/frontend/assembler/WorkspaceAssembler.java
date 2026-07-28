package com.smart.tutor.frontend.assembler;

import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.dto.workspace.RecentActivityItemDTO;
import com.smart.tutor.frontend.mapper.RecentActivityFrontendMapper;
import com.smart.tutor.frontend.viewmodel.QuickActionItem;
import com.smart.tutor.frontend.viewmodel.QuickActionsViewModel;
import com.smart.tutor.frontend.viewmodel.RecentActivityViewModel;
import com.smart.tutor.frontend.viewmodel.SidebarViewModel;
import com.smart.tutor.frontend.viewmodel.WorkspaceViewModel;
import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.model.TutorHistory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class WorkspaceAssembler {

    private static final int MAX_RECENT_ACTIVITY_ITEMS = 10;

    private final RecentActivityFrontendMapper recentActivityMapper;

    public WorkspaceAssembler(RecentActivityFrontendMapper recentActivityMapper) {
        this.recentActivityMapper = recentActivityMapper;
    }

    public WorkspaceViewModel assemble(StudentProfileDTO profile, List<LessonHistory> lessonHistory,
                                        List<TutorHistory> tutorHistory) {
        List<RecentActivityItemDTO> activity = new ArrayList<>();
        lessonHistory.forEach(history -> activity.add(recentActivityMapper.fromLessonHistory(history)));
        tutorHistory.forEach(history -> activity.add(recentActivityMapper.fromTutorHistory(history)));

        List<RecentActivityItemDTO> recent = activity.stream()
                .sorted(Comparator.comparing(RecentActivityItemDTO::timestamp,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(MAX_RECENT_ACTIVITY_ITEMS)
                .toList();

        SidebarViewModel sidebar = new SidebarViewModel(List.of(
                new QuickActionItem("Dashboard", "/dashboard/" + profile.studentId(), "home"),
                new QuickActionItem("Workspace", "/workspace/" + profile.studentId(), "layout"),
                new QuickActionItem("Profile", "/profile/" + profile.studentId(), "user")),
                recent.size());

        QuickActionsViewModel quickActions = new QuickActionsViewModel(List.of(
                new QuickActionItem("Resume session", "/workspace/" + profile.studentId() + "/session", "play"),
                new QuickActionItem("Start new lesson", "/workspace/" + profile.studentId() + "/lesson", "book")));

        return new WorkspaceViewModel(profile, sidebar, new RecentActivityViewModel(recent), quickActions);
    }
}
