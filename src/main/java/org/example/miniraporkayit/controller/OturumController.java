package org.example.miniraporkayit.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.LoginRequestDto;
import org.example.miniraporkayit.dto.response.LoginResponseDto;
import org.example.miniraporkayit.service.KullaniciService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/oturum")
@RequiredArgsConstructor
public class OturumController {
    private final KullaniciService kullaniciService;

    @PostMapping("/giris")
    public LoginResponseDto giris
            (@Valid @RequestBody LoginRequestDto request,
                                  HttpServletRequest servletRequest) {
        LoginResponseDto kullanici = kullaniciService.girisYap(request);
        HttpSession oturum = servletRequest.getSession(true);
        servletRequest.changeSessionId(); // Eski session kimliğini yeniden kullanma.
        oturum.setAttribute("kullaniciId", kullanici.getId());
        return kullanici;
    }

    @GetMapping("/ben")
    public LoginResponseDto ben(@SessionAttribute(name = "kullaniciId", required = false) UUID kullaniciId) {
        if (kullaniciId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Giriş yapılmamış.");
        }
        return kullaniciService.kullaniciBul(kullaniciId);
    }

    @PostMapping("/cikis")
    public ResponseEntity<Void> cikis(HttpServletRequest request) {
        HttpSession oturum = request.getSession(false);
        if (oturum != null) oturum.invalidate();
        return ResponseEntity.noContent().build();
    }
}
