package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.response.VergiKoduResponseDto;
import org.example.miniraporkayit.entity.VergiKoduEntity;
import org.mapstruct.Mapper;

import java.util.List;
@Mapper(componentModel = "spring")
public interface VergiKoduMapper {
    VergiKoduResponseDto toVergiKoduResponse(VergiKoduEntity entity);
    List<VergiKoduResponseDto> toVergiKoduResponseList(List<VergiKoduEntity> entities);
}
