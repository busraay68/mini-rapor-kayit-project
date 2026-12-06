package org.example.miniraporkayit.configuration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.LogConstants;
import org.example.miniraporkayit.constant.MessageConstants;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.util.LogContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.UUID;

@Configuration
@Slf4j
public class OturumWebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request,
                                     HttpServletResponse response,
                                     Object handler) {
                log.info(LogConstants.ISTEK,
                        LogContext.metot(request),
                        LogContext.endpoint(request));
                return true;
            }
        }).addPathPatterns(ApiConstants.API_BASE_URL + "/**");

        registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request,
                                             HttpServletResponse response,
                                             Object handler) {
                        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

                        HttpSession oturum = request.getSession(false);
                        if (oturum != null && oturum.getAttribute(ApiConstants.OTURUM_KULLANICI_ID) instanceof UUID) {
                            return true;
                        }

                        throw BusinessRuleException.yetkisiz(ExceptionCodeConstants.OTURUM_GEREKLI,
                                MessageConstants.OTURUM_ACMANIZ_GEREKIYOR);
                    }
                }).addPathPatterns(ApiConstants.API_BASE_URL + "/**")
                .excludePathPatterns(
                        ApiConstants.API_BASE_URL + ApiConstants.OTURUM + "/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-ui.html"
                );
    }
}
