package com.dms.backend.repository;

import com.dms.backend.dto.DealerFilterRequest;
import com.dms.backend.entity.QDealer;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

/**
 * Module-specific QueryDSL predicate builder for dealer filtering.
 */
@Component
public class DealerPredicateBuilder {

    public Predicate build(DealerFilterRequest filter) {
        QDealer dealer = QDealer.dealer;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(dealer.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getStatus() != null) {
            builder.and(dealer.status.eq(filter.getStatus()));
        }

        return builder;
    }
}
