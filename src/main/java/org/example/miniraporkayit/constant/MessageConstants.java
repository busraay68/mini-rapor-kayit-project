
package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MessageConstants {

    public final String TARIH_ARALIGI_HATASI = "Başlangıç tarihi, bitiş tarihinden sonra olamaz.";

    public final String SAYFA_BOYUTU_HATASI = "Sayfa başı kayıt sayısı sadece 10, 25, 50 veya 100 olabilir.";

    public final String RAPOR_BULUNAMADI = "Rapor bulunamadı.";

    public final String KIMLIK_BULUNAMADI = "Kimlik numarasına ait kayıt bulunamadı.";

    public final String VKN_TCKN_ZORUNLU = "VKN veya TCKN girilmelidir.";

    public final String DURUM_GECISI_HATASI = "Bu rapor için istenen durum değişikliği yapılamaz.";

    public final String BEKLENMEYEN_HATA = "İşlem sırasında beklenmeyen bir hata oluştu.";
}
