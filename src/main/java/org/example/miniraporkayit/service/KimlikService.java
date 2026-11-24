
package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.constant.MessageConstants;
import org.example.miniraporkayit.dto.request.KimlikRequestDto;
import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.entity.KimlikEntity;
import org.example.miniraporkayit.mapper.KimlikMapper;
import org.example.miniraporkayit.repository.KimlikRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KimlikService {

    private final KimlikRepository kimlikRepository;
    private final KimlikMapper kimlikMapper;

    public KimlikResponseDto getUnvanByKimlikNo(
            KimlikRequestDto request) {

        return kimlikSorgula(
                request.getVergiKimlikNo(),
                request.getTcKimlikNo()
        );
    }

    public KimlikResponseDto kimlikSorgula(String vkn, String tckn) {

        boolean vknVar = vkn != null && !vkn.isBlank();
        boolean tcknVar = tckn != null && !tckn.isBlank();

        if (!vknVar && !tcknVar) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    MessageConstants.VKN_TCKN_ZORUNLU
            );
        }

        Optional<KimlikEntity> vknKaydi = vknVar
                ? kimlikRepository.findByVergiKimlikNo(vkn)
                : Optional.empty();

        Optional<KimlikEntity> tcknKaydi = tcknVar
                ? kimlikRepository.findByTcKimlikNo(tckn)
                : Optional.empty();

        if (vknVar && tcknVar
                && vknKaydi.isPresent()
                && tcknKaydi.isPresent()
                && !vknKaydi.get().getId().equals(tcknKaydi.get().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "VKN ve TCKN aynı kimlik kaydına ait değil."
            );
        }

        KimlikEntity kimlik = vknKaydi
                .or(() -> tcknKaydi)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        MessageConstants.KIMLIK_BULUNAMADI
                ));

        if (tcknVar && !vknVar
                && (kimlik.getVergiKimlikNo() == null
                || kimlik.getVergiKimlikNo().isBlank())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "TCKN bulunan kimlik kaydında VKN zorunludur."
            );
        }

        return kimlikMapper.toResponseDto(kimlik);
    }
}
