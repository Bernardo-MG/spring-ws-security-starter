
package com.bernardomg.security.springframework.test.web.jwt.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

import com.bernardomg.jwt.encoding.JwtTokenData;
import com.bernardomg.jwt.encoding.TokenDecoder;
import com.bernardomg.security.springframework.test.jwt.config.Tokens;
import com.bernardomg.security.springframework.test.user.config.factory.UserConstants;
import com.bernardomg.security.springframework.userdetails.SecurityUserDetails;
import com.bernardomg.security.springframework.web.jwt.TokenDetailsTokenAuthenticationParser;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("TokenDetailsTokenAuthenticationParser - parse")
class TestTokenDetailsTokenAuthenticationParser {

    @InjectMocks
    private TokenDetailsTokenAuthenticationParser parser;

    @Mock
    private HttpServletRequest                    request;

    @Mock
    private JwtTokenData                          tokenData;

    @Mock
    private TokenDecoder                          tokenDecoder;

    @Test
    @DisplayName("When parsing a token before its start date, then an exception is thrown")
    void testParse_BeforeStartDate() {
        final ThrowingCallable action;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(true);

        // WHEN
        action = () -> parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThatThrownBy(action)
            .as("When parsing a token before its start date, then an exception is thrown (action)")
            .isInstanceOf(BadCredentialsException.class)
            .hasMessage("JWT is not yet valid");
    }

    @Test
    @DisplayName("When parsing an expired token, then an exception is thrown")
    void testParse_ExpiredToken() {
        final ThrowingCallable action;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.isExpired()).thenReturn(true);

        // WHEN
        action = () -> parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThatThrownBy(action).as("When parsing an expired token, then an exception is thrown (action)")
            .isInstanceOf(CredentialsExpiredException.class)
            .hasMessage("Expired JWT");
    }

    @Test
    @DisplayName("When parsing a token with an invalid id, then an exception is thrown")
    void testParse_InvalidId() {
        final ThrowingCallable action;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.permissions()).thenReturn(Map.of());
        when(tokenData.values()).thenReturn(Map.of("id", "invalid"));

        // WHEN
        action = () -> parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThatThrownBy(action).as("When parsing a token with an invalid id, then an exception is thrown (action)")
            .isInstanceOf(BadCredentialsException.class)
            .hasMessage("JWT id claim is invalid")
            .hasCauseInstanceOf(NumberFormatException.class);
    }

    @Test
    @DisplayName("When parsing a token without an id, then the principal id is null")
    void testParse_MissingId() {
        final Authentication authentication;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.permissions()).thenReturn(Map.of());
        when(tokenData.values()).thenReturn(Map.of());

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThat(authentication.getPrincipal()).as("The principal has no ID")
            .asInstanceOf(InstanceOfAssertFactories.type(SecurityUserDetails.class))
            .extracting(SecurityUserDetails::getId)
            .isNull();
    }

    @Test
    @DisplayName("When parsing a token without permissions, then the permissions are empty")
    void testParse_NoPermissions() {
        final Authentication authentication;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.permissions()).thenReturn(Map.of("users", List.of(), "reports", List.of()));

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThat(authentication.getAuthorities()).as(
            "When parsing a token without permissions, then the permissions are empty (authentication get authorities)")
            .isEmpty();
    }

    @Test
    @DisplayName("When parsing a token without a subject, then an exception is thrown")
    void testParse_NoSubject() {
        final ThrowingCallable action;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);

        // WHEN
        action = () -> parser.parse(Tokens.TOKEN, request);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("When parsing a token without a subject, then an exception is thrown (action)")
            .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("When parsing a token with permissions, then the permissions are added")
    void testParse_Permissions() {
        final Authentication authentication;
        final Set<String>    authorities;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.permissions()).thenReturn(Map.of("users", List.of("read", "write"), "reports", List.of("view")));

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        authorities = authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toSet());

        assertThat(authorities)
            .as("When parsing a token with permissions, then the permissions are added (authorities)")
            .containsExactlyInAnyOrder("users:read", "users:write", "reports:view");
    }

    @Test
    @DisplayName("When parsing a token with request details, then the details are added")
    void testParse_RequestDetails() {
        final Authentication authentication;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.permissions()).thenReturn(Map.of());

        when(request.getRemoteAddr()).thenReturn("192.0.2.10");
        when(request.getSession(false)).thenReturn(null);

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThat(authentication.getDetails()).as("The request address and session ID")
            .asInstanceOf(InstanceOfAssertFactories.type(WebAuthenticationDetails.class))
            .extracting(WebAuthenticationDetails::getRemoteAddress, WebAuthenticationDetails::getSessionId)
            .containsExactly("192.0.2.10", null);
    }

    @Test
    @DisplayName("When parsing a token with a valid id, then the id is added to the principal")
    void testParse_ValidId() {
        final Authentication authentication;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.permissions()).thenReturn(Map.of());
        when(tokenData.values()).thenReturn(Map.of("id", UserConstants.ID.toString()));

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThat(authentication.getPrincipal()).as("The principal has the decoded ID")
            .asInstanceOf(InstanceOfAssertFactories.type(SecurityUserDetails.class))
            .extracting(SecurityUserDetails::getId)
            .isEqualTo(UserConstants.ID);
    }

    @Test
    @DisplayName("When parsing a valid token, then the authentication metadata is returned")
    void testParse_ValidToken_Authentication() {
        final Authentication authentication;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.permissions()).thenReturn(Map.of());

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThat(authentication).as(
            "The parsed authentication is authenticated and contains the correct name, no credentials and no authorities")
            .extracting(Authentication::isAuthenticated, Authentication::getCredentials, Authentication::getName,
                value -> value.getAuthorities()
                    .isEmpty())
            .containsExactly(true, null, Tokens.SUBJECT, true);
    }

    @Test
    @DisplayName("When parsing a valid token, then the principal has the decoded username and an empty password")
    void testParse_ValidToken_Principal() {
        final Authentication authentication;

        // GIVEN
        when(tokenDecoder.decode(Tokens.TOKEN)).thenReturn(tokenData);
        when(tokenData.isExpired()).thenReturn(false);
        when(tokenData.isBeforeStart()).thenReturn(false);
        when(tokenData.subject()).thenReturn(Tokens.SUBJECT);
        when(tokenData.permissions()).thenReturn(Map.of());

        // WHEN
        authentication = parser.parse(Tokens.TOKEN, request);

        // THEN
        assertThat(authentication.getPrincipal()).as("The principal has the decoded username and an empty password")
            .asInstanceOf(InstanceOfAssertFactories.type(UserDetails.class))
            .extracting(UserDetails::getUsername, UserDetails::getPassword)
            .containsExactly(Tokens.SUBJECT, "");
    }

}
