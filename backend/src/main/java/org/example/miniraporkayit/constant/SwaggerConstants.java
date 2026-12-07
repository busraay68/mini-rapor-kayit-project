package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SwaggerConstants {
    public final String RAPOR_KAYIT_TAG_NAME = "Rapor Kayıt İşlemleri";
    public final String RAPOR_KAYIT_TAG_DESC =
            "Rapor oluşturma, sorgulama, görüntüleme, güncelleme, cevap kaydı, iptal ve tahakkuk işlemleri.";

    public final String SORGULA_SUMMARY = "Rapor Sorgulama";
    public final String SORGULA_DESC = "Raporları belirtilen filtrelere göre sayfalı olarak listeler. " + "Filtre girilmemesi durumunda tüm raporları listeler.";

    public final String SORGULA_200 = "Raporlar başarıyla listelendi.";

    public final String SORGULA_400 = "Geçersiz sorgulama kriteri, tarih aralığı veya sayfa boyutu.";

    public final String EKLE_SUMMARY = "Rapor Oluştur";
    public final String EKLE_DESC = "Kimlik tablosunda kayıtlı olan VKN veya TCKN üzerinden "
            + "kimlik bilgilerini doğrular ve yeni rapor kaydı oluşturur. "
            + "Yeni kimlik kaydı oluşturulmaz.";

    public final String EKLE_201 = "Rapor başarıyla oluşturuldu.";

    public final String EKLE_400 = "Geçersiz rapor bilgileri veya referans seçimi.";
    public final String EKLE_401 = "Oturum açmanız gerekiyor.";

    public final String EKLE_404 = "Belirtilen kimlik kaydı bulunamadı.";

    public final String EKLE_409 = "Benzersiz kayıt alanı çakışması oluştu.";

    public final String GORUNTULE_SUMMARY = "Rapor Detayını Görüntüle";
    public final String GORUNTULE_DESC = "Belirtilen rapor kaydının detaylarını getirir.";
    public final String GORUNTULE_200 = "Rapor detayları başarıyla getirildi.";
    public final String GORUNTULE_404 = "Belirtilen rapor kaydı bulunamadı.";

    public final String GUNCELLE_SUMMARY = "Rapor Kaydını Güncelle";
    public final String GUNCELLE_DESC =
            "Yalnızca KAYITLI durumundaki raporları günceller. "
                    + "Kimlik bilgileri mevcut kimlik kayıtlarından alınır; "
                    + "kimlik tablosunda yeni kişi oluşturulmaz veya mevcut kişi değiştirilmez.";
    public final String GUNCELLE_200 = "Rapor başarıyla güncellendi.";
    public final String GUNCELLE_400 = "Geçersiz güncelleme bilgileri veya referans seçimi.";
    public final String GUNCELLE_404 = "Güncellenecek rapor veya kimlik kaydı bulunamadı.";
    public final String GUNCELLE_409 = "Rapor mevcut durumunda güncellenemez.";

    public final String CEVAP_SUMMARY = "Rapor Cevap Kaydı Oluştur";
    public final String CEVAP_DESC =
            "Yalnızca KAYITLI durumundaki Teftiş Raporları için "
                    + "cevap kaydı oluşturur ve rapor durumunu CEVAPLANDI yapar. "
                    + "Aynı rapora ikinci kez cevap kaydı oluşturulamaz.";

    public final String CEVAP_201 = "Cevap kaydı başarıyla oluşturuldu.";
    public final String CEVAP_400 = "Geçersiz cevap bilgileri veya cevap tarihi.";
    public final String CEVAP_404 = "Cevap kaydı oluşturulacak rapor bulunamadı.";
    public final String CEVAP_409 = "Rapor cevap kaydı için uygun durumda değil " + "veya daha önce cevap kaydı oluşturulmuş.";

    public final String IPTAL_SUMMARY = "Rapor Kaydını İptal Et";
    public final String IPTAL_DESC =
            "Yalnızca KAYITLI durumundaki raporları iptal eder. "
                    + "İptal edilen raporun durumu IPTAL olarak güncellenir.";
    public final String IPTAL_204 = "Rapor başarıyla iptal edildi.";
    public final String IPTAL_400 = "Geçersiz rapor kimliği veya istek parametresi.";
    public final String IPTAL_404 = "İptal edilecek rapor bulunamadı.";
    public final String IPTAL_409 = "Rapor mevcut durumunda iptal edilemez.";

    public final String TAHAKKUK_SUMMARY =
            "Tahakkuk Kes";
    public final String TAHAKKUK_DESC =
            "Yalnızca KAYITLI durumundaki raporlar için "
                    + "bir defaya mahsus tahakkuk fiş numarası üretir "
                    + "ve rapor durumunu TAHAKKUK_KESILDI yapar.";
    public final String TAHAKKUK_200 = "Tahakkuk başarıyla kesildi.";
    public final String TAHAKKUK_400 = "Geçersiz rapor kimliği veya istek parametresi.";
    public final String TAHAKKUK_404 = "Tahakkuk kesilecek rapor bulunamadı.";
    public final String TAHAKKUK_409 =
            "Rapor tahakkuk işlemi için uygun durumda değil "
                    + "veya daha önce tahakkuk kesilmiş.";

    public final String KIMLIK_TAG_NAME = "Kimlik İşlemleri";
    public final String KIMLIK_TAG_DESC = "Veritabanındaki mevcut kimlik kayıtlarını VKN veya TCKN ile sorgular.";

    public final String KIMLIK_SORGULA_SUMMARY =
            "Kimlik Numarası ile Ünvan Sorgulama";
    public final String KIMLIK_SORGULA_DESC =
            "VKN veya TCKN üzerinden mevcut kimlik kaydını sorgular. "
                    + "TCKN ile sorgulamada kayıtlı VKN ve ünvan bilgilerini, "
                    + "VKN ile sorgulamada kayıtlı kimlik bilgilerini döndürür. "
                    + "Yeni kimlik kaydı oluşturmaz.";
    public final String KIMLIK_SORGULA_200 = "Kimlik bilgileri başarıyla getirildi.";
    public final String KIMLIK_SORGULA_400 = "Geçersiz veya eksik VKN/TCKN bilgisi.";
    public final String KIMLIK_SORGULA_404 = "Girilen kimlik numarasına ait kayıt bulunamadı.";
}
