
package com.bernardomg.security.springframework.test.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.bernardomg.security.springframework.audit.SecurityUserDetailsAuditorAware;
import com.bernardomg.security.springframework.test.user.config.factory.UserConstants;
import com.bernardomg.security.springframework.userdetails.SecurityUserDetails;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityUserDetailsAuditorAware - getCurrentAuditor")
class TestSecurityUserDetailsAuditorAware {

    @InjectMocks
    private SecurityUserDetailsAuditorAware auditorAware;

    @Mock
    private Authentication                  otherAuthentication;

    @Mock
    private UserDetails                     otherUserDetails;

    @Mock
    private AuthenticationTrustResolver     trustResolver;

    @Mock
    private SecurityUserDetails             userDetails;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("When the current user has no id, then the auditor is empty")
    void testGetCurrentAuditor_CurrentUserIdIsNull() {
        final Authentication authentication;
        final Optional<Long> result;

        // GIVEN
        authentication = new UsernamePasswordAuthenticationToken(userDetails, null);

        given(userDetails.getId()).willReturn(null);
        given(trustResolver.isAuthenticated(authentication)).willReturn(true);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        result = auditorAware.getCurrentAuditor();

        // THEN
        assertThat(result).as("No auditor is returned when the user has no identifier")
            .isEmpty();
    }

    @Test
    @DisplayName("When the current user is authenticated, then the auditor is returned")
    void testGetCurrentAuditor_IsAuthenticated() {
        final Authentication authentication;
        final Optional<Long> result;

        // GIVEN
        authentication = new UsernamePasswordAuthenticationToken(userDetails, null);

        given(userDetails.getId()).willReturn(UserConstants.ID);
        given(trustResolver.isAuthenticated(authentication)).willReturn(true);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        result = auditorAware.getCurrentAuditor();

        // THEN
        assertThat(result).as("The authenticated user identifier is returned")
            .contains(UserConstants.ID);
    }

    @Test
    @DisplayName("When the current user is not authenticated, then the auditor is empty")
    void testGetCurrentAuditor_IsNotAuthenticated() {
        final Authentication authentication;
        final Optional<Long> result;

        // GIVEN
        authentication = new UsernamePasswordAuthenticationToken(userDetails, null);

        given(trustResolver.isAuthenticated(authentication)).willReturn(false);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        result = auditorAware.getCurrentAuditor();

        // THEN
        assertThat(result).as("No auditor is returned for an unauthenticated user")
            .isEmpty();
    }

    @Test
    @DisplayName("When the authentication is not of the expected type, then the auditor is empty")
    void testGetCurrentAuditor_IsNotCorrectAuth() {
        final Authentication authentication;
        final Optional<Long> result;

        // GIVEN
        authentication = otherAuthentication;

        given(trustResolver.isAuthenticated(authentication)).willReturn(true);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        result = auditorAware.getCurrentAuditor();

        // THEN
        assertThat(result).as("No auditor is returned for an unsupported authentication type")
            .isEmpty();
    }

    @Test
    @DisplayName("When the principal is not of the expected type, then the auditor is empty")
    void testGetCurrentAuditor_IsNotCorrectDetails() {
        final Authentication authentication;
        final Optional<Long> result;

        // GIVEN
        authentication = new UsernamePasswordAuthenticationToken(otherUserDetails, null);

        given(trustResolver.isAuthenticated(authentication)).willReturn(true);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        result = auditorAware.getCurrentAuditor();

        // THEN
        assertThat(result).as("No auditor is returned for an unsupported principal type")
            .isEmpty();
    }

    @Test
    @DisplayName("When there is no authentication, then the auditor is empty")
    void testGetCurrentAuditor_NoAuthentication() {
        final Optional<Long> result;

        // GIVEN
        SecurityContextHolder.clearContext();

        // WHEN
        result = auditorAware.getCurrentAuditor();

        // THEN
        assertThat(result).as("No auditor is returned without authentication")
            .isEmpty();
    }

}
