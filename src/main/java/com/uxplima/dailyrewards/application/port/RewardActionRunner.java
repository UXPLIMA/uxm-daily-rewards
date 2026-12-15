package com.uxplima.dailyrewards.application.port;

import java.util.List;
import java.util.UUID;

public interface RewardActionRunner {

    void run(UUID player, int day, int streak, List<String> actions);
}
