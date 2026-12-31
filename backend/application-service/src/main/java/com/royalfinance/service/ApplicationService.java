package com.royalfinance.service;

import com.royalfinance.dto.ApplicationRequest;
import com.royalfinance.dto.ApplicationResponse;
import com.royalfinance.dto.PageResponse;
import com.royalfinance.entity.Application;
import com.royalfinance.entity.Customer;
import com.royalfinance.enums.ApplicationStatus;
import com.royalfinance.enums.AuditAction;
import com.royalfinance.enums.EmploymentType;
import com.royalfinance.event.AuditEvent;
import com.royalfinance.exception.ConflictException;
import com.royalfinance.exception.InvalidFieldException;
import com.royalfinance.exception.NotFoundException;
import com.royalfinance.message.ApplicationSubmitted;
import com.royalfinance.repository.ApplicationRepository;
import com.royalfinance.security.EncryptionService;
import java.util.Set;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The rules for submitting and reading applications. */
@Service
public class ApplicationService {

	/** Used when encrypting and decrypting document numbers. */
	public static final String DOCUMENT_PURPOSE = "document-number";

	private static final Set<ApplicationStatus> OPEN = Set.of(ApplicationStatus.SUBMITTED, ApplicationStatus.APPROVED);

	private final ApplicationRepository applications;
	private final CustomerService customerService;
	private final EncryptionService encryption;
	private final ApplicationEventPublisher events;

	public ApplicationService(ApplicationRepository applications, CustomerService customerService,
			EncryptionService encryption, ApplicationEventPublisher events) {
		this.applications = applications;
		this.customerService = customerService;
		this.encryption = encryption;
		this.events = events;
	}

	/** Saves the profile, the application and the audit entry together, or nothing at all. */
	@Transactional
	public ApplicationResponse submit(Long userId, ApplicationRequest request) {
		String employer = employerFor(request);
		if (applications.existsByCustomerUserIdAndStatusIn(userId, OPEN)) {
			throw alreadyApplied();
		}

		Customer customer = customerService.saveDetails(userId, request.fullName(), request.dateOfBirth(),
				request.phone(), request.address());
		Application application = save(build(request, employer, customer));

		events.publishEvent(AuditEvent.success(userId, AuditAction.APPLICATION_SUBMITTED, "APPLICATION",
				application.getId()));
		events.publishEvent(submittedMessage(application));
		return ApplicationResponse.from(application);
	}

	/** What the credit rating service needs to know. */
	public static ApplicationSubmitted submittedMessage(Application application) {
		return new ApplicationSubmitted(application.getId(), application.getCustomer().getUserId(),
				application.getAnnualSalaryUsd(), application.getExistingCardCount());
	}

	/** The customer's own applications, newest first. */
	@Transactional(readOnly = true)
	public PageResponse<ApplicationResponse> list(Long userId, int page, int size) {
		PageRequest newestFirst = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "submittedAt", "id"));
		return PageResponse.from(applications.findByCustomerUserId(userId, newestFirst).map(ApplicationResponse::from));
	}

	/** Someone else's application gives the same "not found" as one that does not exist. */
	@Transactional(readOnly = true)
	public ApplicationResponse get(Long userId, Long applicationId) {
		return applications.findByIdAndCustomerUserId(applicationId, userId)
				.map(ApplicationResponse::from)
				.orElseThrow(() -> new NotFoundException("Application not found"));
	}

	private Application build(ApplicationRequest request, String employer, Customer customer) {
		String document = request.documentNumber();
		return Application.builder("RF-" + applications.nextReferenceNumber(), customer)
				.employment(request.employmentType(), employer)
				.annualSalaryUsd(request.annualSalary())
				.existingCardCount(request.existingCardCount())
				.document(request.documentType(), encryption.encrypt(document, DOCUMENT_PURPOSE),
						document.substring(document.length() - 4))
				.build();
	}

	private Application save(Application application) {
		try {
			return applications.saveAndFlush(application);
		} catch (DataIntegrityViolationException ex) {
			if (String.valueOf(ex.getMessage()).contains("uq_applications_one_open")) {
				throw alreadyApplied();
			}
			throw ex;
		}
	}

	/** A salaried person must name the employer. A retired person has none. */
	private static String employerFor(ApplicationRequest request) {
		String employer = request.employerName();
		boolean missing = employer == null || employer.isEmpty();
		if (missing && request.employmentType() == EmploymentType.SALARIED) {
			throw new InvalidFieldException("employerName", "Enter your employer name");
		}
		return missing || request.employmentType() == EmploymentType.RETIRED ? null : employer;
	}

	private static ConflictException alreadyApplied() {
		return new ConflictException("APPLICATION_ALREADY_EXISTS",
				"You already have an application in progress or an approved card");
	}
}
