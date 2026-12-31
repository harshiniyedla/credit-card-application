package com.royalfinance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Personal details, kept apart from the login. */
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

	/** The number of the login, which lives in the gateway database. */
	@Column(name = "user_id", nullable = false, updatable = false)
	private Long userId;

	@Column(name = "full_name", nullable = false, length = 120)
	private String fullName;

	@Column(nullable = false, length = 20)
	private String phone;

	@Column(name = "date_of_birth", nullable = false)
	private LocalDate dateOfBirth;

	@Column(nullable = false, length = 300)
	private String address;

	protected Customer() {
	}

	public Customer(Long userId) {
		this.userId = userId;
	}

	public void updateIdentity(String fullName, LocalDate dateOfBirth) {
		this.fullName = fullName;
		this.dateOfBirth = dateOfBirth;
	}

	public void updateContact(String phone, String address) {
		this.phone = phone;
		this.address = address;
	}

	public Long getUserId() {
		return userId;
	}

	public String getFullName() {
		return fullName;
	}

	public String getPhone() {
		return phone;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public String getAddress() {
		return address;
	}
}
