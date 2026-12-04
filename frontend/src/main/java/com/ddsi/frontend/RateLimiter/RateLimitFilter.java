package com.ddsi.frontend.RateLimiter;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private final long capacity;
    private final long refillTokens;
    private final Duration refillPeriod;
    private final Counter solicitudesRechazadas;

    public RateLimitFilter(
            @Value("${rate-limit.capacity}") long capacity,
            @Value("${rate-limit.refill-tokens}") long refillTokens,
            @Value("${rate-limit.refill-period-seconds}") long refillPeriodSeconds,
            MeterRegistry registry) {
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillPeriod = Duration.ofSeconds(refillPeriodSeconds);
        // Métrica para Grafana: ratelimit_rejected_total (solicitudes respondidas con 429)
        this.solicitudesRechazadas = Counter.builder("ratelimit.rejected")
                .description("Solicitudes rechazadas por el rate limiter (HTTP 429)")
                .register(registry);
    }

    private Bucket newBucket() {
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(capacity)
                        .refillGreedy(refillTokens, refillPeriod))
                .build();
    }

    // Recursos estáticos que pide el navegador con cada página (CSS, JS, imágenes, fotos).
    // Si contaran, cada pantalla gastaría varios tokens y, tras pocas navegaciones, scripts como
    // panel.js volverían con 429: los menús (por ejemplo, el del perfil) dejarían de funcionar.
    private static final List<String> RUTAS_SIN_LIMITE =
            List.of("/css/", "/js/", "/img/", "/fotos-recepcion/", "/favicon.ico", "/actuator/health");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        return RUTAS_SIN_LIMITE.stream().anyMatch(ruta::startsWith);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/actuator") || uri.equals("/health");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String key = Optional.ofNullable(request.getHeader("X-API-KEY"))
                .orElse(request.getRemoteAddr());

        Bucket bucket = buckets.computeIfAbsent(key, k -> newBucket());
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            response.setHeader("X-RateLimit-Remaining",
                    String.valueOf(probe.getRemainingTokens()));
            chain.doFilter(request, response);
        } else {
            long waitSeconds = TimeUnit.NANOSECONDS
                    .toSeconds(probe.getNanosToWaitForRefill()) + 1;
            solicitudesRechazadas.increment();
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(waitSeconds));
            response.getWriter().write("Demasiadas solicitudes");
        }
    }
}
