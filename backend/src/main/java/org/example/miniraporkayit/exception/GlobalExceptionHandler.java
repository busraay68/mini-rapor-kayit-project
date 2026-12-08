package org.example.miniraporkayit.exception;

import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.MessageKeyConstants;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.example.miniraporkayit.constant.LogConstants;
import org.example.miniraporkayit.util.LogContext;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
import java.util.UUID;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageSource messageSource;

    private static final String POSTGRES_UNIQUE_VIOLATION_SQLSTATE = "23505";

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ProblemDetail> isKurali(BusinessRuleException ex, WebRequest request) {
        HttpStatus status = switch (ex.getTur()) {
            case DOGRULAMA -> HttpStatus.BAD_REQUEST;
            case BULUNAMADI -> HttpStatus.NOT_FOUND;
            case CAKISMA -> HttpStatus.CONFLICT;
            case YETKISIZ -> HttpStatus.UNAUTHORIZED;
            case YASAK -> HttpStatus.FORBIDDEN;
        };
        ProblemDetail problem = problem(status, ex.getMessage(), request);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ex.getKod());
        if (ex.getAlan() != null) {
            problem.setProperty(ApiConstants.PROBLEM_ALAN_HATALARI, Map.of(ex.getAlan(), problem.getDetail()));
        }
        istemciHatasiLogla(status, ex.getKod(), ex.getMessage(), request);
        return ResponseEntity.status(status).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        Map<String, String> alanlar = new LinkedHashMap<>();
        for (FieldError hata : ex.getBindingResult().getFieldErrors()) {
            alanlar.putIfAbsent(hata.getField(),
                    hata.isBindingFailure() || hata.getDefaultMessage() == null
                            ? mesajCoz(MessageKeyConstants.MESSAGE_GECERSIZ_ALAN) : hata.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.ALAN_DOGRULAMA);
        if (!alanlar.isEmpty()) problem.setProperty(ApiConstants.PROBLEM_ALAN_HATALARI, alanlar);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        if (ex.isForReturnValue()) {
            ProblemDetail hata = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
            hata.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.SUNUCU_CIKTI_DOGRULAMA_HATASI);
            return handleExceptionInternal(ex, hata, headers, HttpStatus.INTERNAL_SERVER_ERROR, request);
        }
        Map<String, String> alanlar = new LinkedHashMap<>();
        for (ParameterValidationResult sonuc : ex.getParameterValidationResults()) {
            String alan = sonuc.getMethodParameter().getParameterName();
            if (alan == null || alan.isBlank()) continue;
            for (MessageSourceResolvable hata : sonuc.getResolvableErrors()) {
                alanlar.putIfAbsent(alan,
                        (hata instanceof FieldError alanHatasi && alanHatasi.isBindingFailure())
                                || hata.getDefaultMessage() == null
                                ? mesajCoz(MessageKeyConstants.MESSAGE_GECERSIZ_DEGER) : hata.getDefaultMessage());
            }
        }
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.PARAMETRE_DOGRULAMA);
        if (!alanlar.isEmpty()) problem.setProperty(ApiConstants.PROBLEM_ALAN_HATALARI, alanlar);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.GECERSIZ_JSON);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.GECERSIZ_PARAMETRE);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> veriButunlugu(DataIntegrityViolationException ex, WebRequest request) {
        String sqlState = sqlStateBul(ex);
        if (POSTGRES_UNIQUE_VIOLATION_SQLSTATE.equals(sqlState)) {
            String kod = ExceptionCodeConstants.BENZERSIZ_KAYIT_CAKISMASI;
            String mesajAnahtari = MessageKeyConstants.apiError(kod);
            istemciHatasiLogla(HttpStatus.CONFLICT, kod, mesajAnahtari, request);
            ProblemDetail problem = problem(HttpStatus.CONFLICT, mesajAnahtari, request);
            problem.setProperty(ApiConstants.PROBLEM_KOD, kod);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }

        ProblemDetail problem = sunucuHatasi(HttpStatus.INTERNAL_SERVER_ERROR,
                ExceptionCodeConstants.VERITABANI_BUTUNLUK_HATASI, ex, request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ProblemDetail> veritabaniErisimi(DataAccessResourceFailureException ex,
                                                           WebRequest request) {
        ProblemDetail problem = sunucuHatasi(HttpStatus.SERVICE_UNAVAILABLE,
                ExceptionCodeConstants.VERITABANI_ERISILEMIYOR, ex, request);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(problem);
    }

    private String sqlStateBul(Throwable hata) {
        for (Throwable neden = hata; neden != null; neden = neden.getCause()) {
            if (neden instanceof SQLException sql) {
                for (SQLException zincir = sql; zincir != null; zincir = zincir.getNextException()) {
                    if (zincir.getSQLState() != null) return zincir.getSQLState();
                }
            }
        }
        return null;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> beklenmeyen(Exception ex, WebRequest request) {
        ProblemDetail problem = sunucuHatasi(HttpStatus.INTERNAL_SERVER_ERROR,
                ExceptionCodeConstants.SUNUCU_HATASI, ex, request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            ProblemDetail detay = body instanceof ProblemDetail pd
                    ? pd : ProblemDetail.forStatus(status);
            if (detay.getProperties() == null || !detay.getProperties().containsKey(ApiConstants.PROBLEM_HATA_ID)) {
                String hataId = UUID.randomUUID().toString();
                detay.setProperty(ApiConstants.PROBLEM_HATA_ID, hataId);
                sunucuHatasiLogla(status, kodBul(detay, status), hataId, ex, request);
            }
            body = detay;
        }
        return super.handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = body instanceof ProblemDetail detay
                ? detay
                : ProblemDetail.forStatus(status);
        if (problem.getInstance() == null) {
            problem.setInstance(URI.create(request.getDescription(false).replaceFirst("^uri=", "")));
        }
        String kod = kodBul(problem, status);
        if (problem.getProperties() == null || !problem.getProperties().containsKey(ApiConstants.PROBLEM_KOD)) {
            problem.setProperty(ApiConstants.PROBLEM_KOD, kod);
        }
        problem.setTitle(baslikCoz(status));
        String mesajAnahtari = MessageKeyConstants.apiError(
                status.is5xxServerError() ? ExceptionCodeConstants.SUNUCU_HATASI : kod);
        problem.setDetail(mesajCoz(mesajAnahtari));
        if (status.is5xxServerError()) {
            if (problem.getProperties() == null || !problem.getProperties().containsKey(ApiConstants.PROBLEM_HATA_ID)) {
                String hataId = UUID.randomUUID().toString();
                problem.setProperty(ApiConstants.PROBLEM_HATA_ID, hataId);
                sunucuHatasiLogla(status, kod, hataId, null, request);
            }
        } else if (status.is4xxClientError()) {
            istemciHatasiLogla(status, kod, mesajAnahtari, request);
        }
        return super.createResponseEntity(problem, headers, status, request);
    }

    private ProblemDetail sunucuHatasi(HttpStatusCode status, String kod,
                                       Exception ex, WebRequest request) {
        String hataId = UUID.randomUUID().toString();
        sunucuHatasiLogla(status, kod, hataId, ex, request);
        ProblemDetail sonuc = problem(status, MessageKeyConstants.apiError(kod), request);
        sonuc.setProperty(ApiConstants.PROBLEM_KOD, kod);
        sonuc.setProperty(ApiConstants.PROBLEM_HATA_ID, hataId);
        return sonuc;
    }

    private String kodBul(ProblemDetail problem, HttpStatusCode status) {
        if (problem.getProperties() != null
                && problem.getProperties().get(ApiConstants.PROBLEM_KOD) instanceof String kod) {
            return kod;
        }
        return switch (status.value()) {
            case 400 -> ExceptionCodeConstants.GECERSIZ_ISTEK;
            case 401 -> ExceptionCodeConstants.OTURUM_GEREKLI;
            case 403 -> ExceptionCodeConstants.ERISIM_YASAK;
            case 404 -> ExceptionCodeConstants.ENDPOINT_BULUNAMADI;
            case 405 -> ExceptionCodeConstants.HTTP_METOT_DESTEKLENMIYOR;
            case 406 -> ExceptionCodeConstants.YANIT_TURU_DESTEKLENMIYOR;
            case 415 -> ExceptionCodeConstants.ISTEK_MEDYA_TURU_DESTEKLENMIYOR;
            default -> status.is5xxServerError() ? ExceptionCodeConstants.SUNUCU_HATASI : ExceptionCodeConstants.HTTP_HATASI;
        };
    }

    private String mesajCoz(String anahtar) {
        return mesajCoz(anahtar, LocaleContextHolder.getLocale());
    }

    private String mesajCoz(String anahtar, Locale locale) {
        String mesaj = messageSource.getMessage(anahtar, null, null, locale);
        if (mesaj != null) {
            return mesaj;
        }
        log.warn(LogConstants.MESAJ_ANAHTARI_BULUNAMADI, anahtar, locale.toLanguageTag());
        return messageSource.getMessage(MessageKeyConstants.TITLE_ISLEM_BASARISIZ, null,
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), locale);
    }

    private void istemciHatasiLogla(HttpStatusCode status, String kod, String mesaj, WebRequest request) {
        HttpServletRequest servletRequest = request instanceof ServletWebRequest webRequest
                ? webRequest.getRequest() : null;
        log.warn(LogConstants.ISTEK_HATASI, LogContext.metot(servletRequest),
                LogContext.endpoint(servletRequest), status.value(), kod,
                mesajCoz(mesaj, Locale.forLanguageTag("tr")));
    }

    private void sunucuHatasiLogla(HttpStatusCode status, String kod, String hataId,
                                   Exception ex, WebRequest request) {
        HttpServletRequest servletRequest = request instanceof ServletWebRequest webRequest
                ? webRequest.getRequest() : null;
        Throwable neden = ex == null ? null : NestedExceptionUtils.getMostSpecificCause(ex);

        log.error(LogConstants.SUNUCU_HATASI, LogContext.metot(servletRequest),
                LogContext.endpoint(servletRequest), status.value(), kod, hataId,
                neden == null ? LogConstants.BILINMIYOR : neden.getClass().getName(),
                neden == null ? LogConstants.BILINMIYOR : Arrays.toString(neden.getStackTrace()));
    }

    private ProblemDetail problem(HttpStatusCode status, String mesaj, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, mesajCoz(mesaj));
        problem.setTitle(baslikCoz(status));
        String aciklama = request.getDescription(false);
        if (aciklama.startsWith("uri=")) {
            problem.setInstance(URI.create(aciklama.substring(4)));
        }
        return problem;
    }

    private String baslikCoz(HttpStatusCode status) {
        return mesajCoz(switch (status.value()) {
            case 400 -> MessageKeyConstants.TITLE_GECERSIZ_ISTEK;
            case 401 -> MessageKeyConstants.TITLE_OTURUM_GEREKLI;
            case 403 -> MessageKeyConstants.TITLE_ERISIM_ENGELLENDI;
            case 404 -> MessageKeyConstants.TITLE_BULUNAMADI;
            case 405 -> MessageKeyConstants.TITLE_HTTP_METOT_DESTEKLENMIYOR;
            case 409 -> MessageKeyConstants.TITLE_ISLEM_CAKISMASI;
            case 415 -> MessageKeyConstants.TITLE_MEDYA_TURU_DESTEKLENMIYOR;
            default -> status.is5xxServerError() ? MessageKeyConstants.TITLE_SUNUCU_HATASI : MessageKeyConstants.TITLE_ISLEM_BASARISIZ;
        });
    }
}
