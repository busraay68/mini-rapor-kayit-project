package org.example.miniraporkayit.constant;

import lombok.experimental.UtilityClass;
import java.util.List;

@UtilityClass
public class RaporConstants {

    public final List<Integer> GECERLI_SAYFA_BOYUTLARI =
            List.of(10, 25, 50, 100);

    public final String TEFTIS_RAPORU_ADI = "Teftiş Raporu";
    public final String RAPOR_KAYIT_NO_ONEKI = "RK-";
    public final String TAHAKKUK_FIS_NO_ONEKI = "THK-";
    public final String RAPOR_SIRALAMA_ALANI = "duzenlemeTarihi";
    public final int KISA_UUID_UZUNLUGU = 8;
}