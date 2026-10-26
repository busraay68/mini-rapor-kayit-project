package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.request.CevapKayitRequestDto;
import org.example.miniraporkayit.dto.response.CevapKayitResponseDto;
import org.example.miniraporkayit.entity.CevapKayitEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
@Mapper(componentModel = "spring")
public interface CevapKayitMapper {
    @Mapping(source = "raporKayitId", target = "raporKayitId.id")
    CevapKayitEntity toCevapKayitEntity(CevapKayitRequestDto request);
    CevapKayitResponseDto toCevapKayitResponse(CevapKayitEntity entity);

    List<CevapKayitResponseDto> toCevapKayitResponseList(List<CevapKayitEntity> entities);
}
