
package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ApiConstants {

    public final String API_BASE_URL = "/api";

    public final String RAPORLAR = "/raporlar";
    public final String SORGULA = "/sorgula";
    public final String KIMLIK = "/kimlik";

    public final String OTURUM = "/oturum";
    public final String GIRIS = "/giris";
    public final String CIKIS = "/cikis";
    public final String AKTIF_KULLANICI = "/aktif-kullanici";
    public final String OTURUM_KULLANICI_ID = "kullaniciId";
    public final String OTURUM_KULLANICI_KODU = "kullaniciKodu";
    public final String CORS_ORIGIN = "http://localhost:4200";
    public final String RAPOR_ID = "/{id}";
    public final String RAPOR_CEVAP = "/{id}/cevap";
    public final String RAPOR_IPTAL = "/{id}/iptal";
    public final String RAPOR_TAHAKKUK = "/{id}/tahakkuk";
    public final String PROBLEM_KOD = "kod";
    public final String PROBLEM_ALAN_HATALARI = "alanHatalari";
    public final String PROBLEM_HATA_ID = "hataId";

    public final String REFERANS = "/referans";
    public final String ANA_RAPOR_TURLERI = "/ana-rapor-turleri";
    public final String RAPOR_TURLERI = "/rapor-turleri";
    public final String VERGI_KODLARI = "/vergi-kodlari";
}
