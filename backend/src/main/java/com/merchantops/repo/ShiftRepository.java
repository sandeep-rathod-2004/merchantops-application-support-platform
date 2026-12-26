package com.merchantops.repo;
import com.merchantops.model.SupportShift;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ShiftRepository extends JpaRepository<SupportShift,Long> {
 List<SupportShift> findTop50ByOrderByStartedAtDesc();
}
