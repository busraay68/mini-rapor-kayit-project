package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.constant.MessageConstants;
import org.example.miniraporkayit.constant.RaporConstants;
import org.example.miniraporkayit.dto.request.CevapKayitRequestDto;
import org.example.miniraporkayit.dto.request.GuncelleRaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.dto.response.CevapKayitResponseDto;
import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.dto.response.RaporKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporSorguResponseDto;
import org.example.miniraporkayit.dto.response.TahakkukResponseDto;
import org.example.miniraporkayit.entity.*;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.mapper.RaporKayitMapper;
import org.example.miniraporkayit.repository.RaporKayitRepository;
import org.example.miniraporkayit.query.RaporKayitQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RaporKayitService {
    private final RaporKayitRepository raporKayitRepository;
    private final RaporKayitMapper raporKayitMapper;
    private final RaporKayitDurumService raporKayitDurumService;
    private final AnaRaporTuruService anaRaporTuruService;
    private final RaporTuruService raporTuruService;
    private final VergiKoduService vergiKoduService;
    private final CevapKayitService cevapKayitService;
    private final KimlikService kimlikService;
    private final KullaniciService kullaniciService;

    @Transactional(readOnly = true)
    public Page<RaporSorguResponseDto> raporlariSorgula(RaporSorguRequestDto request, Pageable pageable) {
        LocalDate bugun = LocalDate.now();

        if ((request.getDuzenlemeTarihiBaslangic() != null
                && request.getDuzenlemeTarihiBaslangic().isAfter(bugun))
                || (request.getDuzenlemeTarihiBitis() != null
                && request.getDuzenlemeTarihiBitis().isAfter(bugun))) {
            throw new BusinessRuleException(
                    "Gelecek tarihli raporlar sorgulanamaz."
            );
        }
        if (request.getDuzenlemeTarihiBaslangic() != null
                && request.getDuzenlemeTarihiBitis() != null
                && request.getDuzenlemeTarihiBaslangic().isAfter(request.getDuzenlemeTarihiBitis())) {
            throw new BusinessRuleException(MessageConstants.TARIH_ARALIGI_HATASI);
        }
        if (!RaporConstants.GECERLI_SAYFA_BOYUTLARI.contains(pageable.getPageSize())) {
            throw new BusinessRuleException(
                    MessageConstants.SAYFA_BOYUTU_HATASI
            );
        }

        return raporKayitRepository
                .findAll(RaporKayitQuery.filtrele(request), pageable)
                .map(raporKayitMapper::toSorguResponseDto);
    }
    @Transactional
    public RaporKayitResponseDto raporEkle(RaporKayitRequestDto request, UUID kullaniciId) {
        if (bosMu(request.getVergiKimlikNo()) && bosMu(request.getTcKimlikNo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Vergi Kimlik No veya T.C. Kimlik No girilmelidir.");
        }

        if (request.getRaporTarihi().isAfter(request.getDuzenlemeTarihi())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rapor tarihi düzenleme tarihinden sonra olamaz."
            );
        }

        KullaniciEntity kullanici = kullaniciService.entityBul(kullaniciId);

        AnaRaporTuruEntity anaRaporTuru = anaRaporTuruService.entityBul(request.getAnaRaporTuruId());
        RaporTuruEntity raporTuru = raporTuruService.entityBul(request.getRaporTuruId());
        VergiKoduEntity vergiKodu = vergiKoduService.entityBul(request.getVergiKoduId());
        raporTuruService.uyumlulukDogrula(raporTuru, anaRaporTuru);

        RaporKayitEntity raporKayit = raporKayitMapper.toRaporKayitEntity(request);
        raporKayit.setAnaRaporTuruId(anaRaporTuru);
        raporKayit.setRaporTuruId(raporTuru);
        raporKayit.setVergiKoduId(vergiKodu);
        KimlikResponseDto kimlik = kimlikService.kimlikSorgula(
                request.getVergiKimlikNo(),
                request.getTcKimlikNo()
        );
        raporKayit.setVergiKimlikNo(kimlik.getVergiKimlikNo());
        raporKayit.setTcKimlikNo(kimlik.getTcKimlikNo());
        raporKayit.setUnvan(kimlik.getUnvan());
        raporKayit.setKullaniciId(kullanici);
        raporKayit.setRaporKayitNo(raporKayitNoOlustur());
        raporKayit.setDurum(DurumEnum.KAYITLI);

        return raporKayitMapper.toKayitResponse(raporKayitRepository.save(raporKayit));
    }

    @Transactional(readOnly = true)
    public RaporKayitResponseDto raporGoruntule(UUID id) {
        return raporKayitMapper.toKayitResponse(raporKayitBul(id));
    }


    @Transactional
    public RaporKayitResponseDto raporGuncelle(
            UUID id,
            GuncelleRaporKayitRequestDto request) {

        RaporKayitEntity raporKayit = raporKayitBul(id);
        raporKayitDurumService.guncellenebilirOldugunuDogrula(raporKayit);

        if (bosMu(request.getVergiKimlikNo())
                && bosMu(request.getTcKimlikNo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "VKN veya TCKN girilmelidir."
            );
        }

        AnaRaporTuruEntity anaRaporTuru =
                anaRaporTuruService.entityBul(request.getAnaRaporTuruId());

        RaporTuruEntity raporTuru =
                raporTuruService.entityBul(request.getRaporTuruId());

        VergiKoduEntity vergiKodu =
                vergiKoduService.entityBul(request.getVergiKoduId());

        raporTuruService.uyumlulukDogrula(raporTuru, anaRaporTuru);

        KimlikResponseDto kimlik = kimlikService.kimlikSorgula(
                request.getVergiKimlikNo(),
                request.getTcKimlikNo()
        );

        raporKayitMapper.updateEntityFromDto(request, raporKayit);

        raporKayit.setAnaRaporTuruId(anaRaporTuru);
        raporKayit.setRaporTuruId(raporTuru);
        raporKayit.setVergiKoduId(vergiKodu);
        raporKayit.setVergiKimlikNo(kimlik.getVergiKimlikNo());
        raporKayit.setTcKimlikNo(kimlik.getTcKimlikNo());
        raporKayit.setUnvan(kimlik.getUnvan());

        return raporKayitMapper.toKayitResponse(
                raporKayitRepository.save(raporKayit)
        );
    }

    @Transactional
    public CevapKayitResponseDto cevapKayit(
            UUID id,
            CevapKayitRequestDto request) {

        RaporKayitEntity raporKayit = raporKayitBul(id);

        if (raporKayit.getDurum() != DurumEnum.KAYITLI
                || raporKayit.getCevapKayit() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu rapora cevap kaydı yapılamaz veya daha önce cevap girilmiştir."
            );
        }

        if (!"Teftiş Raporu".equalsIgnoreCase(
                raporKayit.getAnaRaporTuruId().getAd())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cevap kaydı yalnızca Teftiş Raporu için yapılabilir."
            );
        }

        LocalDate cevapTarihi = request.getCevapTarihi();

        if (cevapTarihi == null
                || cevapTarihi.isAfter(LocalDate.now())
                || (raporKayit.getRaporTarihi() != null
                && cevapTarihi.isBefore(raporKayit.getRaporTarihi()))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cevap tarihi, rapor tarihinden önce veya bugünden sonra olamaz."
            );
        }

        CevapKayitResponseDto response =
                cevapKayitService.cevapOlustur(request, raporKayit);

        raporKayitDurumService.durumGecisiniUygula(
                raporKayit,
                DurumEnum.CEVAPLANDI
        );

        raporKayitRepository.save(raporKayit);

        return response;
    }

    @Transactional
    public void iptalEt(UUID id) {
        RaporKayitEntity raporKayit = raporKayitBul(id);

        raporKayitDurumService.guncellenebilirOldugunuDogrula(raporKayit);

        if (raporKayit.getCevapKayit() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cevap kaydı oluşturulmuş rapor iptal edilemez."
            );
        }

        raporKayitDurumService.durumGecisiniUygula(
                raporKayit,
                DurumEnum.IPTAL
        );

        raporKayitRepository.save(raporKayit);
    }

    @Transactional
    public TahakkukResponseDto tahakkukKes(UUID id) {

        RaporKayitEntity raporKayit = raporKayitBul(id);

        raporKayitDurumService.durumGecisiniUygula(raporKayit, DurumEnum.TAHAKKUK_KESILDI);

        String tahakkukFisNo = tahakkukFisNoOlustur();

        raporKayit.setTahakkukFisNo(tahakkukFisNo);

        raporKayitRepository.save(raporKayit);

        return new TahakkukResponseDto(
                id,
                tahakkukFisNo,
                raporKayit.getDurum(),
                "Tahakkuk başarıyla kesildi."
        );
    }

    private RaporKayitEntity raporKayitBul(UUID id) {
        return raporKayitRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, MessageConstants.RAPOR_BULUNAMADI
                ));
    }

    private String raporKayitNoOlustur() {
        String raporKayitNo;
        do {
            raporKayitNo = "RK-" + LocalDate.now().getYear() + "-"
                    + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (raporKayitRepository.existsByRaporKayitNoIgnoreCase(raporKayitNo));
        return raporKayitNo;
    }

    private String tahakkukFisNoOlustur() {
        return "THK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private boolean bosMu(String deger) {
        return deger == null || deger.isBlank();
    }
}