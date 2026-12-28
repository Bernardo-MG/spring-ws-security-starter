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

package com.bernardomg.security.adapter.inbound.jpa.repository.user;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;

import com.bernardomg.pagination.domain.Page;
import com.bernardomg.pagination.domain.Pagination;
import com.bernardomg.pagination.domain.Sorting;
import com.bernardomg.pagination.springframework.SpringPagination;
import com.bernardomg.security.adapter.inbound.jpa.model.user.UserEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.user.UserTokenEntity;
import com.bernardomg.security.domain.user.exception.MissingUsernameException;
import com.bernardomg.security.domain.user.model.UserToken;
import com.bernardomg.security.domain.user.repository.UserTokenRepository;

/**
 * User token repository based on JPA entities.
 *
 * @author Bernardo Mart&iacute;nez Garrido
 */
public final class JpaUserTokenRepository implements UserTokenRepository {

    /**
     * Logger for the class.
     */
    private static final Logger             log = LoggerFactory.getLogger(JpaUserTokenRepository.class);

    private final UserSpringRepository      userSpringRepository;

    /**
     * User token repository.
     */
    private final UserTokenSpringRepository userTokenSpringRepository;

    public JpaUserTokenRepository(final UserTokenSpringRepository userTokenSpringRepo,
            final UserSpringRepository userSpringRepo) {
        super();

        userTokenSpringRepository = Objects.requireNonNull(userTokenSpringRepo);
        userSpringRepository = Objects.requireNonNull(userSpringRepo);
    }

    @Override
    public final Page<UserToken> findAll(final Pagination pagination, final Sorting sorting) {
        final Pageable                                        pageable;
        final org.springframework.data.domain.Page<UserToken> page;
        final Page<UserToken>                                 read;

        log.trace("Finding all tokens with pagination {} and sorting {}", pagination, sorting);

        pageable = SpringPagination.toPageable(pagination, sorting);
        page = userTokenSpringRepository.findAllData(pageable)
            .map(UserTokenEntityMapper::toDomain);

        read = SpringPagination.toPage(page);

        log.trace("Found all tokens with pagination {} and sorting {}", pagination, sorting);

        return read;
    }

    @Override
    public final Collection<UserToken> findAllNotRevoked(final String username, final String scope) {
        final Collection<UserToken> read;

        log.trace("Finding all tokens not revoked for {} in scope {}", username, scope);

        read = userSpringRepository.findByUsername(username)
            .map(user -> userTokenSpringRepository.findAllByUserIdAndScopeAndRevokedFalseOrderById(user.getId(), scope)
                .stream()
                .map(entity -> UserTokenEntityMapper.toDomain(entity, user))
                .toList())
            .orElseGet(List::of);

        log.trace("Found all tokens not revoked for {} in scope {}", username, scope);

        return read;
    }

    @Override
    public final Optional<UserToken> findOne(final String token) {
        final Optional<UserToken> read;

        log.trace("Finding token");

        read = userTokenSpringRepository.findByToken(token)
            .flatMap(entity -> userSpringRepository.findById(entity.getUserId())
                .map(user -> UserTokenEntityMapper.toDomain(entity, user)));

        log.trace("Found token: {}", read.isPresent());

        return read;
    }

    @Override
    public final Optional<UserToken> findOneByScope(final String token, final String scope) {
        final Optional<UserToken> read;

        log.trace("Finding token in scope {}", scope);

        read = userTokenSpringRepository.findDataByTokenAndScope(token, scope)
            .map(UserTokenEntityMapper::toDomain);

        log.trace("Found token in scope {}: {}", scope, read.isPresent());

        return read;
    }

    @Override
    public final UserToken save(final UserToken token) {
        final Optional<UserTokenEntity> existing;
        final Long                      userId;
        final UserTokenEntity           entity;
        final UserTokenEntity           saved;
        final UserToken                 created;

        log.trace("Saving token");

        existing = userTokenSpringRepository.findByToken(token.token());
        userId = userSpringRepository.findByUsername(token.username())
            .map(UserEntity::getId)
            .orElseThrow(() -> {
                log.error("Missing username {}", token.username());
                return new MissingUsernameException(token.username());
            });

        entity = toEntity(token, userId, existing.orElse(null));

        saved = userTokenSpringRepository.save(entity);

        created = UserTokenEntityMapper.toDomain(saved, token);

        log.trace("Saved token");

        return created;
    }

    @Override
    public final Collection<UserToken> saveAll(final Collection<UserToken> tokens) {
        final Collection<UserTokenEntity>  toSave;
        final Collection<UserTokenEntity>  saved;
        final Collection<UserToken>        created;
        final Map<String, Long>            userIdsByUsername;
        final Map<String, UserTokenEntity> existingTokens;
        final Map<String, UserToken>       uniqueTokens;

        log.trace("Saving multiple tokens");

        // TODO: maybe this should go the service
        uniqueTokens = tokens.stream()
            .collect(Collectors.toMap(UserToken::token, t -> t, (first, duplicate) -> first, LinkedHashMap::new));

        userIdsByUsername = loadUserIds(uniqueTokens.values());
        existingTokens = loadTokens(uniqueTokens.keySet());

        toSave = uniqueTokens.values()
            .stream()
            .map(t -> toEntity(t, userIdsByUsername.get(t.username()), existingTokens.get(t.token())))
            .toList();

        saved = userTokenSpringRepository.saveAll(toSave);
        created = saved.stream()
            .map(entity -> UserTokenEntityMapper.toDomain(entity, uniqueTokens.get(entity.getToken())))
            .toList();

        log.trace("Saved {} tokens", created.size());

        return created;
    }

    private final Map<String, UserTokenEntity> loadTokens(final Collection<String> tokenCodes) {
        return userTokenSpringRepository.findAllByTokenIn(tokenCodes)
            .stream()
            .collect(Collectors.toMap(UserTokenEntity::getToken, entity -> entity));
    }

    private final Map<String, Long> loadUserIds(final Collection<UserToken> tokens) {
        final Collection<String> usernames;
        final Map<String, Long>  userIds;

        usernames = tokens.stream()
            .map(UserToken::username)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        userIds = userSpringRepository.findAllByUsernameIn(usernames)
            .stream()
            .collect(Collectors.toMap(UserEntity::getUsername, UserEntity::getId));

        tokens.stream()
            .map(UserToken::username)
            .filter(username -> !userIds.containsKey(username))
            .findFirst()
            .ifPresent(username -> {
                log.error("Missing username {}", username);
                throw new MissingUsernameException(username);
            });

        return userIds;
    }

    private final UserTokenEntity toEntity(final UserToken token, final Long userId, final UserTokenEntity existing) {
        final UserTokenEntity entity;

        entity = Optional.ofNullable(existing)
            .orElseGet(UserTokenEntity::new);
        UserTokenEntityMapper.toEntity(entity, token);
        entity.setUserId(userId);

        return entity;
    }

}
