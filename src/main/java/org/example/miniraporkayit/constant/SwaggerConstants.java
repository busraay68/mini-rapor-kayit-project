package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SwaggerConstants {
    public final String RAPOR_KAYIT_TAG_NAME = "Rapor Kayıt İşlemleri";
    public final String RAPOR_KAYIT_TAG_DESC = "Rapor ekleme ve dinamik API uç noktaları";

    public final String SORGULA_SUMMARY = "Dinamik Rapor Sorgulama";
    public final String SORGULA_DESC = "Verilen kriterlere göre raporları dinamik olarak filtreler. Rapor Kayıt No için tam eşleşme aranır.";
    public final String SORGULA_200 = "Sorgulama Başarılı, rapor listesi getirildi.";
    public final String SORGULA_400 = "Hatalı istek";

    public final String EKLE_SUMMARY = "Yeni Rapor Ekleme";
    public final String EKLE_DESC = "Sisteme yeni bir rapor kaydı oluşturur.";
    public final String EKLE_201 = "Rapor başarıyla oluşturuldu.";
    public final String EKLE_400 = "Geçersiz parametre veya iş kuralı ihlali.";
}
