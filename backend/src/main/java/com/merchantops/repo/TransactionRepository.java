package com.merchantops.repo;
import com.merchantops.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransactionRepository extends JpaRepository<PaymentTransaction,Long> {
 List<PaymentTransaction> findTop100ByOrderByCreatedAtDesc();
}
