package com.merchantops.repo;
import com.merchantops.model.AppLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LogRepository extends JpaRepository<AppLog,Long> {
 List<AppLog> findTop200ByOrderByTimestampDesc();
}
