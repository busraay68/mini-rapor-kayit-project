package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class LogConstants {

    public final String REQUEST_ID = "requestId";
    public final String REQUEST_ID_HEADER = "X-Request-ID";
    public final String KULLANICI_ID = "kullaniciId";
    public final String KULLANICI_KODU = "kullaniciKodu";
    public final String IP_ADRESI = "ipAdresi";

    public final String ISTEK = "REQUEST  | {} {}";
    public final String YANIT = "RESPONSE | {} {} | Durum: {} | Süre: {} ms";
    public final String TAMAMLANMAYAN_ISTEK = "REQUEST_INCOMPLETE | {} {} | Durum: {} | Süre: {} ms";
    public final String ISTEK_HATASI = "HTTP_ERROR | {} {} | Durum: {} | Hata Kodu: {} | Açıklama: {}";
    public final String SUNUCU_HATASI = "SYSTEM_ERROR | {} {} | Durum: {} | Hata Kodu: {} | Hata ID: {} | Neden: {}\n    Stack: {}";

    public final String MESAJ_ANAHTARI_BULUNAMADI = "MESSAGE_KEY_NOT_FOUND | Anahtar: {} | Dil: {}";

    public final String KONTROL_KARAKTERLERI = "[\\p{Cntrl}\\p{Zl}\\p{Zp}|]";
    public final String GUVENLI_KARAKTER = "_";
    public final String BILINMIYOR = "-";
}
