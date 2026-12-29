
package com.bernardomg.security.springframework.test.session.unit;

import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.bernardomg.security.springframework.session.SecurityContextHolderUsernameInSessionProvider;
import com.bernardomg.security.springframework.test.user.config.factory.UserConstants;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityContextHolderUsernameInSessionProvider - getCurrentUsername")
class TestSecurityContextHolderUsernameInSessionProvider {

    @Mock
    private Authentication                                 authentication;

    @InjectMocks
    private SecurityContextHolderUsernameInSessionProvider provider;

    @Mock
    private AuthenticationTrustResolver                    trustResolver;

    @Mock
    private UserDetails                                    userDetails;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("When an authenticated user is present, then the username is returned")
    void testGetCurrentUsername() {
        final Optional<String> username;

        // GIVEN
        given(trustResolver.isAuthenticated(authentication)).willReturn(true);
        given(authentication.getPrincipal()).willReturn(userDetails);
        given(userDetails.getUsername()).willReturn(UserConstants.USERNAME);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        username = provider.getCurrentUsername();

        // THEN
        Assertions.assertThat(username)
            .as("When an authenticated user is present, then the username is returned (username)")
            .contains(UserConstants.USERNAME);
    }

    @Test
    @DisplayName("When the user is not authenticated, then the username is empty")
    void testGetCurrentUsername_NotAuthenticated() {
        final Optional<String> username;

        // GIVEN
        given(trustResolver.isAuthenticated(authentication)).willReturn(false);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        username = provider.getCurrentUsername();

        // THEN
        Assertions.assertThat(username)
            .as("When the user is not authenticated, then the username is empty (username)")
            .isEmpty();
    }

    @Test
    @DisplayName("When the principal is not UserDetails, then the username is empty")
    void testGetCurrentUsername_PrincipalIsNotUserDetails() {
        final Optional<String> username;

        // GIVEN
        given(trustResolver.isAuthenticated(authentication)).willReturn(true);
        given(authentication.getPrincipal()).willReturn(UserConstants.USERNAME);

        SecurityContextHolder.getContext()
            .setAuthentication(authentication);

        // WHEN
        username = provider.getCurrentUsername();

        // THEN
        Assertions.assertThat(username)
            .as("When the principal is not UserDetails, then the username is empty (username)")
            .isEmpty();
    }

}
