package com.merchantops.repo;
import com.merchantops.model.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MerchantRepository extends JpaRepository<Merchant,Long> {
 List<Merchant> findByOrderByCreatedAtDesc();
}
