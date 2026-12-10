package com.personalproject.suiteteam.RateLimit;

import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import io.lettuce.core.codec.RedisCodec;
import io.lettuce.core.codec.StringCodec;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;


@Component
public class RateLimitConfig implements WebMvcConfigurer, HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RateLimitConfig.class);
    private final ProxyManager<String> proxyManager;

    public RateLimitConfig(@Value("${spring.data.redis.host}") String host,
                           @Value("${spring.data.redis.port}") int port) {
        StatefulRedisConnection<String, byte[]> conn = RedisClient.create(RedisURI.create(host, port))
                .connect(RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE));
        this.proxyManager = LettuceBasedProxyManager.builderFor(conn)
                .withExpirationStrategy(
                        ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofSeconds(10)))
                .build();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws IOException {
        if (!(handler instanceof HandlerMethod hm)) return true;
        RateLimited rl = hm.getMethodAnnotation(RateLimited.class);
        if (rl == null) return true;

        //String subject = req.getUserPrincipal() != null ? req.getUserPrincipal().getName() : req.getRemoteAddr();
        String subject = req.getRemoteAddr();
        String key = "rl:%s#%s:%d/%d:%s".formatted(
                hm.getBeanType().getSimpleName(), hm.getMethod().getName(),
                rl.capacity(), rl.seconds(), subject);

        BucketConfiguration cfg = BucketConfiguration.builder()
                .addLimit(l -> l.capacity(rl.capacity())
                        .refillGreedy(rl.capacity(), Duration.ofSeconds(rl.seconds())))
                .build();

        ConsumptionProbe probe;
        try {
            probe = proxyManager.builder().build(key, () -> cfg).tryConsumeAndReturnRemaining(1);
        } catch (RuntimeException e) {
            log.warn("rate limiter unavailable, failing open", e);
            return true;
        }
        if (probe.isConsumed()) return true;

        res.setStatus(429);
        res.setHeader("Retry-After",
                String.valueOf(Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()))));
        res.setContentType("application/json");
        res.getWriter().write("{\"message\":\"Too many requests. Please try again later.\"}");
        return false;
    }
}
