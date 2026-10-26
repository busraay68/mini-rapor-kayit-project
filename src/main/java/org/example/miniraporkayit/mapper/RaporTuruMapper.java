package org.example.miniraporkayit.mapper;
import org.example.miniraporkayit.dto.response.RaporTuruResponseDto;
import org.example.miniraporkayit.entity.RaporTuruEntity;
import org.mapstruct.Mapper;

import java.util.List;
@Mapper(componentModel = "spring")
public interface RaporTuruMapper {
    RaporTuruResponseDto toRaporTuruResponse(RaporTuruEntity entity);
    List<RaporTuruResponseDto> toRaporTuruResponseList(List<RaporTuruEntity> entities);
}
