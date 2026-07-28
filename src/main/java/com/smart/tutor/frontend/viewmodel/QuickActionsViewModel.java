package com.smart.tutor.frontend.viewmodel;

import java.util.List;

public record QuickActionsViewModel(List<QuickActionItem> actions) {

    public QuickActionsViewModel {
        actions = actions == null ? List.of() : List.copyOf(actions);
    }
}
