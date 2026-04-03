package com.organization.java.account.management.service.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {
    
    @Value("${profile.service.grpc.host:localhost}")
    private String profileServiceHost;
    
    @Value("${profile.service.grpc.port:9090}")
    private int profileServicePort;
    
    @Bean(destroyMethod = "shutdown")
    public ManagedChannel profileServiceChannel() {
        return ManagedChannelBuilder.forAddress(profileServiceHost, profileServicePort)
                .usePlaintext()
                .maxInboundMessageSize(10 * 1024 * 1024) // 10MB
                .keepAliveTime(30, java.util.concurrent.TimeUnit.SECONDS)
                .keepAliveTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }
}
