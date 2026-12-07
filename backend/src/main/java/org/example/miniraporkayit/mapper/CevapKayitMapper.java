package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.request.CevapKayitRequestDto;
import org.example.miniraporkayit.dto.response.CevapKayitResponseDto;
import org.example.miniraporkayit.entity.CevapKayitEntity;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CevapKayitMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "raporKayit", target = "raporKayitId")
    @Mapping(source = "request.sonuc", target = "sonuc")
    CevapKayitEntity toCevapKayitEntity(CevapKayitRequestDto request, RaporKayitEntity raporKayit);

    CevapKayitResponseDto toCevapKayitResponse(CevapKayitEntity entity);

}
