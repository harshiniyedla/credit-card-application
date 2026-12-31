package com.royalfinance.repository;

import com.royalfinance.entity.PinCredential;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PinCredentialRepository extends JpaRepository<PinCredential, Long> {

	/**
	 * Finds the PIN and card, and makes other requests for the same card wait their turn.
	 * Without this, many guesses sent at the same moment could slip past the three-try limit.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM PinCredential p JOIN FETCH p.card WHERE p.card.userId = :userId")
	Optional<PinCredential> findForUpdate(Long userId);
}
