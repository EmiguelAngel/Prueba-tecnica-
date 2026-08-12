package com.bank.loans.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.jcache.JCacheCacheManager;
import org.springframework.core.io.ClassPathResource;

import javax.cache.Caching;
import javax.cache.spi.CachingProvider;
import java.io.IOException;

@Configuration
public class CacheConfig {

    @Bean
    org.springframework.cache.CacheManager cacheManager() throws IOException {
        CachingProvider provider = Caching.getCachingProvider();
        javax.cache.CacheManager jcacheManager = provider.getCacheManager(
                new ClassPathResource("ehcache.xml").getURI(),
                getClass().getClassLoader());
        return new JCacheCacheManager(jcacheManager);
    }
}
