package com.royalfinance.dto;

import com.royalfinance.entity.Customer;
import java.time.LocalDate;

/** The customer's own profile. */
public record CustomerResponse(Long id, String fullName, String phone, LocalDate dateOfBirth, String address) {

	public static CustomerResponse from(Customer customer) {
		return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getPhone(),
				customer.getDateOfBirth(), customer.getAddress());
	}

	@Override
	public String toString() {
		return "CustomerResponse[id=" + id + ", details hidden]";
	}
}
