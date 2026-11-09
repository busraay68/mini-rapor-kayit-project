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

    public final String GORUNTULE_SUMMARY = "Rapor Detayını Görüntüle";
    public final String GORUNTULE_DESC = "ID'si verilen rapor kaydının tüm detaylarını getirir.";
    public final String GORUNTULE_200 = "Kayıt başarıyla getirildi.";
    public final String GORUNTULE_404 = "Belirtilen ID ile kayıt bulunamadı.";


    public final String GUNCELLE_SUMMARY = "Rapor Kaydını Güncelle";
    public final String GUNCELLE_DESC = "Sadece KAYITLI durumundaki bir raporu günceller.";
    public final String GUNCELLE_200 = "Kayıt başarıyla güncellendi.";
    public final String GUNCELLE_400 = "Kayıt güncellenebilir durumda değil veya parametre hatalı.";


    public final String CEVAP_SUMMARY = "Rapor Cevap Kaydı Ekle";
    public final String CEVAP_DESC = "Raporun durumunu CEVAPLANDI yapar ve cevap detaylarını ekler. Sadece Teftiş raporlarında geçerlidir.";
    public final String CEVAP_200 = "Cevap başarıyla kaydedildi.";
    public final String CEVAP_400 = "Rapor cevaplanmaya uygun değil.";


    public final String IPTAL_SUMMARY = "Raporu İptal Et";
    public final String IPTAL_DESC = "KAYITLI durumundaki bir raporu IPTAL durumuna çeker.";
    public final String IPTAL_200 = "Rapor başarıyla iptal edildi.";
    public final String IPTAL_400 = "Rapor iptal edilemez (Zaten cevaplanmış, iptal edilmiş veya tahakkuk kesilmiş).";


    public final String TAHAKKUK_SUMMARY = "Tahakkuk Kes";
    public final String TAHAKKUK_DESC = "Rapor için bir tahakkuk fiş numarası üretir ve durumunu TAHAKKUK_KESILDI yapar.";
    public final String TAHAKKUK_200 = "Tahakkuk başarıyla kesildi.";
    public final String TAHAKKUK_400 = "Bu rapor için daha önce tahakkuk kesilmiş.";

    public final String KIMLIK_TAG_NAME = "Kimlik İşlemleri";
    public final String KIMLIK_TAG_DESC = "VKN veya TCKN üzerinden unvan sorgulama API'leri";

    public final String KIMLIK_SORGULA_SUMMARY = "Kimlik Numarası ile Unvan Sorgulama";
    public final String KIMLIK_SORGULA_DESC = "Verilen Vergi Kimlik No (VKN) veya TC Kimlik No (TCKN) parametresine göre eşleşen unvanı döner.";
    public final String KIMLIK_SORGULA_200 = "Unvan başarıyla bulundu.";
    public final String KIMLIK_SORGULA_400 = "Geçersiz veya eksik kimlik parametresi (10 haneli VKN veya 11 haneli TCKN girilmelidir).";
    public final String KIMLIK_SORGULA_404 = "Verilen kimlik numarasına ait sistemde kayıt bulunamadı.";
}
