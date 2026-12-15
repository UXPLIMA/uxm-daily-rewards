-- One row per player who has claimed at least once. A player who has never claimed, or who
-- was reset by an operator, has no row: the default costs no storage and no read.
--
-- streak     how many days in a row the player has claimed. It keeps counting past the end
--            of the calendar, because the calendar wraps and the run does not.
-- claimed_at the moment of the last claim, in milliseconds since the epoch. Never a date
--            type: a date is read back through the session time zone of whichever driver
--            is in use, and a server that moves time zone would hand out a free day.
CREATE TABLE IF NOT EXISTS {prefix}progress (
    player_id  VARCHAR(36) NOT NULL,
    streak     INT         NOT NULL,
    claimed_at BIGINT      NOT NULL,
    PRIMARY KEY (player_id)
);
