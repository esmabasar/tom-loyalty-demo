package com.tom.kampanya.repository;

import com.tom.kampanya.entity.Campaign;
import com.tom.kampanya.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    Optional<Campaign> findByName(String name);
    List<Campaign> findByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Status status, LocalDate now, LocalDate now2
    );
}
