package com.uxplima.dailyrewards.adapter.inbound.gui;

import java.util.Objects;

import com.uxplima.dailyrewards.application.ReadClaimStatus;

final class CalendarView {

    private volatile ReadClaimStatus.Status status;

    CalendarView(ReadClaimStatus.Status status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    ReadClaimStatus.Status current() {
        return status;
    }

    void replace(ReadClaimStatus.Status next) {
        this.status = Objects.requireNonNull(next, "next");
    }
}
