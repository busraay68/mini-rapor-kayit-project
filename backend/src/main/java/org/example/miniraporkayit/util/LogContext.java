package org.example.miniraporkayit.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.experimental.UtilityClass;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.LogConstants;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerMapping;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class LogContext {

    public void baslat(HttpServletRequest request, String requestId) {
        temizle();
        MDC.put(LogConstants.REQUEST_ID, requestId);
        MDC.put(LogConstants.IP_ADRESI, request.getRemoteAddr());
        kullaniciBaglaminiGuncelle(request);
    }

    public void kullaniciBaglaminiGuncelle(HttpServletRequest request) {
        try {
            HttpSession oturum = request.getSession(false);
            if (oturum == null || !(oturum.getAttribute(ApiConstants.OTURUM_KULLANICI_ID) instanceof UUID id)) {
                return;
            }
            Object kod = oturum.getAttribute(ApiConstants.OTURUM_KULLANICI_KODU);
            MDC.put(LogConstants.KULLANICI_ID, id.toString());
            MDC.put(LogConstants.KULLANICI_KODU, kod instanceof String kullaniciKodu
                    ? kullaniciKodu.replaceAll(LogConstants.KONTROL_KARAKTERLERI, LogConstants.GUVENLI_KARAKTER)
                    : LogConstants.BILINMIYOR);
        } catch (IllegalStateException ex) {
            return;
        }
    }

    public void temizle() {
        MDC.remove(LogConstants.REQUEST_ID);
        MDC.remove(LogConstants.KULLANICI_ID);
        MDC.remove(LogConstants.KULLANICI_KODU);
        MDC.remove(LogConstants.IP_ADRESI);
    }

    public String endpoint(HttpServletRequest request) {
        Object pattern = request == null ? null
                : request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern == null ? LogConstants.BILINMIYOR : pattern.toString();
    }

    public String metot(HttpServletRequest request) {
        return request == null ? LogConstants.BILINMIYOR : request.getMethod();
    }

    public long sureHesapla(long baslangic) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - baslangic);
    }
}
