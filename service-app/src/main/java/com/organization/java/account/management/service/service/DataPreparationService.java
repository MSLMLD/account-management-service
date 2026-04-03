package com.organization.java.account.management.service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.organization.java.account.management.service.client.ProfileServiceClient;
import com.organization.java.account.management.service.enums.ModificationType;
import com.organization.java.profile.service.grpc.EnhancedProfileInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataPreparationService {
    
    private final ProfileServiceClient profileServiceClient;
    private final ObjectMapper objectMapper;
    
    /**
     * Prepares complete profile data package for account-modification-service
     * This includes the modified data along with all other profile data needed for exchange updates
     */
    public Map<String, Object> prepareModificationData(String profileId, ModificationType modificationType, String modificationData) {
        log.info("Preparing modification data for profileId: {}, type: {}", profileId, modificationType);
        
        try {
            // Fetch complete profile from profile-service
            EnhancedProfileInfo completeProfile = profileServiceClient.getCompleteProfile(profileId);
            
            // Create modification package
            Map<String, Object> modificationPackage = new HashMap<>();
            modificationPackage.put("profileId", profileId);
            modificationPackage.put("modificationType", modificationType.getValue());
            modificationPackage.put("modificationData", objectMapper.readValue(modificationData, Map.class));
            modificationPackage.put("completeProfile", convertProfileToMap(completeProfile));
            modificationPackage.put("timestamp", System.currentTimeMillis());
            
            // Add exchange-specific data based on modification type
            addExchangeSpecificData(modificationPackage, completeProfile, modificationType);
            
            log.info("Successfully prepared modification package for profileId: {}", profileId);
            return modificationPackage;
            
        } catch (Exception e) {
            log.error("Error preparing modification data for profileId: {}, type: {}", profileId, modificationType, e);
            throw new RuntimeException("Failed to prepare modification data", e);
        }
    }
    
    /**
     * Converts EnhancedProfileInfo to Map for JSON serialization
     */
    private Map<String, Object> convertProfileToMap(EnhancedProfileInfo profile) {
        Map<String, Object> profileMap = new HashMap<>();
        
        // Basic profile information
        profileMap.put("id", profile.getId());
        profileMap.put("profileId", profile.getProfileId());
        profileMap.put("boid", profile.getBoid());
        profileMap.put("ucc", profile.getUcc());
        profileMap.put("username", profile.getUsername());
        profileMap.put("email", profile.getEmail());
        profileMap.put("firstName", profile.getFirstName());
        profileMap.put("lastName", profile.getLastName());
        profileMap.put("phoneNumber", profile.getPhoneNumber());
        profileMap.put("dateOfBirth", profile.getDateOfBirth());
        profileMap.put("panCard", profile.getPanCard());
        profileMap.put("dematAccountNumber", profile.getDematAccountNumber());
        profileMap.put("primaryStatus", profile.getPrimaryStatus());
        profileMap.put("subStatus", profile.getSubStatus());
        profileMap.put("apiVersion", profile.getApiVersion());
        
        // Bank accounts
        profileMap.put("bankAccounts", profile.getBankAccountsList());
        
        // Addresses
        profileMap.put("addresses", profile.getAddressesList());
        
        // DDPI details
        profileMap.put("ddpiDetails", profile.getDdpiDetails());
        
        // Trading permissions
        profileMap.put("tradingPermissions", profile.getTradingPermissions());
        
        return profileMap;
    }
    
    /**
     * Adds exchange-specific data required for different modification types
     */
    private void addExchangeSpecificData(Map<String, Object> modificationPackage, EnhancedProfileInfo profile, ModificationType modificationType) {
        Map<String, Object> exchangeData = new HashMap<>();
        
        switch (modificationType) {
            case CONTACT_INFO:
                // For contact info changes, exchanges need basic profile info
                exchangeData.put("requiredFields", getContactInfoRequiredFields(profile));
                break;
                
            case BANK_ACCOUNT:
                // For bank account changes, exchanges need all bank accounts
                exchangeData.put("requiredFields", getBankAccountRequiredFields(profile));
                break;
                
            case ADDRESS:
                // For address changes, exchanges need both permanent and correspondence addresses
                exchangeData.put("requiredFields", getAddressRequiredFields(profile));
                break;
                
            case DDPI_STATUS:
                // For DDPI status changes, exchanges need DDPI details and demat info
                exchangeData.put("requiredFields", getDDPIRequiredFields(profile));
                break;
        }
        
        modificationPackage.put("exchangeData", exchangeData);
    }
    
    private Map<String, Object> getContactInfoRequiredFields(EnhancedProfileInfo profile) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("profileId", profile.getProfileId());
        fields.put("ucc", profile.getUcc());
        fields.put("boid", profile.getBoid());
        fields.put("dematAccountNumber", profile.getDematAccountNumber());
        fields.put("email", profile.getEmail());
        fields.put("phoneNumber", profile.getPhoneNumber());
        fields.put("firstName", profile.getFirstName());
        fields.put("lastName", profile.getLastName());
        return fields;
    }
    
    private Map<String, Object> getBankAccountRequiredFields(EnhancedProfileInfo profile) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("profileId", profile.getProfileId());
        fields.put("ucc", profile.getUcc());
        fields.put("boid", profile.getBoid());
        fields.put("dematAccountNumber", profile.getDematAccountNumber());
        fields.put("panCard", profile.getPanCard());
        fields.put("bankAccounts", profile.getBankAccountsList());
        return fields;
    }
    
    private Map<String, Object> getAddressRequiredFields(EnhancedProfileInfo profile) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("profileId", profile.getProfileId());
        fields.put("ucc", profile.getUcc());
        fields.put("boid", profile.getBoid());
        fields.put("dematAccountNumber", profile.getDematAccountNumber());
        fields.put("addresses", profile.getAddressesList());
        return fields;
    }
    
    private Map<String, Object> getDDPIRequiredFields(EnhancedProfileInfo profile) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("profileId", profile.getProfileId());
        fields.put("ucc", profile.getUcc());
        fields.put("boid", profile.getBoid());
        fields.put("dematAccountNumber", profile.getDematAccountNumber());
        fields.put("ddpiDetails", profile.getDdpiDetails());
        return fields;
    }
}
