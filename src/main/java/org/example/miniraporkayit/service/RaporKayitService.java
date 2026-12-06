package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;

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
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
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
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public Page<RaporSorguResponseDto> raporlariSorgula(RaporSorguRequestDto request, Pageable pageable) {
        LocalDate bugun = LocalDate.now();

        if (request.getDuzenlemeTarihiBaslangic() != null
                && request.getDuzenlemeTarihiBaslangic().isAfter(bugun)) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.SORGULAMA_BASLANGIC_TARIHI_GELECEK, "duzenlemeTarihiBaslangic", MessageConstants.SORGULAMA_BASLANGIC_TARIHI_GELECEK);
        }
        if (request.getDuzenlemeTarihiBitis() != null
                && request.getDuzenlemeTarihiBitis().isAfter(bugun)) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.SORGULAMA_BITIS_TARIHI_GELECEK, "duzenlemeTarihiBitis", MessageConstants.SORGULAMA_BITIS_TARIHI_GELECEK);
        }
        if (request.getDuzenlemeTarihiBaslangic() != null
                && request.getDuzenlemeTarihiBitis() != null
                && request.getDuzenlemeTarihiBaslangic().isAfter(request.getDuzenlemeTarihiBitis())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.GECERSIZ_TARIH_ARALIGI, "duzenlemeTarihiBitis", MessageConstants.TARIH_ARALIGI_HATASI);
        }
        if (!RaporConstants.GECERLI_SAYFA_BOYUTLARI.contains(pageable.getPageSize())) {
            throw BusinessRuleException.dogrulama(ExceptionCodeConstants.GECERSIZ_SAYFA_BOYUTU, MessageConstants.SAYFA_BOYUTU_HATASI);
        }
        return raporKayitRepository.findAll(RaporKayitQuery.filtrele(request), pageable)
                .map(raporKayitMapper::toSorguResponseDto);
    }

    @Transactional
    public RaporKayitResponseDto raporEkle(RaporKayitRequestDto request, UUID kullaniciId) {
        if (kullaniciId == null) throw BusinessRuleException.yetkisiz(ExceptionCodeConstants.OTURUM_GEREKLI, MessageConstants.OTURUM_ACMANIZ_GEREKIYOR);
        if (bosMu(request.getVergiKimlikNo()) && bosMu(request.getTcKimlikNo())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.KIMLIK_NUMARASI_ZORUNLU, "vergiKimlikNo", MessageConstants.VKN_TCKN_ZORUNLU);
        }
        if (request.getDuzenlemeTarihi() == null
                || request.getDuzenlemeTarihi().isAfter(LocalDate.now())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.GECERSIZ_DUZENLEME_TARIHI, "duzenlemeTarihi", MessageConstants.GECERSIZ_DUZENLEME_TARIHI);
        }

        if (request.getRaporTarihi() == null
                || request.getRaporTarihi().isAfter(LocalDate.now())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.GECERSIZ_RAPOR_TARIHI, "raporTarihi", MessageConstants.GECERSIZ_RAPOR_TARIHI);
        }

        if (request.getRaporTarihi().isAfter(request.getDuzenlemeTarihi())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.RAPOR_TARIHI_SONRA_OLAMAZ, "raporTarihi", MessageConstants.RAPOR_TARIHI_SONRA_OLAMAZ);
        }

        KullaniciEntity kullanici = kullaniciService.entityBul(kullaniciId);

        AnaRaporTuruEntity anaRaporTuru = anaRaporTuruService.entityBul(request.getAnaRaporTuruId());
        RaporTuruEntity raporTuru = raporTuruService.entityBul(request.getRaporTuruId());
        VergiKoduEntity vergiKodu = vergiKoduService.entityBul(request.getVergiKoduId());
        raporTuruService.uyumlulukDogrula(raporTuru, anaRaporTuru);

        RaporKayitEntity raporKayit = raporKayitMapper.toRaporKayitEntity(request);
        raporKayit.setRaporTuruId(raporTuru);
        raporKayit.setVergiKoduId(vergiKodu);
        KimlikResponseDto kimlik = kimlikService.kimlikBelirle(
                request.getVergiKimlikNo(),
                request.getTcKimlikNo(),
                request.getUnvan()
        );
        raporKayit.setVergiKimlikNo(kimlik.getVergiKimlikNo());
        raporKayit.setTcKimlikNo(kimlik.getTcKimlikNo());
        raporKayit.setUnvan(kimlik.getUnvan());
        raporKayit.setKullaniciId(kullanici);
        raporKayit.setRaporKayitNo(raporKayitNoOlustur());
        raporKayit.setDurum(DurumEnum.KAYITLI);

        return raporKayitMapper.toKayitResponse(raporKayitRepository.save(raporKayit), null);
    }

    @Transactional(readOnly = true)
    public RaporKayitResponseDto raporGoruntule(UUID id) {
        RaporKayitEntity raporKayit = raporKayitBul(id);
        return raporKayitMapper.toKayitResponse(raporKayit, cevapKayitService.cevapKaydiGetir(raporKayit));
    }


    @Transactional
    public RaporKayitResponseDto raporGuncelle(
            UUID id,
            GuncelleRaporKayitRequestDto request) {

        RaporKayitEntity raporKayit = raporKayitBul(id);
        raporKayitDurumService.guncellenebilirOldugunuDogrula(raporKayit);

        if (bosMu(request.getVergiKimlikNo())
                && bosMu(request.getTcKimlikNo())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.KIMLIK_NUMARASI_ZORUNLU, "vergiKimlikNo", MessageConstants.VKN_TCKN_ZORUNLU);
        }

        AnaRaporTuruEntity anaRaporTuru =
                anaRaporTuruService.entityBul(request.getAnaRaporTuruId());

        RaporTuruEntity raporTuru =
                raporTuruService.entityBul(request.getRaporTuruId());

        VergiKoduEntity vergiKodu =
                vergiKoduService.entityBul(request.getVergiKoduId());

        raporTuruService.uyumlulukDogrula(raporTuru, anaRaporTuru);

        KimlikResponseDto kimlik = kimlikService.kimlikGuncelle(
                request.getVergiKimlikNo(),
                request.getTcKimlikNo(),
                request.getUnvan()
        );

        raporKayitMapper.updateEntityFromDto(request, raporKayit);

        raporKayit.setRaporTuruId(raporTuru);
        raporKayit.setVergiKoduId(vergiKodu);
        raporKayit.setVergiKimlikNo(kimlik.getVergiKimlikNo());
        raporKayit.setTcKimlikNo(kimlik.getTcKimlikNo());
        raporKayit.setUnvan(kimlik.getUnvan());

        RaporKayitEntity kaydedilenRapor = raporKayitRepository.save(raporKayit);
        return raporKayitMapper.toKayitResponse(
                kaydedilenRapor, cevapKayitService.cevapKaydiGetir(kaydedilenRapor)
        );
    }

    @Transactional
    public CevapKayitResponseDto cevapKayit(
            UUID id,
            CevapKayitRequestDto request) {

        RaporKayitEntity raporKayit = raporKayitBul(id);

        if (cevapKayitService.cevapKaydiVarMi(raporKayit)) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.RAPOR_ZATEN_CEVAPLANDI, MessageConstants.RAPOR_ZATEN_CEVAPLANDI);
        }
        if (raporKayit.getDurum() != DurumEnum.KAYITLI) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.CEVAP_ICIN_RAPOR_DURUMU_UYGUN_DEGIL, MessageConstants.CEVAP_ICIN_RAPOR_DURUMU_UYGUN_DEGIL);
        }

        if (!RaporConstants.TEFTIS_RAPORU_ADI.equalsIgnoreCase(
                raporKayit.getRaporTuruId().getAnaRaporTuruId().getAd())) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.CEVAP_SADECE_TEFIS_RAPORUNA, MessageConstants.CEVAP_SADECE_TEFIS_RAPORUNA);
        }

        LocalDate cevapTarihi = request.getCevapTarihi();

        if (cevapTarihi == null
                || cevapTarihi.isAfter(LocalDate.now())
                || (raporKayit.getRaporTarihi() != null
                && cevapTarihi.isBefore(raporKayit.getRaporTarihi()))) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.GECERSIZ_CEVAP_TARIHI, "cevapTarihi", MessageConstants.GECERSIZ_CEVAP_TARIHI);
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

        if (cevapKayitService.cevapKaydiVarMi(raporKayit)) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.CEVAP_KAYDI_OLAN_RAPOR_IPTAL_EDILEMEZ, MessageConstants.CEVAP_KAYDI_OLAN_RAPOR_IPTAL_EDILEMEZ);
        }
        raporKayitDurumService.iptalEdilebilirOldugunuDogrula(raporKayit);

        raporKayitDurumService.durumGecisiniUygula(
                raporKayit,
                DurumEnum.IPTAL
        );

        raporKayitRepository.save(raporKayit);
    }

    @Transactional
    public TahakkukResponseDto tahakkukKes(UUID id) {
        RaporKayitEntity raporKayit = raporKayitBul(id);
        if (raporKayit.getDurum() == DurumEnum.TAHAKKUK_KESILDI ||
                (raporKayit.getTahakkukFisNo() != null && !raporKayit.getTahakkukFisNo().isBlank())) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.TAHAKKUK_ZATEN_KESILDI, MessageConstants.TAHAKKUK_ZATEN_KESILDI);
        }
        if (raporKayit.getDurum() != DurumEnum.KAYITLI) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.TAHAKKUK_ICIN_RAPOR_DURUMU_UYGUN_DEGIL, MessageConstants.TAHAKKUK_ICIN_RAPOR_DURUMU_UYGUN_DEGIL);
        }
        String tahakkukFisNo = tahakkukFisNoOlustur();
        raporKayitDurumService.durumGecisiniUygula(raporKayit, DurumEnum.TAHAKKUK_KESILDI);
        raporKayit.setTahakkukFisNo(tahakkukFisNo);
        raporKayitRepository.save(raporKayit);
        return new TahakkukResponseDto(id, tahakkukFisNo, raporKayit.getDurum(),
                messageSource.getMessage(MessageConstants.TAHAKKUK_BASARILI, null, LocaleContextHolder.getLocale()));
    }

    private RaporKayitEntity raporKayitBul(UUID id) {
        return raporKayitRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.bulunamadi(ExceptionCodeConstants.RAPOR_BULUNAMADI, MessageConstants.RAPOR_BULUNAMADI));
    }

    private String raporKayitNoOlustur() {
        String raporKayitNo;
        do {
            raporKayitNo = RaporConstants.RAPOR_KAYIT_NO_ONEKI + LocalDate.now().getYear() + "-"
                    + UUID.randomUUID().toString().substring(0, RaporConstants.KISA_UUID_UZUNLUGU).toUpperCase();
        } while (raporKayitRepository.existsByRaporKayitNoIgnoreCase(raporKayitNo));
        return raporKayitNo;
    }

    private String tahakkukFisNoOlustur() {
        return RaporConstants.TAHAKKUK_FIS_NO_ONEKI + UUID.randomUUID().toString().substring(0, RaporConstants.KISA_UUID_UZUNLUGU).toUpperCase();
    }

    private boolean bosMu(String deger) {
        return deger == null || deger.isBlank();
    }
}