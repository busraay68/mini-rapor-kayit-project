package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.LoginRequestDto;
import org.example.miniraporkayit.dto.response.LoginResponseDto;
import org.example.miniraporkayit.entity.KullaniciEntity;
import org.example.miniraporkayit.mapper.KullaniciMapper;
import org.example.miniraporkayit.repository.KullaniciRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KullaniciService {
    private final KullaniciRepository kullaniciRepository;
    private final KullaniciMapper kullaniciMapper;

    @Transactional(readOnly = true)
    public LoginResponseDto girisYap(LoginRequestDto request) {
        String kimlik = request.getKullaniciKoduOrTc().trim();
        KullaniciEntity kullanici = kullaniciRepository
                .findByKullaniciKoduOrTcKimlikNo(kimlik, kimlik)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Kullanıcı kodu / TCKN veya şifre hatalı."));

        if (!request.getSifre().equals(kullanici.getSifre())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Kullanıcı kodu / TCKN veya şifre hatalı.");
        }
        return kullaniciMapper.toLoginResponse(kullanici);
    }

    @Transactional(readOnly = true)
    public LoginResponseDto kullaniciBul(UUID id) {
        return kullaniciRepository.findById(id)
                .map(kullaniciMapper::toLoginResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Oturum kullanıcısı bulunamadı."));
    }

    @Transactional(readOnly = true)
    public KullaniciEntity entityBul(UUID kullaniciId) {
        return kullaniciRepository.findById(kullaniciId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Oturum kullanıcısı bulunamadı."
                ));
    }
}
