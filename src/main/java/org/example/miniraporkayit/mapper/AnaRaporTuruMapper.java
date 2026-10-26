package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.response.AnaRaporTuruResponseDto;
import org.example.miniraporkayit.entity.AnaRaporTuruEntity;
import org.mapstruct.Mapper;

import java.util.List;
@Mapper(componentModel = "spring")
public interface AnaRaporTuruMapper {
    AnaRaporTuruResponseDto toAnaRaporTuruResponse(AnaRaporTuruEntity entity);
    List<AnaRaporTuruResponseDto> toAnaRaporTuruResponseList(List<AnaRaporTuruEntity> entities);
}
