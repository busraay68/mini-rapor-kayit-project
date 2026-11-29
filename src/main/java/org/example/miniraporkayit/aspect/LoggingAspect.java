package org.example.miniraporkayit.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.miniraporkayit.constant.LogConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.example.miniraporkayit.util.LogContext;
import org.example.miniraporkayit.dto.response.LoginResponseDto;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around(LogConstants.CONTROLLER_POINTCUT)
    public Object logla(ProceedingJoinPoint joinPoint) throws Throwable {
        if (!(RequestContextHolder.getRequestAttributes()
                instanceof ServletRequestAttributes attributes)) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        String metot = LogContext.metot(request);
        String endpoint = LogContext.endpoint(request);
        String kullanici = LogContext.kullanici(request);

        log.info(LogConstants.ISTEK, metot, endpoint, kullanici, joinPoint.getSignature().getName());
        long baslangic = System.nanoTime();
        Object sonuc;
        try {
            sonuc = joinPoint.proceed();
        } catch (Throwable hata) {
            request.setAttribute(LogConstants.ISTEK_SURESI_ATTRIBUTE, sureHesapla(baslangic));
            throw hata;
        }

        int status = sonuc instanceof ResponseEntity<?> response
                ? response.getStatusCode().value()
                : HttpStatus.OK.value();

        if (sonuc instanceof LoginResponseDto) {
            kullanici = LogContext.kullanici(request);
        }
        log.info(LogConstants.YANIT, metot, endpoint, kullanici, status, sureHesapla(baslangic));
        return sonuc;
    }

    private String sureHesapla(long baslangic) {
        return LogConstants.SURE_FORMATI.formatted(
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - baslangic));
    }
}
