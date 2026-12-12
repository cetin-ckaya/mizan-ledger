package com.cetinckaya.mizan.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/*
 @Configuration: bu sınıf Spring'e bean tarifi veriyor.
 @Bean: metodun döndürdüğü nesne Spring'e kaydedilir; Clock isteyen her
 constructor'a (ör. TransferService) bu nesne verilir.
 Testte bunun yerine Clock.fixed(...) verilerek saat sabitlenebilir.
 */
@Configuration
public class ClockConfig {
    @Bean
    public Clock clock() {
        // EFT saatleri Türkiye saatine göre; sunucunun saat dilimine güvenmiyoruz.
        return Clock.system(ZoneId.of("Europe/Istanbul"));
    }
}
