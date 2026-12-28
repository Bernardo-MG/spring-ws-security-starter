
package com.bernardomg.security.usecase.test.user.service.unit;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bernardomg.security.domain.user.exception.MissingUserTokenException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.model.UserTokenChange;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokenConstants;
import com.bernardomg.security.usecase.test.user.config.factory.UserTokens;
import com.bernardomg.security.usecase.user.service.SpringUserTokenService;
import com.bernardomg.validation.domain.exception.FieldFailureException;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringUserTokenService - patch")
class TestSpringUserTokenServicePatch {

    @InjectMocks
    private SpringUserTokenService service;

    @Mock
    private UserTokenRepository    userTokenRepository;

    @Test
    @DisplayName("When the token is consumed, then the patch is rejected")
    void testPatch_Consumed() {
        final UserTokenChange  change;
        final ThrowingCallable action;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, null, null);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.consumed()));

        // WHEN
        action = () -> service.patch(change);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The invalid token change is rejected")
            .isInstanceOf(FieldFailureException.class);
    }

    @Test
    @DisplayName("When the expiration date is changed, then the expected token is saved")
    void testPatch_ExpirationChange() {
        final UserTokenChange           change;
        final ArgumentCaptor<UserToken> saved;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, UserTokenConstants.UPDATED_EXPIRATION_DATE, null);
        saved = ArgumentCaptor.forClass(UserToken.class);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.valid()));

        // WHEN
        service.patch(change);

        // THEN
        then(userTokenRepository).should()
            .save(saved.capture());

        Assertions.assertThat(saved.getValue())
            .as("Only the supplied token fields are changed")
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.extended());
    }

    @Test
    @DisplayName("When the supplied expiration date is in the past, then the patch is rejected")
    void testPatch_ExpiredDate() {
        final UserTokenChange  change;
        final ThrowingCallable action;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, UserTokenConstants.EXPIRED_DATE, null);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.valid()));

        // WHEN
        action = () -> service.patch(change);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The invalid token change is rejected")
            .isInstanceOf(FieldFailureException.class);
    }

    @Test
    @DisplayName("When the token is missing, then the patch is rejected")
    void testPatch_Missing() {
        final UserTokenChange  change;
        final ThrowingCallable action;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, null, null);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.empty());

        // WHEN
        action = () -> service.patch(change);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The invalid token change is rejected")
            .isInstanceOf(MissingUserTokenException.class);
    }

    @Test
    @DisplayName("When no fields are supplied, then the expected token is saved")
    void testPatch_NoChanges() {
        final UserTokenChange           change;
        final ArgumentCaptor<UserToken> saved;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, null, null);
        saved = ArgumentCaptor.forClass(UserToken.class);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.valid()));

        // WHEN
        service.patch(change);

        // THEN
        then(userTokenRepository).should()
            .save(saved.capture());

        Assertions.assertThat(saved.getValue())
            .as("Only the supplied token fields are changed")
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.valid());
    }

    @Test
    @DisplayName("When the token is revoked, then the expected token is saved")
    void testPatch_Revoke() {
        final UserTokenChange           change;
        final ArgumentCaptor<UserToken> saved;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, null, true);
        saved = ArgumentCaptor.forClass(UserToken.class);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.valid()));

        // WHEN
        service.patch(change);

        // THEN
        then(userTokenRepository).should()
            .save(saved.capture());

        Assertions.assertThat(saved.getValue())
            .as("Only the supplied token fields are changed")
            .usingRecursiveComparison()
            .isEqualTo(UserTokens.revoked());
    }

    @Test
    @DisplayName("When the token is revoked, then the patch is rejected")
    void testPatch_Revoked() {
        final UserTokenChange  change;
        final ThrowingCallable action;

        // GIVEN
        change = new UserTokenChange(UserTokenConstants.TOKEN, null, null);
        given(userTokenRepository.findOne(UserTokenConstants.TOKEN)).willReturn(Optional.of(UserTokens.revoked()));

        // WHEN
        action = () -> service.patch(change);

        // THEN
        Assertions.assertThatThrownBy(action)
            .as("The invalid token change is rejected")
            .isInstanceOf(FieldFailureException.class);
    }

}
