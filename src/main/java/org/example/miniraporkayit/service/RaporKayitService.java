package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.CevapKayitRequestDto;
import org.example.miniraporkayit.dto.request.GuncelleRaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.dto.response.CevapKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporSorguResponseDto;
import org.example.miniraporkayit.dto.response.TahakkukResponseDto;
import org.example.miniraporkayit.entity.*;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.example.miniraporkayit.mapper.CevapKayitMapper;
import org.example.miniraporkayit.mapper.RaporKayitMapper;
import org.example.miniraporkayit.repository.*;
import org.example.miniraporkayit.specification.RaporKayitSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class RaporKayitService {

    private final RaporKayitRepository raporKayitRepository;
    private final AnaRaporTuruRepository anaRaporTuruRepository;
    private final RaporTuruRepository raporTuruRepository;
    private final VergiKoduRepository vergiKoduRepository;
    private final KullaniciRepository kullaniciRepository;
    private final CevapKayitRepository cevapKayitRepository;
    private final RaporKayitMapper raporKayitMapper;
    private final CevapKayitMapper cevapKayitMapper;
    private final RaporKayitDurumService raporKayitDurumService;

    @Transactional(readOnly = true)
    public Page<RaporSorguResponseDto> raporlariSorgula(RaporSorguRequestDto request, Pageable pageable) {
        if (request.getDuzenlemeTarihiBaslangic() != null && request.getDuzenlemeTarihiBitis() != null &&
                request.getDuzenlemeTarihiBaslangic().isAfter(request.getDuzenlemeTarihiBitis())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Başlangıç tarihi bitiş tarihinden sonra olamaz.");
        }

        return raporKayitRepository.findAll(RaporKayitSpecification.filtrele(request), pageable)
                .map(raporKayitMapper::toSorguResponseDto);
    }

    @Transactional
    public RaporKayitResponseDto raporEkle(RaporKayitRequestDto request) {
        if (bosMu(request.getVergiKimlikNo()) && bosMu(request.getTcKimlikNo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vergi Kimlik No veya T.C. Kimlik No girilmelidir."
            );
        }

        AnaRaporTuruEntity anaRaporTuru = anaRaporTuruBul(request.getAnaRaporTuruId());
        RaporTuruEntity raporTuru = raporTuruBul(request.getRaporTuruId());
        VergiKoduEntity vergiKodu = vergiKoduBul(request.getVergiKoduId());
        KullaniciEntity kullanici = kullaniciBul();

        if (!raporTuru.getAnaRaporTuruId().getId().equals(anaRaporTuru.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Seçilen rapor türü ana rapor türüyle eşleşmiyor."
            );
        }

        RaporKayitEntity raporKayit = raporKayitMapper.toRaporKayitEntity(request);
        raporKayit.setAnaRaporTuruId(anaRaporTuru);
        raporKayit.setRaporTuruId(raporTuru);
        raporKayit.setKullaniciId(kullanici);
        raporKayit.setVergiKoduId(vergiKodu);
        raporKayit.setRaporKayitNo(raporKayitNoOlustur());
        raporKayit.setDurum(DurumEnum.KAYITLI);

        return raporKayitMapper.toKayitResponse(raporKayitRepository.save(raporKayit));
    }

    @Transactional(readOnly = true)
    public RaporKayitResponseDto raporGoruntule(UUID id) {
        return raporKayitMapper.toKayitResponse(raporKayitBul(id));
    }

    @Transactional
    public RaporKayitResponseDto raporGuncelle(UUID id, GuncelleRaporKayitRequestDto request) {
        RaporKayitEntity raporKayit = raporKayitBul(id);
        raporKayitDurumService.guncellenebilirOldugunuDogrula(raporKayit);
        raporKayitMapper.updateEntityFromDto(request, raporKayit);

        return raporKayitMapper.toKayitResponse(raporKayitRepository.save(raporKayit));
    }

    @Transactional
    public CevapKayitResponseDto cevapKayit(UUID id, CevapKayitRequestDto request) {
        RaporKayitEntity raporKayit = raporKayitBul(id);

        if (!"Teftiş Raporu".equalsIgnoreCase(raporKayit.getAnaRaporTuruId().getAd())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cevap kaydı yalnızca Teftiş Raporu için yapılabilir."
            );
        }

        if (raporKayit.getRaporTarihi() != null && request.getCevapTarihi().isBefore(raporKayit.getRaporTarihi())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cevap tarihi rapor tarihinden önce olamaz."
            );
        }

        raporKayitDurumService.durumGecisiniUygula(raporKayit, DurumEnum.CEVAPLANDI);

        CevapKayitEntity cevapKayit = cevapKayitMapper.toCevapKayitEntity(request, raporKayit);
        CevapKayitEntity kaydedilenCevap = cevapKayitRepository.save(cevapKayit);
        raporKayitRepository.save(raporKayit);

        return cevapKayitMapper.toCevapKayitResponse(kaydedilenCevap);
    }

    @Transactional
    public void iptalEt(UUID id) {
        RaporKayitEntity raporKayit = raporKayitBul(id);
        raporKayitDurumService.durumGecisiniUygula(raporKayit, DurumEnum.IPTAL);
        raporKayitRepository.save(raporKayit);
    }

    @Transactional
    public TahakkukResponseDto tahakkukKes(UUID id) {
        RaporKayitEntity raporKayit = raporKayitBul(id);
        String tahakkukFisNo = tahakkukFisNoOlustur();
        raporKayitDurumService.durumGecisiniUygula(raporKayit, DurumEnum.TAHAKKUK_KESILDI);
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rapor bulunamadı."));
    }

    private AnaRaporTuruEntity anaRaporTuruBul(UUID id) {
        return anaRaporTuruRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ana rapor türü bulunamadı."));
    }

    private RaporTuruEntity raporTuruBul(UUID id) {
        return raporTuruRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rapor türü bulunamadı."));
    }

    private VergiKoduEntity vergiKoduBul(UUID id) {
        return vergiKoduRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vergi kodu bulunamadı."));
    }

    private KullaniciEntity kullaniciBul() {
        return kullaniciRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Kayıt oluşturmak için veritabanında en az bir kullanıcı bulunmalıdır."
                ));
    }

    private String raporKayitNoOlustur() {
        String raporKayitNo;

        do {
            raporKayitNo = "RK-" + LocalDate.now().getYear() + "-" +
                    UUID.randomUUID().toString().substring(0, 8).toUpperCase();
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