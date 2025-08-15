package com.example.MediaSecureAPI.mapper;

import com.example.MediaSecureAPI.domain.AdminUserCreateRequest;
import com.example.MediaSecureAPI.domain.dtos.AdminUserCreateRequestDto;
import com.example.MediaSecureAPI.domain.dtos.AdminUserDto;
import com.example.MediaSecureAPI.domain.entity.AdminUser;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AdminMapper {

    AdminUserDto toAdminUserDto(AdminUser adminUser);

    AdminUserCreateRequest toAdminUserCreateRequest(AdminUserCreateRequestDto adminUserCreateRequestDto);

}
