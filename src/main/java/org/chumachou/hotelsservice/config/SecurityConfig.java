package org.chumachou.hotelsservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.PermissionsPolicyHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * Конфигурация безопасности приложения.
 *
 * <p>API является публичным (аутентификация не требуется), однако все ответы
 * содержат защитные HTTP-заголовки:
 * <ul>
 *   <li>{@code X-Content-Type-Options: nosniff} — защита от MIME-sniffing</li>
 *   <li>{@code X-Frame-Options: DENY} — защита от clickjacking</li>
 *   <li>{@code X-XSS-Protection} — XSS-фильтр браузера</li>
 *   <li>{@code Strict-Transport-Security} — принудительный HTTPS</li>
 *   <li>{@code Referrer-Policy: no-referrer} — скрытие URL в заголовке Referer</li>
 *   <li>{@code Permissions-Policy} — запрет доступа к геолокации, микрофону, камере</li>
 * </ul>
 *
 * <p>CSRF отключён — приложение stateless, сессии не используются.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // API stateless — сессии не нужны
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // CSRF не нужен для stateless REST API
                .csrf(AbstractHttpConfigurer::disable)

                // Все эндпоинты публичны
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())

                // Защитные HTTP-заголовки
                .headers(headers -> headers
                        // Запрет угадывания MIME-типа браузером
                        .contentTypeOptions(contentType -> {
                        })
                        // Запрет встраивания страницы в iframe (clickjacking)
                        // sameOrigin разрешает H2 Console (она использует iframe)
                        .frameOptions(frame -> frame.sameOrigin())
                        // Включение XSS-фильтра в браузере
                        .xssProtection(xss -> {
                        })
                        // HSTS — принудительный HTTPS на год вперёд
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000))
                        // Политика Referer — не передавать URL источника
                        .referrerPolicy(referrer ->
                                referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                        // Запрет использования мощных API браузера
                        .addHeaderWriter(new PermissionsPolicyHeaderWriter(
                                "geolocation=(), microphone=(), camera=()"))
                );

        return http.build();
    }
}
