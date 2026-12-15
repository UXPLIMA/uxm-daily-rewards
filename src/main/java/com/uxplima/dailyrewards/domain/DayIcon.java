package com.uxplima.dailyrewards.domain;

import java.util.Objects;

public record DayIcon(String material, int modelData, boolean glow) {

    public DayIcon {
        Objects.requireNonNull(material, "material");
        if (material.isBlank()) {
            throw new IllegalArgumentException("an icon material must not be blank");
        }
        if (modelData < 0) {
            throw new IllegalArgumentException("a model id must not be negative, got: " + modelData);
        }
    }
}
