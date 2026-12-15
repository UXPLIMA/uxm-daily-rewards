package com.uxplima.dailyrewards.domain;

import java.util.Objects;

public sealed interface ActionParse {

    record Parsed(String line) implements ActionParse {

        public Parsed {
            Objects.requireNonNull(line, "line");
        }
    }

    record Failed(String line, String reason) implements ActionParse {

        public Failed {
            Objects.requireNonNull(line, "line");
            Objects.requireNonNull(reason, "reason");
        }
    }
}
