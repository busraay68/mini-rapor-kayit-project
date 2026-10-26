package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.request.RaporKayitRequestDto;
import org.example.miniraporkayit.dto.response.RaporKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporSorguResponseDto;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RaporKayitMapper {

    @Mapping(source = "raporTuruId", target = "raporTuruId.id" )
    @Mapping(source = "vergiKoduId", target = "vergiKoduId.id" )
    RaporKayitEntity toRaporKayitEntity(RaporKayitRequestDto request);
    RaporKayitResponseDto toKayitResponse(RaporKayitEntity entity);

    RaporSorguResponseDto toSorguResponse(RaporKayitEntity entity);

    List<RaporKayitResponseDto> toSorguResponseList(List<RaporKayitEntity> entities);
}
