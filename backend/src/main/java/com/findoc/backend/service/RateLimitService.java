package com.findoc.backend.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.ConsumptionProbe;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

@Service
public class RateLimitService {

    private final ProxyManager<String> proxyManager;

    public RateLimitService(ProxyManager<String> proxyManager) {
        this.proxyManager = proxyManager;
    }

    public ConsumptionProbe tryConsumeIp(String ip) {
        return consume("rate_limit:login:ip:" + ip, 20, Duration.ofMinutes(15));
    }

    public ConsumptionProbe tryConsumeEmail(String email) {
        return consume("rate_limit:login:email:" + email, 5, Duration.ofMinutes(15));
    }

    private ConsumptionProbe consume(String key, long capacity, Duration window) {
        Supplier<BucketConfiguration> configSupplier = () -> BucketConfiguration.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(capacity)
                        .refillIntervally(capacity, window)
                        .build())
                .build();

        Bucket bucket = proxyManager.builder().build(key, configSupplier);
        return bucket.tryConsumeAndReturnRemaining(1);
    }
}
