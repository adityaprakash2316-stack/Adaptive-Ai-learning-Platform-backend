package com.smart.tutor.frontend.viewmodel;

import java.util.List;

public record SidebarViewModel(List<QuickActionItem> items, int notificationCount) {

    public SidebarViewModel {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
