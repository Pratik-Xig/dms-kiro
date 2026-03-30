package com.dms.backend.repository;

import com.dms.backend.dto.UserFilterRequest;
import com.dms.backend.entity.QUser;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

/**
 * Module-specific QueryDSL predicate builder for user filtering.
 *
 * <p>This class stays close to repository/query concerns and is intentionally
 * not placed in a generic utility package.
 */
@Component
public class UserPredicateBuilder {

    /**
     * Builds a QueryDSL predicate from {@link UserFilterRequest}.
     * Always excludes soft-deleted users.
     */
    public Predicate build(UserFilterRequest filter) {
        QUser user = QUser.user;
        BooleanBuilder builder = new BooleanBuilder();

        // Soft-delete invariant: list queries must exclude deleted rows.
        builder.and(user.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getRoleId() != null) {
            builder.and(user.role.id.eq(filter.getRoleId()));
        }

        if (filter.getStatus() != null) {
            builder.and(user.status.eq(filter.getStatus()));
        }

        if (filter.getDealerId() != null) {
            builder.and(user.dealer.id.eq(filter.getDealerId()));
        }

        return builder;
    }
}
