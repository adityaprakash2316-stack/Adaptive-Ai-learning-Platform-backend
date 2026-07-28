package com.smart.tutor.frontend.viewmodel;

import java.util.List;

public record OverviewCardsViewModel(List<OverviewCard> cards) {

    public OverviewCardsViewModel {
        cards = cards == null ? List.of() : List.copyOf(cards);
    }
}
