package com.dms.backend.mapper;

import com.dms.backend.dto.CreateUserRequest;
import com.dms.backend.dto.RoleResponse;
import com.dms.backend.dto.UpdateUserRequest;
import com.dms.backend.dto.UserResponse;
import com.dms.backend.entity.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for {@link User} entity ↔ DTO conversion.
 *
 * <p>The {@code passwordHash} field is never mapped to any response DTO.
 * It is set directly in {@code UserServiceImpl} after BCrypt encoding.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Maps a {@link User} entity to a {@link UserResponse} DTO.
     * Never includes {@code passwordHash}.
     */
    @Mapping(target = "role", source = "user", qualifiedByName = "toRoleResponse")
    @Mapping(target = "dealerId", expression = "java(user.getDealer() != null ? user.getDealer().getId() : null)")
    @Mapping(target = "dealerName", expression = "java(user.getDealer() != null ? user.getDealer().getName() : null)")
    @Mapping(target = "createdAt", expression = "java(user.getCreatedAt() != null ? user.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    UserResponse toResponse(User user);

    /**
     * Maps create request fields to a new {@link User} entity.
     *
     * <p>Security-sensitive and relationship fields are intentionally ignored
     * and must be set by the service layer:
     * <ul>
     *   <li>{@code passwordHash} from BCrypt-encoded request password</li>
     *   <li>{@code role} and {@code dealer} from validated IDs</li>
     * </ul>
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    User toEntity(CreateUserRequest request);

    /**
     * Applies mutable update fields onto an existing user.
     * Null values in the request are ignored.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateUserRequest request, @MappingTarget User user);

    @Named("toRoleResponse")
    default RoleResponse toRoleResponse(User user) {
        if (user.getRole() == null) return null;
        return new RoleResponse(
                user.getRole().getId(),
                user.getRole().getName(),
                user.getRole().getDescription()
        );
    }
}
