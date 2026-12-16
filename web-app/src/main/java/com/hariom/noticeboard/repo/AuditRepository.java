package com.hariom.noticeboard.repo;
import com.hariom.noticeboard.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop200ByOrderByAtDesc();
}
