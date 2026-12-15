package com.uxplima.dailyrewards.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class ClaimRuleTest {

    private static final Instant T0 = Instant.parse("2030-01-01T10:00:00Z");
    private static final UUID ALEX = UUID.randomUUID();
    private static final ClaimRule DAILY = new ClaimRule(Duration.ofHours(24), Duration.ofHours(24), 7);

    private static Optional<ClaimProgress> claimed(int streak, Duration ago) {
        return Optional.of(new ClaimProgress(ALEX, streak, T0.minus(ago)));
    }

    @Test
    void aNewPlayerStartsOnDayOne() {
        assertThat(DAILY.decide(Optional.empty(), T0)).isEqualTo(new ClaimDecision.Available(1, 1, false));
    }

    @Test
    void beforeTheWindowEndsThePlayerWaitsForTheRest() {
        assertThat(DAILY.decide(claimed(3, Duration.ofHours(20)), T0))
                .isEqualTo(new ClaimDecision.TooSoon(Duration.ofHours(4), 3, 3));
    }

    @Test
    void insideTheGraceTheStreakGoesOn() {
        assertThat(DAILY.decide(claimed(3, Duration.ofHours(24)), T0))
                .isEqualTo(new ClaimDecision.Available(4, 4, false));
        assertThat(DAILY.decide(claimed(3, Duration.ofHours(47)), T0))
                .isEqualTo(new ClaimDecision.Available(4, 4, false));
    }

    @Test
    void afterTheGraceTheStreakStartsAgain() {
        assertThat(DAILY.decide(claimed(5, Duration.ofDays(2)), T0)).isEqualTo(new ClaimDecision.Available(1, 1, true));
    }

    @Test
    void theCalendarWrapsButTheStreakKeepsCounting() {
        assertThat(DAILY.decide(claimed(7, Duration.ofHours(25)), T0))
                .isEqualTo(new ClaimDecision.Available(8, 1, false));
        assertThat(DAILY.dayOf(15)).isEqualTo(1);
    }

    @Test
    void theMenuShowsWhatIsClaimedWaitingAndLocked() {
        Optional<ClaimProgress> twoDone = claimed(2, Duration.ofHours(1));

        assertThat(List.of(1, 2, 3, 4).stream()
                        .map(day -> DAILY.stateOf(day, twoDone, T0))
                        .toList())
                .containsExactly(DayState.CLAIMED, DayState.CLAIMED, DayState.WAITING, DayState.LOCKED);
    }

    @Test
    void theDayThatCanBeTakenIsClaimable() {
        Optional<ClaimProgress> twoDone = claimed(2, Duration.ofHours(30));

        assertThat(DAILY.stateOf(3, twoDone, T0)).isEqualTo(DayState.CLAIMABLE);
        assertThat(DAILY.stateOf(2, twoDone, T0)).isEqualTo(DayState.CLAIMED);
    }

    @Test
    void aLapsedStreakShowsNothingClaimed() {
        Optional<ClaimProgress> gone = claimed(4, Duration.ofDays(5));

        assertThat(DAILY.stateOf(1, gone, T0)).isEqualTo(DayState.CLAIMABLE);
        assertThat(DAILY.stateOf(2, gone, T0)).isEqualTo(DayState.LOCKED);
    }

    @Test
    void aRuleNeedsAWindowAndADay() {
        assertThatThrownBy(() -> new ClaimRule(Duration.ZERO, Duration.ZERO, 7))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ClaimRule(Duration.ofHours(1), Duration.ofHours(-1), 7))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> DAILY.stateOf(8, Optional.empty(), T0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theHighestRankHeldIsTheLastInTheLadder() {
        RankLadder ladder = new RankLadder(List.of("VIP", "mvp", "legend"));

        assertThat(ladder.best(List.of("vip", "LEGEND"))).contains("legend");
        assertThat(ladder.best(List.of("default"))).isEmpty();
        assertThatThrownBy(() -> new RankLadder(List.of("vip", "VIP"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aRankWithItsOwnRewardGetsItAndOthersGetTheDefault() {
        RewardDay day = new RewardDay(
                1,
                new DayIcon("CHEST", 0, false),
                List.of("[give-money] 100"),
                java.util.Map.of("vip", List.of("[give-money] 200")));

        assertThat(day.rewardFor(Optional.of("vip"))).containsExactly("[give-money] 200");
        assertThat(day.rewardFor(Optional.of("mvp"))).containsExactly("[give-money] 100");
        assertThat(day.rewardFor(Optional.empty())).containsExactly("[give-money] 100");
    }
}
