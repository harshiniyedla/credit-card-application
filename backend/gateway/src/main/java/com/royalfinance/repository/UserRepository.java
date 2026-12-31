package com.royalfinance.repository;

import com.royalfinance.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Reads and saves users. Spring writes the code for this interface. */
public interface UserRepository extends JpaRepository<User, Long> {

	/** Finds a user whatever letter case was typed. lower(...) uses our database index. */
	@Query("SELECT u FROM User u WHERE lower(u.email) = lower(:email)")
	Optional<User> findByEmail(String email);
}
