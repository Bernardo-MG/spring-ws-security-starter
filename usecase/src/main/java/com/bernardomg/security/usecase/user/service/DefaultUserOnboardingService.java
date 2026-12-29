/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2023-2025 the original author or authors.
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.security.usecase.user.service;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bernardomg.event.emitter.EventEmitter;
import com.bernardomg.security.domain.event.model.SecurityEventFactory;
import com.bernardomg.security.domain.role.exception.MissingRoleException;
import com.bernardomg.security.domain.role.model.Role;
import com.bernardomg.security.domain.role.repository.RoleRepository;
import com.bernardomg.security.domain.user.event.UserInvitationEvent;
import com.bernardomg.security.domain.user.exception.InvalidTokenException;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.model.User;
import com.bernardomg.security.domain.user.model.UserTokenStatus;
import com.bernardomg.security.domain.user.repository.UserRepository;
import com.bernardomg.security.usecase.password.encrypt.PasswordEncrypter;
import com.bernardomg.security.usecase.password.validation.PasswordResetHasStrongPasswordRule;
import com.bernardomg.security.usecase.token.TokenValidator;
import com.bernardomg.security.usecase.token.UserTokenStore;
import com.bernardomg.security.usecase.user.validation.UserEmailFormatRule;
import com.bernardomg.security.usecase.user.validation.UserEmailNotExistsRule;
import com.bernardomg.security.usecase.user.validation.UserRolesNotDuplicatedRule;
import com.bernardomg.security.usecase.user.validation.UserUsernameNotExistsRule;
import com.bernardomg.validation.validator.FieldRuleValidator;
import com.bernardomg.validation.validator.Validator;

import jakarta.transaction.Transactional;

/**
 * Default user activation service.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 *
 */
@Transactional
public final class DefaultUserOnboardingService implements UserOnboardingService {

    /**
     * Logger for the class.
     */
    private static final Logger     log = LoggerFactory.getLogger(DefaultUserOnboardingService.class);

    /**
     * Event emitter.
     */
    private final EventEmitter      eventEmitter;

    /**
     * Password encoder.
     */
    private final PasswordEncrypter passwordEncrypter;

    /**
     * Role repository.
     */
    private final RoleRepository    roleRepository;

    /**
     * Token processor.
     */
    private final UserTokenStore    tokenStore;

    private final TokenValidator    tokenValidator;

    /**
     * User repository.
     */
    private final UserRepository    userRepository;

    /**
     * User activation validator.
     */
    private final Validator<String> validatorActivate;

    /**
     * User registration validator.
     */
    private final Validator<User>   validatorInvite;

    public DefaultUserOnboardingService(final UserRepository userRepo, final RoleRepository roleRepo,
            final PasswordEncrypter passEncrypt, final UserTokenStore tStore, final TokenValidator tValidator,
            final EventEmitter eventEmit) {
        super();

        userRepository = Objects.requireNonNull(userRepo);
        roleRepository = Objects.requireNonNull(roleRepo);
        passwordEncrypter = Objects.requireNonNull(passEncrypt);
        tokenStore = Objects.requireNonNull(tStore);
        tokenValidator = Objects.requireNonNull(tValidator);
        eventEmitter = Objects.requireNonNull(eventEmit);

        validatorActivate = new FieldRuleValidator<>(new PasswordResetHasStrongPasswordRule());
        validatorInvite = new FieldRuleValidator<>(new UserEmailFormatRule(), new UserRolesNotDuplicatedRule(),
            new UserEmailNotExistsRule(userRepo), new UserUsernameNotExistsRule(userRepository));
    }

    @Override
    public final User activateUser(final String token, final String password) {
        final String username;
        final User   user;
        final User   saved;
        final String encodedPassword;

        log.trace("Activating new user");

        // Validate token
        tokenValidator.validate(token);

        // Validate password
        validatorActivate.validate(password.trim());

        // Acquire username
        username = tokenStore.getUsername(token);

        log.debug("Activating new user {}", username);

        user = userRepository.findOne(username)
            .orElseThrow(() -> {
                log.error("Missing user {}", username);
                throw new MissingUsernameException(username);
            });

        // TODO: validate somehow that it is actually a new user
        user.checkStatus();

        encodedPassword = passwordEncrypter.encrypt(password.trim());
        tokenStore.consumeToken(token);
        saved = userRepository.activate(username, encodedPassword);

        log.trace("Activated new user {}", username);

        return saved;
    }

    @Override
    public final User inviteUser(final User user) {
        final User                toCreate;
        final User                created;
        final String              token;
        final UserInvitationEvent userInvitationEvent;
        final String              encodedPassword;

        log.trace("Inviting new user {} with email {} and name {}", user.username(), user.email(), user.name());

        user.roles()
            .stream()
            .map(Role::name)
            .filter(name -> !roleRepository.exists(name))
            .findFirst()
            .ifPresent(name -> {
                log.error("Missing role {}", name);
                throw new MissingRoleException(name);
            });

        toCreate = User.newUser(user.username()
            .trim()
            .toLowerCase(),
            user.email()
                .trim()
                .toLowerCase(),
            user.name()
                .trim()
                .toLowerCase(),
            user.roles());

        validatorInvite.validate(toCreate);

        encodedPassword = passwordEncrypter.encrypt("");
        created = userRepository.save(toCreate, encodedPassword);

        // Register new token for activation
        token = tokenStore.createToken(created.username());

        userInvitationEvent = SecurityEventFactory.userInvitation(created, token);
        eventEmitter.emit(userInvitationEvent);

        log.trace("Invited new user {} with email {} and name {}", created.username(), created.email(), user.name());

        return created;
    }

    @Override
    public final UserTokenStatus validateToken(final String token) {
        final UserTokenStatus status;
        String                username;
        boolean               valid;

        log.trace("Validating user activation token");

        try {
            // TODO: maybe return a boolean instead of throwing an exception
            tokenValidator.validate(token);
            valid = true;
        } catch (final InvalidTokenException ex) {
            valid = false;
        }

        try {
            username = tokenStore.getUsername(token);
        } catch (final InvalidTokenException ex) {
            username = "";
        }

        status = new UserTokenStatus(username, valid);

        log.trace("Validated user activation token with status {}", status);

        return status;
    }

}
