package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class LogConstants {

    public final String CONTROLLER_POINTCUT =
            "execution(public * org.example.miniraporkayit.controller..*(..))";

    public final String ISTEK = "REQUEST | {} {}\n    {}\n    İşlem          : {}";
    public final String YANIT = "RESPONSE | {} {}\n    {}\n    Durum          : {}\n    Süre           : {}";
    public final String ISTEK_HATASI = "HTTP_ERROR | {} {}\n    {}\n    Durum          : {}\n    Hata Kodu      : {}\n    Açıklama       : {}\n    Süre           : {}";
    public final String SUNUCU_HATASI = "SYSTEM_ERROR | {} {}\n    {}\n    Durum          : {}\n    Hata Kodu      : {}\n    Hata ID        : {}\n    Neden          : {}\n    Süre           : {}\n    Stack          : {}";
    public final String KULLANICI_FORMATI = "Kullanıcı ID   : %s\n    Kullanıcı Kodu : %s";
    public final String SURE_FORMATI = "%d ms";
    public final String ISTEK_SURESI_ATTRIBUTE = "miniRaporKayit.log.sure";
    public final String KONTROL_KARAKTERLERI = "[\\p{Cntrl}\\p{Zl}\\p{Zp}|]";
    public final String GUVENLI_KARAKTER = "_";
    public final String BILINMIYOR = "-";
}
