package com.uxplima.dailyrewards.application.port;

import java.util.Set;
import java.util.UUID;

public interface RankSource {

    Set<String> ranksOf(UUID player);
}
