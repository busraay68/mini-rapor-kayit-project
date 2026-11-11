package org.example.miniraporkayit.mapper;

import org.example.miniraporkayit.dto.response.LoginResponseDto;
import org.example.miniraporkayit.entity.KullaniciEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface KullaniciMapper {
    LoginResponseDto toLoginResponse(KullaniciEntity entity);
}
