package com.royalfinance.repository;

import com.royalfinance.entity.Application;
import com.royalfinance.enums.ApplicationStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Every search for a customer includes the user, so a customer can never reach another customer's application. */
public interface ApplicationRepository extends JpaRepository<Application, Long> {

	Page<Application> findByCustomerUserId(Long userId, Pageable page);

	Optional<Application> findByIdAndCustomerUserId(Long id, Long userId);

	boolean existsByCustomerUserIdAndStatusIn(Long userId, Collection<ApplicationStatus> statuses);

	/** Applications still waiting for a score after some time. */
	List<Application> findTop100ByStatusAndSubmittedAtBefore(ApplicationStatus status, Instant time);

	/** Approved applications whose message for card-service has not reached Kafka yet. */
	List<Application> findTop100ByStatusAndCardRequestedAtIsNullAndDecidedAtBefore(ApplicationStatus status, Instant time);

	@Query(value = "SELECT nextval('application_reference_seq')", nativeQuery = true)
	long nextReferenceNumber();
}
