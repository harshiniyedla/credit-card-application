package com.royalfinance.repository;

import com.royalfinance.entity.CreditScore;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditScoreRepository extends JpaRepository<CreditScore, Long> {

	Optional<CreditScore> findByUserId(Long userId);
}
