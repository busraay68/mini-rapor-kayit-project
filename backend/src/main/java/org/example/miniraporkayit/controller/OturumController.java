package org.example.miniraporkayit.controller;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageKeyConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.LoginRequestDto;
import org.example.miniraporkayit.dto.response.LoginResponseDto;
import org.example.miniraporkayit.service.KullaniciService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.constant.ApiConstants;
import java.util.UUID;

@CrossOrigin(origins = ApiConstants.CORS_ORIGIN)
@RestController
@RequestMapping(ApiConstants.API_BASE_URL + ApiConstants.OTURUM)
@RequiredArgsConstructor
public class OturumController {
    private final KullaniciService kullaniciService;

    @PostMapping(ApiConstants.GIRIS)
    public LoginResponseDto giris
            (@Valid @RequestBody LoginRequestDto request,
             HttpServletRequest servletRequest) {
        LoginResponseDto kullanici = kullaniciService.girisYap(request);
        HttpSession oturum = servletRequest.getSession(true);
        servletRequest.changeSessionId();
        oturum.setAttribute(ApiConstants.OTURUM_KULLANICI_ID, kullanici.getId());
        oturum.setAttribute(ApiConstants.OTURUM_KULLANICI_KODU, kullanici.getKullaniciKodu());
        return kullanici;
    }

    @GetMapping(ApiConstants.AKTIF_KULLANICI)
    public LoginResponseDto aktifKullanici(@SessionAttribute(name = ApiConstants.OTURUM_KULLANICI_ID, required = false) UUID kullaniciId) {
        if (kullaniciId == null) {
            throw BusinessRuleException.yetkisiz(ExceptionCodeConstants.OTURUM_GEREKLI, MessageKeyConstants.MESSAGE_GIRIS_YAPILMAMIS);
        }
        return kullaniciService.kullaniciBul(kullaniciId);
    }

    @PostMapping(ApiConstants.CIKIS)
    public ResponseEntity<Void> cikis(HttpServletRequest request) {
        HttpSession oturum = request.getSession(false);
        if (oturum != null) oturum.invalidate();
        return ResponseEntity.noContent().build();
    }
}
