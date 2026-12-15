package com.uxplima.dailyrewards.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.dailyrewards.application.port.ClaimProgressRepository;
import com.uxplima.dailyrewards.application.port.RewardCatalog;
import com.uxplima.dailyrewards.domain.ClaimProgress;
import com.uxplima.dailyrewards.domain.ClaimRule;
import com.uxplima.dailyrewards.domain.DayIcon;
import com.uxplima.dailyrewards.domain.RankLadder;
import com.uxplima.dailyrewards.domain.RewardCalendar;
import com.uxplima.dailyrewards.domain.RewardDay;
import org.junit.jupiter.api.Test;

class ClaimRewardTest {

    private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");

    private final UUID alex = UUID.randomUUID();
    private final Progress progress = new Progress();
    private final RewardCatalog twoDays = catalog(Map.of(
            1, day(1, "[give-money] 100"),
            2, day(2, "[give-money] 250")));

    private static RewardDay day(int number, String action) {
        return new RewardDay(number, new DayIcon("CHEST", 0, false), List.of(action), Map.of());
    }

    private static RewardCatalog catalog(Map<Integer, RewardDay> days) {
        RewardCalendar calendar = new RewardCalendar(2, days);
        ClaimRule rule = new ClaimRule(Duration.ofHours(24), Duration.ofHours(24), 2);
        return new RewardCatalog() {
            @Override
            public RewardCalendar calendar() {
                return calendar;
            }

            @Override
            public ClaimRule rule() {
                return rule;
            }

            @Override
            public RankLadder ranks() {
                return RankLadder.empty();
            }
        };
    }

    private ClaimReward at(Instant now, RewardCatalog catalog) {
        return new ClaimReward(progress, catalog, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void aClaimStoresTheStreakAndHandsOutTheDaysActions() {
        ClaimReward.Outcome outcome = at(NOW, twoDays).run(alex, Optional.empty());

        assertThat(outcome).isInstanceOfSatisfying(ClaimReward.Outcome.Claimed.class, claimed -> {
            assertThat(claimed.actions()).containsExactly("[give-money] 100");
            assertThat(claimed.fact().day()).isEqualTo(1);
        });
        assertThat(progress.find(alex)).contains(new ClaimProgress(alex, 1, NOW));
    }

    @Test
    void aSecondClaimTheSameDayIsTooSoonAndTheNextDayGivesDayTwo() {
        at(NOW, twoDays).run(alex, Optional.empty());

        assertThat(at(NOW.plus(Duration.ofHours(1)), twoDays).run(alex, Optional.empty()))
                .isInstanceOf(ClaimReward.Outcome.TooSoon.class);
        assertThat(at(NOW.plus(Duration.ofHours(25)), twoDays).run(alex, Optional.empty()))
                .isInstanceOfSatisfying(
                        ClaimReward.Outcome.Claimed.class,
                        claimed -> assertThat(claimed.actions()).containsExactly("[give-money] 250"));
    }

    @Test
    void aDayTheFileDoesNotDefineGivesNothingAndKeepsTheStreak() {
        RewardCatalog onlyDayOne = catalog(Map.of(1, day(1, "[give-money] 100")));
        at(NOW, onlyDayOne).run(alex, Optional.empty());

        assertThat(at(NOW.plus(Duration.ofHours(25)), onlyDayOne).run(alex, Optional.empty()))
                .isEqualTo(new ClaimReward.Outcome.NoSuchDay(2));
        assertThat(progress.find(alex)).map(ClaimProgress::streak).contains(1);
    }

    @Test
    void aFailedWriteGivesNoReward() {
        progress.broken = true;

        assertThat(at(NOW, twoDays).run(alex, Optional.empty())).isInstanceOf(ClaimReward.Outcome.NotStored.class);
    }

    private static final class Progress implements ClaimProgressRepository {

        private final Map<UUID, ClaimProgress> rows = new HashMap<>();
        private boolean broken;

        @Override
        public Optional<ClaimProgress> find(UUID player) {
            return Optional.ofNullable(rows.get(player));
        }

        @Override
        public void save(ClaimProgress progress) {
            if (broken) {
                throw new IllegalStateException("the database is gone");
            }
            rows.put(progress.player(), progress);
        }

        @Override
        public boolean delete(UUID player) {
            return rows.remove(player) != null;
        }
    }
}
