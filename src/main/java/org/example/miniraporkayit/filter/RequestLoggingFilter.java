package org.example.miniraporkayit.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.LogConstants;
import org.example.miniraporkayit.util.LogContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String apiYolu = request.getContextPath() + ApiConstants.API_BASE_URL;
        String uri = request.getRequestURI();
        return !uri.equals(apiYolu) && !uri.startsWith(apiYolu + "/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long baslangic = System.nanoTime();
        String requestId = UUID.randomUUID().toString();
        boolean tamamlandi = false;

        try {
            LogContext.baslat(request, requestId);
            response.setHeader(LogConstants.REQUEST_ID_HEADER, requestId);
            filterChain.doFilter(request, response);
            tamamlandi = !isAsyncStarted(request);
        } finally {
            try {
                LogContext.kullaniciBaglaminiGuncelle(request);
                String metot = LogContext.metot(request);
                String endpoint = LogContext.endpoint(request);
                long sure = LogContext.sureHesapla(baslangic);
                if (tamamlandi) {
                    log.info(LogConstants.YANIT, metot, endpoint, response.getStatus(), sure);
                } else {
                    String status = response.isCommitted() ? String.valueOf(response.getStatus()) : LogConstants.BILINMIYOR;
                    log.warn(LogConstants.TAMAMLANMAYAN_ISTEK, metot, endpoint, status, sure);
                }
            } finally {
                LogContext.temizle();
            }
        }
    }
}
