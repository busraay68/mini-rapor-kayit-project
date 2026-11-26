package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.dto.request.LoginRequestDto;
import org.example.miniraporkayit.dto.response.LoginResponseDto;
import org.example.miniraporkayit.entity.KullaniciEntity;
import org.example.miniraporkayit.mapper.KullaniciMapper;
import org.example.miniraporkayit.repository.KullaniciRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KullaniciService {

    private final KullaniciRepository kullaniciRepository;
    private final KullaniciMapper kullaniciMapper;

    @Transactional(readOnly = true)
    public LoginResponseDto girisYap(LoginRequestDto request) {
        String kullaniciKodu = request.getKullaniciKodu().trim();

        KullaniciEntity kullanici = kullaniciRepository.findByKullaniciKodu(kullaniciKodu)
                .orElseThrow(() -> BusinessRuleException.yetkisiz(ExceptionCodeConstants.GIRIS_BILGILERI_GECERSIZ, MessageConstants.GIRIS_BILGILERI_GECERSIZ));

        if (!request.getSifre().equals(kullanici.getSifre())) {
            throw BusinessRuleException.yetkisiz(ExceptionCodeConstants.GIRIS_BILGILERI_GECERSIZ, MessageConstants.GIRIS_BILGILERI_GECERSIZ);
        }

        return kullaniciMapper.toLoginResponse(kullanici);
    }

    @Transactional(readOnly = true)
    public LoginResponseDto kullaniciBul(UUID id) {
        return kullaniciRepository.findById(id)
                .map(kullaniciMapper::toLoginResponse)
                .orElseThrow(() -> BusinessRuleException.yetkisiz(ExceptionCodeConstants.OTURUM_KULLANICISI_BULUNAMADI, MessageConstants.OTURUM_KULLANICISI_BULUNAMADI));
    }

    @Transactional(readOnly = true)
    public KullaniciEntity entityBul(UUID kullaniciId) {
        return kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> BusinessRuleException.yetkisiz(ExceptionCodeConstants.OTURUM_KULLANICISI_BULUNAMADI, MessageConstants.OTURUM_KULLANICISI_BULUNAMADI));
    }
}
