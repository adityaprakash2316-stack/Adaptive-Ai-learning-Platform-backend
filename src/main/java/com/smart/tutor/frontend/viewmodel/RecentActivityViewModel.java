package com.smart.tutor.frontend.viewmodel;

import com.smart.tutor.frontend.dto.workspace.RecentActivityItemDTO;

import java.util.List;

public record RecentActivityViewModel(List<RecentActivityItemDTO> items) {

    public RecentActivityViewModel {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
