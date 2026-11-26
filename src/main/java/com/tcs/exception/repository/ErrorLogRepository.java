package com.tcs.exception.repository;

import com.tcs.common.Database;
import com.tcs.exception.entity.ErrorDetails;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class ErrorLogRepository {

    private final Database db;

    public ErrorLogRepository(Database db) {
        this.db = db;
    }

    public ErrorDetails save(ErrorDetails errorDetails) {
        if (errorDetails.getTimestamp() == null) {
            errorDetails.setTimestamp(LocalDateTime.now());
        }
        long id = db.insert(
                "INSERT INTO error_logs (status, error, message, path, created_at) VALUES (?,?,?,?,?)",
                errorDetails.getStatusCode(), errorDetails.getError(), errorDetails.getMessage(),
                errorDetails.getPath(), errorDetails.getTimestamp());
        errorDetails.setId(id);
        return errorDetails;
    }

    public List<ErrorDetails> findAll() {
        return db.list("SELECT id, status, error, message, path, created_at FROM error_logs ORDER BY created_at DESC, id DESC",
                rs -> {
                    ErrorDetails details = new ErrorDetails();
                    details.setId(rs.getLong("id"));
                    details.setStatusCode(rs.getInt("status"));
                    details.setError(rs.getString("error"));
                    details.setMessage(rs.getString("message"));
                    details.setPath(rs.getString("path"));
                    details.setTimestamp(Database.dateTime(rs, "created_at"));
                    return details;
                });
    }
}
