package org.example.miniraporkayit.exception;

import org.example.miniraporkayit.constant.MessageKeyConstants;


public class BusinessRuleException extends RuntimeException {
    public enum Tur { DOGRULAMA, BULUNAMADI, CAKISMA, YETKISIZ, YASAK }

    private final Tur tur;
    private final String kod;
    private final String alan;

    private BusinessRuleException(Tur tur, String kod, String alan, String mesaj) {
        super(mesaj);
        if (kod == null || kod.isBlank()) throw new IllegalArgumentException("Hata kodu zorunludur.");
        this.tur = tur;
        this.kod = kod;
        this.alan = alan;
    }

    private BusinessRuleException(Tur tur, String kod, String alan) {
        this(tur, kod, alan, MessageKeyConstants.apiError(kod));
    }

    public static BusinessRuleException dogrulama(String kod) {
        return new BusinessRuleException(Tur.DOGRULAMA, kod, null);
    }
    public static BusinessRuleException alan(String kod, String alan) {
        return new BusinessRuleException(Tur.DOGRULAMA, kod, alan);
    }
    public static BusinessRuleException bulunamadi(String kod) {
        return new BusinessRuleException(Tur.BULUNAMADI, kod, null);
    }
    public static BusinessRuleException cakisma(String kod) {
        return new BusinessRuleException(Tur.CAKISMA, kod, null);
    }
    public static BusinessRuleException yetkisiz(String kod) {
        return new BusinessRuleException(Tur.YETKISIZ, kod, null);
    }
    public static BusinessRuleException yetkisiz(String kod, String mesaj) {
        return new BusinessRuleException(Tur.YETKISIZ, kod, null, mesaj);
    }
    public static BusinessRuleException yasak(String kod) {
        return new BusinessRuleException(Tur.YASAK, kod, null);
    }

    public Tur getTur() { return tur; }
    public String getKod() { return kod; }
    public String getAlan() { return alan; }
}
