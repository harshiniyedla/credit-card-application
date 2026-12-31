package com.royalfinance.repository;

import com.royalfinance.entity.Card;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {

	Optional<Card> findByUserId(Long userId);

	boolean existsByApplicationId(Long applicationId);

	boolean existsByCardNumberHash(String cardNumberHash);
}
