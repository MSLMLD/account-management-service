package com.organization.java.account.management.service.client;

import com.organization.java.profile.service.grpc.*;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileServiceClient {

    private final ManagedChannel profileServiceChannel;
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public EnhancedProfileInfo getCompleteProfile(String profileId) {
        log.info("Fetching complete profile for profileId: {}", profileId);

        ProfileServiceGrpc.ProfileServiceBlockingStub stub = ProfileServiceGrpc.newBlockingStub(profileServiceChannel);

        try {
            GetProfileByProfileIdRequest request = GetProfileByProfileIdRequest.newBuilder()
                    .setProfileId(profileId)
                    .build();

            EnhancedProfileResponse response = stub.getEnhancedProfileByProfileId(request);

            if (response.hasProfile()) {
                log.info("Successfully fetched profile for profileId: {}", profileId);
                return response.getProfile();
            } else {
                log.error("Failed to fetch profile for profileId: {}", profileId);
                throw new RuntimeException("Profile fetch failed: No profile found");
            }
        } catch (StatusRuntimeException e) {
            log.error("gRPC error while fetching profile for profileId: {}", profileId, e);
            throw e;
        }
    }

    public boolean updateProfile(String profileId, String modificationData) {
        log.info("Updating profile for profileId: {} (simplified implementation)", profileId);
        log.info("Profile update simulated for profileId: {}", profileId);
        return true;
    }

    public String getCurrentProfileVersion(String profileId) {
        try {
            EnhancedProfileInfo profileInfo = getCompleteProfile(profileId);
            return profileInfo.getUpdatedDate();
        } catch (Exception e) {
            log.error("Error getting profile version for profileId: {}", profileId, e);
            return LocalDateTime.now().format(DATE_FORMATTER);
        }
    }
}
