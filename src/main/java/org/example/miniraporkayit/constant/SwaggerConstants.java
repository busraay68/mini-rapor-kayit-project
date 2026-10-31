package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SwaggerConstants {
    public final String RAPOR_KAYIT_TAG_NAME = "Rapor Kayıt İşlemleri";
    public final String RAPOR_KAYIT_TAG_DESC = "Rapor oluşturma, sorgulama, güncelleme, cevap kayıt, iptal ve tahakkuk kesme süreçleri";

    public final String SORGULA_SUMMARY = "Dinamik Rapor Sorgulama";
    public final String SORGULA_DESC = "Verilen kriterlere göre raporları dinamik olarak filtreler.";
    public final String SORGULA_200 = "Sorgulama Başarılı, rapor listesi getirildi.";
    public final String SORGULA_400 = "Hatalı istek";

    public final String EKLE_SUMMARY = "Yeni Rapor Ekleme";
    public final String EKLE_DESC = "Sisteme yeni bir rapor kaydı oluşturur.";
    public final String EKLE_201 = "Rapor başarıyla oluşturuldu.";
    public final String EKLE_400 = "Geçersiz parametre veya iş kuralı ihlali.";

    public static final String GORUNTULE_SUMMARY = "Rapor Detayını Görüntüle";
    public static final String GORUNTULE_DESC = "ID'si verilen rapor kaydının tüm detaylarını getirir.";
    public static final String GORUNTULE_200 = "Kayıt başarıyla getirildi.";
    public static final String GORUNTULE_404 = "Belirtilen ID ile kayıt bulunamadı.";


    public static final String GUNCELLE_SUMMARY = "Rapor Kaydını Güncelle";
    public static final String GUNCELLE_DESC = "Sadece KAYITLI durumundaki bir raporu günceller.";
    public static final String GUNCELLE_200 = "Kayıt başarıyla güncellendi.";
    public static final String GUNCELLE_400 = "Kayıt güncellenebilir durumda değil veya parametre hatalı.";


    public static final String CEVAP_SUMMARY = "Rapor Cevap Kaydı Ekle";
    public static final String CEVAP_DESC = "Raporun durumunu CEVAPLANDI yapar ve cevap detaylarını ekler. Sadece Teftiş raporlarında geçerlidir.";
    public static final String CEVAP_200 = "Cevap başarıyla kaydedildi.";
    public static final String CEVAP_400 = "Rapor cevaplanmaya uygun değil.";


    public static final String IPTAL_SUMMARY = "Raporu İptal Et";
    public static final String IPTAL_DESC = "KAYITLI durumundaki bir raporu IPTAL durumuna çeker.";
    public static final String IPTAL_200 = "Rapor başarıyla iptal edildi.";
    public static final String IPTAL_400 = "Rapor iptal edilemez (Zaten cevaplanmış, iptal edilmiş veya tahakkuk kesilmiş).";


    public static final String TAHAKKUK_SUMMARY = "Tahakkuk Kes";
    public static final String TAHAKKUK_DESC = "Rapor için bir tahakkuk fiş numarası üretir ve durumunu TAHAKKUK_KESILDI yapar.";
    public static final String TAHAKKUK_200 = "Tahakkuk başarıyla kesildi.";
    public static final String TAHAKKUK_400 = "Bu rapor için daha önce tahakkuk kesilmiş.";
}
