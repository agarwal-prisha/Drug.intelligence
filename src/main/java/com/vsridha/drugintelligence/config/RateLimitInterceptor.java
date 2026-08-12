package com.vsridha.drugintelligence.config;

import java.time.Duration;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.BucketProxy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    
    private final ProxyManager<String> proxyManager = null;
    
    @Override
    public boolean preHandle(HttpServletRequest request, 
                            HttpServletResponse response, 
                            Object handler) {
        
        String key = getKey(request); // IP or API key
        
        BucketConfiguration config = BucketConfiguration.builder()
            .addLimit(Bandwidth.simple(100, Duration.ofHours(1)))
            .build();
        
        BucketProxy bucket = proxyManager.builder()
            .build(key, () -> config);
        
        if (bucket.tryConsume(1)) {
            return true;
        }
        
        response.setStatus(429);
        response.setHeader("X-Rate-Limit-Retry-After-Seconds", "3600");
        return false;
    }
    
    private String getKey(HttpServletRequest request) {
        // Use API key if available, else IP
        String apiKey = request.getHeader("X-API-Key");
        return apiKey != null ? apiKey : request.getRemoteAddr();
    }

}