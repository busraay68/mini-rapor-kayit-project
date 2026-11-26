package org.example.miniraporkayit.exception;

import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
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
            problem.setProperty(ApiConstants.PROBLEM_ALAN_HATALARI, Map.of(ex.getAlan(), ex.getMessage()));
        }
        return ResponseEntity.status(status).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        Map<String, String> alanlar = new LinkedHashMap<>();
        for (FieldError hata : ex.getBindingResult().getFieldErrors()) {
            alanlar.putIfAbsent(hata.getField(),
                    hata.getDefaultMessage() == null ? MessageConstants.GECERSIZ_ALAN : hata.getDefaultMessage());
        }
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, MessageConstants.FORM_ALANLARI_KONTROL, request);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.ALAN_DOGRULAMA);
        if (!alanlar.isEmpty()) problem.setProperty(ApiConstants.PROBLEM_ALAN_HATALARI, alanlar);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        if (ex.isForReturnValue()) {
            ProblemDetail hata = sunucuHatasi(HttpStatus.INTERNAL_SERVER_ERROR,
                    MessageConstants.SUNUCU_HATASI, ExceptionCodeConstants.SUNUCU_CIKTI_DOGRULAMA_HATASI, ex, request);
            return handleExceptionInternal(ex, hata, headers, HttpStatus.INTERNAL_SERVER_ERROR, request);
        }
        Map<String, String> alanlar = new LinkedHashMap<>();
        for (ParameterValidationResult sonuc : ex.getParameterValidationResults()) {
            String alan = sonuc.getMethodParameter().getParameterName();
            if (alan == null || alan.isBlank()) continue;
            for (MessageSourceResolvable hata : sonuc.getResolvableErrors()) {
                alanlar.putIfAbsent(alan,
                        hata.getDefaultMessage() == null ? MessageConstants.GECERSIZ_DEGER : hata.getDefaultMessage());
            }
        }
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, MessageConstants.ISTEK_PARAMETRELERI_KONTROL, request);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.PARAMETRE_DOGRULAMA);
        if (!alanlar.isEmpty()) problem.setProperty(ApiConstants.PROBLEM_ALAN_HATALARI, alanlar);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST,
                MessageConstants.GECERSIZ_JSON, request);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.GECERSIZ_JSON);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST,
                MessageConstants.GECERSIZ_PARAMETRE, request);
        problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.GECERSIZ_PARAMETRE);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> veriButunlugu(DataIntegrityViolationException ex, WebRequest request) {
        String sqlState = sqlStateBul(ex);
        if (POSTGRES_UNIQUE_VIOLATION_SQLSTATE.equals(sqlState)) {
            log.warn(MessageConstants.LOG_BENZERSIZ_CAKISMA, request.getDescription(false));
            ProblemDetail problem = problem(HttpStatus.CONFLICT,
                    MessageConstants.BENZERSIZ_KAYIT_CAKISMASI, request);
            problem.setProperty(ApiConstants.PROBLEM_KOD, ExceptionCodeConstants.BENZERSIZ_KAYIT_CAKISMASI);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }

        ProblemDetail problem = sunucuHatasi(HttpStatus.INTERNAL_SERVER_ERROR,
                MessageConstants.VERITABANI_BUTUNLUK_HATASI, ExceptionCodeConstants.VERITABANI_BUTUNLUK_HATASI, ex, request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ProblemDetail> veritabaniErisimi(DataAccessResourceFailureException ex,
                                                           WebRequest request) {
        ProblemDetail problem = sunucuHatasi(HttpStatus.SERVICE_UNAVAILABLE,
                MessageConstants.VERITABANI_ERISILEMIYOR, ExceptionCodeConstants.VERITABANI_ERISILEMIYOR, ex, request);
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
                MessageConstants.SUNUCU_HATASI, ExceptionCodeConstants.SUNUCU_HATASI, ex, request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            ProblemDetail detay = body instanceof ProblemDetail pd
                    ? pd : problem(status, MessageConstants.SUNUCU_HATASI, request);
            if (detay.getProperties() == null || !detay.getProperties().containsKey(ApiConstants.PROBLEM_HATA_ID)) {
                String hataId = UUID.randomUUID().toString();
                detay.setProperty(ApiConstants.PROBLEM_HATA_ID, hataId);
                log.error(MessageConstants.LOG_MVC_HATA,
                        hataId, status.value(), request.getDescription(false), ex);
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
                : problem(status, MessageConstants.ISTEK_ISLENEMEDI, request);
        if (status.is5xxServerError()) {
            problem.setDetail(MessageConstants.SUNUCU_HATASI);
            if (problem.getProperties() == null || !problem.getProperties().containsKey(ApiConstants.PROBLEM_HATA_ID)) {
                String hataId = UUID.randomUUID().toString();
                problem.setProperty(ApiConstants.PROBLEM_HATA_ID, hataId);
                log.error(MessageConstants.LOG_MVC_5XX,
                        hataId, status.value(), request.getDescription(false));
            }
        }
        if (problem.getInstance() == null) {
            problem.setInstance(URI.create(request.getDescription(false).replaceFirst("^uri=", "")));
        }
        if (problem.getProperties() == null || !problem.getProperties().containsKey(ApiConstants.PROBLEM_KOD)) {
            problem.setProperty(ApiConstants.PROBLEM_KOD, switch (status.value()) {
                case 400 -> ExceptionCodeConstants.GECERSIZ_ISTEK;
                case 401 -> ExceptionCodeConstants.OTURUM_GEREKLI;
                case 403 -> ExceptionCodeConstants.ERISIM_YASAK;
                case 404 -> ExceptionCodeConstants.ENDPOINT_BULUNAMADI;
                case 405 -> ExceptionCodeConstants.HTTP_METOT_DESTEKLENMIYOR;
                case 406 -> ExceptionCodeConstants.YANIT_TURU_DESTEKLENMIYOR;
                case 415 -> ExceptionCodeConstants.ISTEK_MEDYA_TURU_DESTEKLENMIYOR;
                default -> status.is5xxServerError() ? ExceptionCodeConstants.SUNUCU_HATASI : ExceptionCodeConstants.HTTP_HATASI;
            });
        }
        return super.createResponseEntity(problem, headers, status, request);
    }

    private ProblemDetail sunucuHatasi(HttpStatusCode status, String mesaj, String kod,
                                       Exception ex, WebRequest request) {
        String hataId = UUID.randomUUID().toString();
        log.error(MessageConstants.LOG_API_HATA,
                hataId, kod, status.value(), request.getDescription(false), ex);
        ProblemDetail sonuc = problem(status, mesaj, request);
        sonuc.setProperty(ApiConstants.PROBLEM_KOD, kod);
        sonuc.setProperty(ApiConstants.PROBLEM_HATA_ID, hataId);
        return sonuc;
    }

    private ProblemDetail problem(HttpStatusCode status, String mesaj, WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, mesaj);
        problem.setTitle(switch (status.value()) {
            case 400 -> MessageConstants.BASLIK_GECERSIZ_ISTEK;
            case 401 -> MessageConstants.BASLIK_OTURUM_GEREKLI;
            case 403 -> MessageConstants.BASLIK_ERISIM_ENGELLENDI;
            case 404 -> MessageConstants.BASLIK_BULUNAMADI;
            case 405 -> MessageConstants.BASLIK_HTTP_METOT_DESTEKLENMIYOR;
            case 409 -> MessageConstants.BASLIK_ISLEM_CAKISMASI;
            case 415 -> MessageConstants.BASLIK_MEDYA_TURU_DESTEKLENMIYOR;
            default -> status.is5xxServerError() ? MessageConstants.BASLIK_SUNUCU_HATASI : MessageConstants.BASLIK_ISLEM_BASARISIZ;
        });
        String aciklama = request.getDescription(false);
        if (aciklama.startsWith("uri=")) {
            problem.setInstance(URI.create(aciklama.substring(4)));
        }
        return problem;
    }
}
