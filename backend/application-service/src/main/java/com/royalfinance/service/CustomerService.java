package com.royalfinance.service;

import com.royalfinance.dto.ContactUpdateRequest;
import com.royalfinance.dto.CustomerResponse;
import com.royalfinance.entity.Customer;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.exception.ConflictException;
import com.royalfinance.exception.NotFoundException;
import com.royalfinance.repository.CustomerRepository;
import java.time.LocalDate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The rules for personal details. */
@Service
public class CustomerService {

	private final CustomerRepository customers;
	private final ApplicationEventPublisher events;

	public CustomerService(CustomerRepository customers, ApplicationEventPublisher events) {
		this.customers = customers;
		this.events = events;
	}

	@Transactional(readOnly = true)
	public CustomerResponse getProfile(Long userId) {
		return CustomerResponse.from(find(userId));
	}

	/** Changes the phone and address from the profile page. */
	@Transactional
	public CustomerResponse updateContact(Long userId, ContactUpdateRequest request) {
		Customer customer = find(userId);
		customer.updateContact(request.phone(), request.address());
		save(customer);
		events.publishEvent(AuditEvent.success(userId, AuditAction.PROFILE_UPDATED, "CUSTOMER", customer.getId()));
		return CustomerResponse.from(customer);
	}

	/** Called when an application is submitted: creates the profile the first time, then updates it. */
	@Transactional
	public Customer saveDetails(Long userId, String fullName, LocalDate dateOfBirth, String phone, String address) {
		Customer customer = customers.findByUserId(userId)
				.orElseGet(() -> new Customer(userId));
		customer.updateIdentity(fullName, dateOfBirth);
		customer.updateContact(phone, address);
		return save(customer);
	}

	private Customer find(Long userId) {
		return customers.findByUserId(userId)
				.orElseThrow(() -> new NotFoundException("Your profile is created with your first application"));
	}

	private Customer save(Customer customer) {
		try {
			return customers.saveAndFlush(customer);
		} catch (DataIntegrityViolationException ex) {
			if (String.valueOf(ex.getMessage()).contains("uq_customers_phone")) {
				throw new ConflictException("PHONE_ALREADY_USED", "This phone number belongs to another account");
			}
			throw ex;
		}
	}
}
