package com.tcs.admin.repository;

import com.tcs.admin.entity.ActivityLog;
import com.tcs.common.Database;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ActivityLogRepository {

    private final Database db;

    public ActivityLogRepository(Database db) {
        this.db = db;
    }

    public ActivityLog save(ActivityLog log) {
        if (log.getCreated_at() == null) log.setCreated_at(LocalDateTime.now());
        long id = db.insert("INSERT INTO activity_logs (action, actor, details, created_at) VALUES (?,?,?,?)",
                log.getAction(), log.getActor(), log.getDetails(), log.getCreated_at());
        log.setId(id);
        return log;
    }

    public List<ActivityLog> findAll() {
        return db.list("SELECT * FROM activity_logs ORDER BY id DESC LIMIT 50", this::map);
    }

    private ActivityLog map(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getLong("id"));
        log.setAction(rs.getString("action"));
        log.setActor(rs.getString("actor"));
        log.setDetails(rs.getString("details"));
        log.setCreated_at(Database.dateTime(rs, "created_at"));
        return log;
    }
}
