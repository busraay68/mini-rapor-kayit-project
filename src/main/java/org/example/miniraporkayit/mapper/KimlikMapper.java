package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.entity.KimlikEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface KimlikMapper {

    KimlikResponseDto toResponseDto(KimlikEntity kimlikEntity);

}
