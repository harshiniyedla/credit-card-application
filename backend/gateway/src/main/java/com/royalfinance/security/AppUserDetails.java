package com.royalfinance.security;

import com.royalfinance.entity.User;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** The logged-in person, in the form Spring Security understands. Kept in the session. */
public class AppUserDetails implements UserDetails, CredentialsContainer {

	private static final long serialVersionUID = 1L;

	private final Long id;
	private final String email;
	private final boolean enabled;
	private String passwordHash;

	public AppUserDetails(User user) {
		this.id = user.getId();
		this.email = user.getEmail();
		this.enabled = user.isEnabled();
		this.passwordHash = user.getPasswordHash();
	}

	public Long getId() {
		return id;
	}

	/** Spring calls the login name "username". Ours is the email. */
	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}

	/** Every user is a customer, so there are no different roles to list. */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of();
	}

	/** Called by Spring after login, so even the hash is not kept in the session. */
	@Override
	public void eraseCredentials() {
		passwordHash = null;
	}
}
