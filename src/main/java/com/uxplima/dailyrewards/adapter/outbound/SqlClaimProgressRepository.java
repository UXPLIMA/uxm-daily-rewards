package com.uxplima.dailyrewards.adapter.outbound;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.dailyrewards.application.port.ClaimProgressRepository;
import com.uxplima.dailyrewards.domain.ClaimProgress;
import com.uxplima.uxmlib.storage.sql.Database;
import org.slf4j.Logger;

public final class SqlClaimProgressRepository implements ClaimProgressRepository {

    private final String table;
    private final String selectSql;
    private final String deleteSql;
    private static final List<String> COLUMNS = List.of("player_id", "streak", "claimed_at");

    private final Database database;
    private final Logger logger;

    public SqlClaimProgressRepository(Database database, String table, Logger logger) {
        this.table = Objects.requireNonNull(table, "table");
        this.selectSql = "SELECT streak, claimed_at FROM " + table + " WHERE player_id = ?";
        this.deleteSql = "DELETE FROM " + table + " WHERE player_id = ?";
        this.database = Objects.requireNonNull(database, "database");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public Optional<ClaimProgress> find(UUID player) {
        Objects.requireNonNull(player, "player");
        return database.transaction(sql -> sql.queryFirst(
                        selectSql,
                        statement -> statement.setString(1, player.toString()),
                        row -> toProgress(player, row)))
                .flatMap(progress -> progress);
    }

    @Override
    public void save(ClaimProgress progress) {
        Objects.requireNonNull(progress, "progress");
        String upsert = database.dialect().upsert(table, "player_id", COLUMNS);
        database.inTransaction(sql -> sql.update(upsert, statement -> {
            statement.setString(1, progress.player().toString());
            statement.setInt(2, progress.streak());
            statement.setLong(3, progress.claimedAt().toEpochMilli());
        }));
    }

    @Override
    public boolean delete(UUID player) {
        Objects.requireNonNull(player, "player");
        return database.transaction(
                        sql -> sql.update(deleteSql, statement -> statement.setString(1, player.toString())))
                > 0;
    }

    private Optional<ClaimProgress> toProgress(UUID player, ResultSet row) throws SQLException {
        int streak = row.getInt("streak");
        long claimedAt = row.getLong("claimed_at");
        if (streak < 1) {
            logger.warn("Unreadable claim row for {}: streak={}", player, streak);
            return Optional.empty();
        }
        return Optional.of(new ClaimProgress(player, streak, Instant.ofEpochMilli(claimedAt)));
    }
}
