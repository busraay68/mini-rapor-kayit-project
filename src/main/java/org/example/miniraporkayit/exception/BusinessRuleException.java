package org.example.miniraporkayit.exception;

import org.example.miniraporkayit.constant.MessageConstants;

public class BusinessRuleException extends RuntimeException {
    public enum Tur { DOGRULAMA, BULUNAMADI, CAKISMA, YETKISIZ, YASAK }

    private final Tur tur;
    private final String kod;
    private final String alan;

    private BusinessRuleException(Tur tur, String kod, String alan, String mesaj) {
        super(mesaj);
        if (kod == null || kod.isBlank()) throw new IllegalArgumentException(MessageConstants.HATA_KODU_ZORUNLU);
        this.tur = tur;
        this.kod = kod;
        this.alan = alan;
    }

    public static BusinessRuleException dogrulama(String kod, String mesaj) {
        return new BusinessRuleException(Tur.DOGRULAMA, kod, null, mesaj);
    }
    public static BusinessRuleException alan(String kod, String alan, String mesaj) {
        return new BusinessRuleException(Tur.DOGRULAMA, kod, alan, mesaj);
    }
    public static BusinessRuleException bulunamadi(String kod, String mesaj) {
        return new BusinessRuleException(Tur.BULUNAMADI, kod, null, mesaj);
    }
    public static BusinessRuleException cakisma(String kod, String mesaj) {
        return new BusinessRuleException(Tur.CAKISMA, kod, null, mesaj);
    }
    public static BusinessRuleException yetkisiz(String kod, String mesaj) {
        return new BusinessRuleException(Tur.YETKISIZ, kod, null, mesaj);
    }
    public static BusinessRuleException yasak(String kod, String mesaj) {
        return new BusinessRuleException(Tur.YASAK, kod, null, mesaj);
    }

    public Tur getTur() { return tur; }
    public String getKod() { return kod; }
    public String getAlan() { return alan; }
}