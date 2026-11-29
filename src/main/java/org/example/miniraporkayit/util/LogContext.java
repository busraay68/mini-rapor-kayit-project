package org.example.miniraporkayit.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.experimental.UtilityClass;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.LogConstants;
import org.springframework.web.servlet.HandlerMapping;

import java.util.UUID;

@UtilityClass
public class LogContext {

    public String kullanici(HttpServletRequest request) {
        String id = LogConstants.BILINMIYOR;
        String kod = LogConstants.BILINMIYOR;
        if (request != null) {
            HttpSession oturum = request.getSession(false);
            if (oturum != null) {
                try {
                    if (oturum.getAttribute(ApiConstants.OTURUM_KULLANICI_ID) instanceof UUID kullaniciId) {
                        id = kullaniciId.toString();
                        if (oturum.getAttribute(ApiConstants.OTURUM_KULLANICI_KODU) instanceof String kullaniciKodu) {
                            kod = kullaniciKodu.replaceAll(LogConstants.KONTROL_KARAKTERLERI,
                                    LogConstants.GUVENLI_KARAKTER);
                        }
                    }
                } catch (IllegalStateException ex) {

                    id = LogConstants.BILINMIYOR;
                    kod = LogConstants.BILINMIYOR;
                }
            }
        }
        return LogConstants.KULLANICI_FORMATI.formatted(id, kod);
    }

    public String endpoint(HttpServletRequest request) {
        Object pattern = request == null ? null
                : request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        return pattern == null ? LogConstants.BILINMIYOR : pattern.toString();
    }

    public String sure(HttpServletRequest request) {
        Object sure = request == null ? null
                : request.getAttribute(LogConstants.ISTEK_SURESI_ATTRIBUTE);
        return sure instanceof String deger ? deger : LogConstants.BILINMIYOR;
    }

    public String metot(HttpServletRequest request) {
        return request == null ? LogConstants.BILINMIYOR : request.getMethod();
    }
}
