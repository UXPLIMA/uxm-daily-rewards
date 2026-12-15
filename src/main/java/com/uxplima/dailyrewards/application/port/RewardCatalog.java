package com.uxplima.dailyrewards.application.port;

import com.uxplima.dailyrewards.domain.ClaimRule;
import com.uxplima.dailyrewards.domain.RankLadder;
import com.uxplima.dailyrewards.domain.RewardCalendar;

public interface RewardCatalog {

    RewardCalendar calendar();

    ClaimRule rule();

    RankLadder ranks();
}
