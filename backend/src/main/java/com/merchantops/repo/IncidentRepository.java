package com.merchantops.repo;
import com.merchantops.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IncidentRepository extends JpaRepository<Incident,Long> {
 List<Incident> findTop100ByOrderByCreatedAtDesc();
}
