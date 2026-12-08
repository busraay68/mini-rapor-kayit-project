package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageKeyConstants {

    private final String API_ERROR_PREFIX = "apiErrors.";

    public final String VALIDATION_ACIKLAMA_MAX_LENGTH = "{validation.aciklama.maxLength}";
    public final String VALIDATION_ANA_RAPOR_TURU_ID_REQUIRED = "{validation.anaRaporTuruId.required}";
    public final String VALIDATION_CEVAP_NUMARASI_MAX_LENGTH = "{validation.cevapNumarasi.maxLength}";
    public final String VALIDATION_CEVAP_NUMARASI_REQUIRED = "{validation.cevapNumarasi.required}";
    public final String VALIDATION_CEVAP_TARIHI_FUTURE = "{validation.cevapTarihi.future}";
    public final String VALIDATION_CEVAP_TARIHI_REQUIRED = "{validation.cevapTarihi.required}";
    public final String VALIDATION_DUZENLEME_TARIHI_FUTURE = "{validation.duzenlemeTarihi.future}";
    public final String VALIDATION_DUZENLEME_TARIHI_REQUIRED = "{validation.duzenlemeTarihi.required}";
    public final String VALIDATION_PASSWORD = "{validation.password}";
    public final String VALIDATION_RAPOR_NUMARASI_MAX_LENGTH = "{validation.raporNumarasi.maxLength}";
    public final String VALIDATION_RAPOR_NUMARASI_REQUIRED = "{validation.raporNumarasi.required}";
    public final String VALIDATION_RAPOR_TARIHI_FUTURE = "{validation.raporTarihi.future}";
    public final String VALIDATION_RAPOR_TARIHI_REQUIRED = "{validation.raporTarihi.required}";
    public final String VALIDATION_RAPOR_TURU_ID_REQUIRED = "{validation.raporTuruId.required}";
    public final String VALIDATION_SONUC_MAX_LENGTH = "{validation.sonuc.maxLength}";
    public final String VALIDATION_SONUC_REQUIRED = "{validation.sonuc.required}";
    public final String VALIDATION_TCKN = "{validation.tckn}";
    public final String VALIDATION_UNVAN_REQUIRED = "{validation.unvan.required}";
    public final String VALIDATION_USER_CODE = "{validation.userCode}";
    public final String VALIDATION_VERGI_KODU_ID_REQUIRED = "{validation.vergiKoduId.required}";
    public final String VALIDATION_VKN_LENGTH = "{validation.vknLength}";

    public final String MESSAGE_GECERSIZ_ALAN = "message.gecersiz_alan";
    public final String MESSAGE_GECERSIZ_DEGER = "message.gecersiz_deger";
    public final String MESSAGE_GIRIS_YAPILMAMIS = "message.giris_yapilmamis";
    public final String MESSAGE_TAHAKKUK_BASARILI = "message.tahakkuk_basarili";

    public final String TITLE_BULUNAMADI = "problem.title.bulunamadi";
    public final String TITLE_ERISIM_ENGELLENDI = "problem.title.erisim_engellendi";
    public final String TITLE_GECERSIZ_ISTEK = "problem.title.gecersiz_istek";
    public final String TITLE_HTTP_METOT_DESTEKLENMIYOR = "problem.title.http_metot_desteklenmiyor";
    public final String TITLE_ISLEM_BASARISIZ = "problem.title.islem_basarisiz";
    public final String TITLE_ISLEM_CAKISMASI = "problem.title.islem_cakismasi";
    public final String TITLE_MEDYA_TURU_DESTEKLENMIYOR = "problem.title.medya_turu_desteklenmiyor";
    public final String TITLE_OTURUM_GEREKLI = "problem.title.oturum_gerekli";
    public final String TITLE_SUNUCU_HATASI = "problem.title.sunucu_hatasi";

    public String apiError(String kod) {
        return API_ERROR_PREFIX + kod;
    }
}
