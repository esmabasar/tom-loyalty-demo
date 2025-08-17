
package com.tom.kampanya.repository;

import com.tom.kampanya.entity.LoyaltyEarning;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoyaltyEarningRepository extends JpaRepository<LoyaltyEarning, Long> {
    List<LoyaltyEarning> findByCustomerIdAndEarningDateBetween(
            Long customerId, LocalDateTime startOfMonth, LocalDateTime endOfMonth
    );
}
