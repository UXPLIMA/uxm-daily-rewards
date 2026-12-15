package com.uxplima.dailyrewards.domain;

import java.util.Objects;

public sealed interface RewardPart {

    record Money(String economy, String amount) implements RewardPart {
        public Money {
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(amount, "amount");
        }
    }

    record Item(String item, int count) implements RewardPart {
        public Item {
            Objects.requireNonNull(item, "item");
        }
    }
}
