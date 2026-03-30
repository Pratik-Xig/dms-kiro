package com.dms.backend.mapper;

import com.dms.backend.dto.CreateDealerRequest;
import com.dms.backend.dto.DealerResponse;
import com.dms.backend.dto.UpdateDealerRequest;
import com.dms.backend.entity.Dealer;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for Dealer entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface DealerMapper {

    @Mapping(target = "createdAt", expression = "java(dealer.getCreatedAt() != null ? dealer.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    DealerResponse toResponse(Dealer dealer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Dealer toEntity(CreateDealerRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateDealerRequest request, @MappingTarget Dealer dealer);
}
