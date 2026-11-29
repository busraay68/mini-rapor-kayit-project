package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.request.GuncelleRaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporKayitRequestDto;
import org.example.miniraporkayit.dto.response.CevapKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporSorguResponseDto;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RaporKayitMapper {

    @Mapping(source = "raporTuruId", target = "raporTuruId.id")
    @Mapping(source = "vergiKoduId", target = "vergiKoduId.id")
    @Mapping(target = "unvan", ignore = true)
    RaporKayitEntity toRaporKayitEntity(RaporKayitRequestDto request);

    @Mapping(target = "id", source = "entity.id")
    @Mapping(target = "vergiKodu", source = "entity.vergiKoduId.kod")
    @Mapping(target = "vergiAdi", source = "entity.vergiKoduId.ad")
    @Mapping(target = "anaRaporTuruAdi", source = "entity.raporTuruId.anaRaporTuruId.ad")
    @Mapping(target = "raporTuruAdi", source = "entity.raporTuruId.ad")
    @Mapping(target = "cevapKayit", source = "cevapKayit")
    RaporKayitResponseDto toKayitResponse(RaporKayitEntity entity,
                                          CevapKayitResponseDto cevapKayit);

    @Mapping(source = "vergiKoduId.kod", target = "vergiKodu")
    @Mapping(source = "vergiKoduId.ad", target = "vergiAdi")
    @Mapping(source = "raporTuruId.anaRaporTuruId.ad", target = "anaRaporTuruAdi")
    @Mapping(source = "raporTuruId.ad", target = "raporTuruAdi")
    RaporSorguResponseDto toSorguResponseDto(RaporKayitEntity entity);

    List<RaporSorguResponseDto> toSorguResponseList(List<RaporKayitEntity> entities);

    @Mapping(target = "raporTuruId", ignore = true)
    @Mapping(target = "vergiKoduId", ignore = true)
    @Mapping(target = "unvan", ignore = true)
    void updateEntityFromDto(GuncelleRaporKayitRequestDto dto, @MappingTarget RaporKayitEntity entity);
}
