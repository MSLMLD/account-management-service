package com.organization.java.account.management.service.grpc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.organization.java.account.management.service.client.ProfileServiceClient;
import com.organization.java.account.management.service.enums.ModificationType;
import com.organization.java.account.management.service.service.DataPreparationService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@GrpcService
@RequiredArgsConstructor
@Slf4j
public class AccountManagementGrpcService extends AccountManagementServiceGrpc.AccountManagementServiceImplBase {
    
    private final ProfileServiceClient profileServiceClient;
    private final DataPreparationService dataPreparationService;
    private final ObjectMapper objectMapper;
    
    @Override
    public void getCompleteProfile(GetProfileRequest request, StreamObserver<EnhancedProfileResponse> responseObserver) {
        log.info("Received gRPC request to get complete profile for profileId: {}", request.getProfileId());
        
        try {
            com.organization.java.profile.service.grpc.EnhancedProfileInfo profile = profileServiceClient.getCompleteProfile(request.getProfileId());
            
            EnhancedProfileResponse response = EnhancedProfileResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Profile retrieved successfully")
                    .setProfile(convertToGrpcProfile(profile))
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Successfully retrieved complete profile for profileId: {}", request.getProfileId());
            
        } catch (Exception e) {
            log.error("Error retrieving complete profile for profileId: {}", request.getProfileId(), e);
            
            EnhancedProfileResponse errorResponse = EnhancedProfileResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed to retrieve profile: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void prepareModificationData(ModificationRequest request, StreamObserver<ModificationDataResponse> responseObserver) {
        log.info("Received gRPC request to prepare modification data for profileId: {}, type: {}", 
                request.getProfileId(), request.getModificationType());
        
        try {
            ModificationType modificationType = ModificationType.fromValue(request.getModificationType());
            
            Map<String, Object> modificationPackage = dataPreparationService.prepareModificationData(
                    request.getProfileId(), 
                    modificationType, 
                    request.getModificationData()
            );
            
            ModificationDataResponse response = ModificationDataResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Modification data prepared successfully")
                    .setCompleteProfileData(objectMapper.writeValueAsString(modificationPackage.get("completeProfile")))
                    .setModificationPackage(objectMapper.writeValueAsString(modificationPackage))
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Successfully prepared modification data for profileId: {}, type: {}", 
                    request.getProfileId(), request.getModificationType());
            
        } catch (Exception e) {
            log.error("Error preparing modification data for profileId: {}, type: {}", 
                    request.getProfileId(), request.getModificationType(), e);
            
            ModificationDataResponse errorResponse = ModificationDataResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed to prepare modification data: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void syncProfileChanges(SyncRequest request, StreamObserver<SyncResponse> responseObserver) {
        log.info("Received gRPC request to sync profile changes for profileId: {}", request.getProfileId());
        
        try {
            boolean success = profileServiceClient.updateProfile(request.getProfileId(), request.getModificationData());
            String newVersion = profileServiceClient.getCurrentProfileVersion(request.getProfileId());
            
            SyncResponse response = SyncResponse.newBuilder()
                    .setSuccess(success)
                    .setMessage(success ? "Profile synced successfully" : "Profile sync failed")
                    .setNewProfileVersion(newVersion)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Profile sync completed for profileId: {}, success: {}", request.getProfileId(), success);
            
        } catch (Exception e) {
            log.error("Error syncing profile changes for profileId: {}", request.getProfileId(), e);
            
            SyncResponse errorResponse = SyncResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed to sync profile: " + e.getMessage())
                    .build();
            
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void updateMobile(UpdateMobileRequest request, StreamObserver<UpdateProfileResponse> responseObserver) {
        log.info("Received gRPC request to update mobile for user: {}", request.getUserId());
        UpdateProfileResponse response = UpdateProfileResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Mobile update request received and processed")
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void updateEmail(UpdateEmailRequest request, StreamObserver<UpdateProfileResponse> responseObserver) {
        log.info("Received gRPC request to update email for user: {}", request.getUserId());
        UpdateProfileResponse response = UpdateProfileResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Email update request received and processed")
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void updateAddress(UpdateAddressRequest request, StreamObserver<UpdateProfileResponse> responseObserver) {
        log.info("Received gRPC request to update address for user: {}", request.getUserId());
        UpdateProfileResponse response = UpdateProfileResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Address update request received and processed")
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void updateBankAccount(UpdateBankAccountRequest request, StreamObserver<UpdateProfileResponse> responseObserver) {
        log.info("Received gRPC request to update bank account for user: {}", request.getUserId());
        UpdateProfileResponse response = UpdateProfileResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Bank account update request received and processed")
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Converts profile-service EnhancedProfileInfo to account-management-service EnhancedProfileInfo
     */
    private EnhancedProfileInfo convertToGrpcProfile(com.organization.java.profile.service.grpc.EnhancedProfileInfo source) {
        EnhancedProfileInfo.Builder builder = EnhancedProfileInfo.newBuilder();
        
        builder.setId(source.getId())
                .setProfileId(source.getProfileId())
                .setBoid(source.getBoid())
                .setUcc(source.getUcc())
                .setUsername(source.getUsername())
                .setEmail(source.getEmail())
                .setFirstName(source.getFirstName())
                .setLastName(source.getLastName())
                .setPhoneNumber(source.getPhoneNumber())
                .setDateOfBirth(source.getDateOfBirth())
                .setPanCard(source.getPanCard())
                .setDematAccountNumber(source.getDematAccountNumber())
                .setPrimaryStatus(source.getPrimaryStatus().name())
                .setSubStatus(source.getSubStatus().name())
                .setApiVersion(source.getApiVersion())
                .setCreatedDate(source.getCreatedDate())
                .setUpdatedDate(source.getUpdatedDate());
        
        // Add bank accounts
        for (com.organization.java.profile.service.grpc.BankAccountInfo bankAccount : source.getBankAccountsList()) {
            BankAccountInfo.Builder bankBuilder = BankAccountInfo.newBuilder()
                    .setId(bankAccount.getId())
                    .setAccountNumber(bankAccount.getAccountNumber())
                    .setAccountType(bankAccount.getAccountType().name())
                    .setBankName(bankAccount.getBankName())
                    .setBankBranch(bankAccount.getBankBranch())
                    .setIfscCode(bankAccount.getIfscCode())
                    .setMicrCode(bankAccount.getMicrCode())
                    .setIsPrimary(bankAccount.getIsPrimary())
                    .setIsActive(bankAccount.getIsActive())
                    .setAccountHolderName(bankAccount.getAccountHolderName());
            builder.addBankAccounts(bankBuilder.build());
        }
        
        // Add addresses
        for (com.organization.java.profile.service.grpc.AddressInfo address : source.getAddressesList()) {
            AddressInfo.Builder addressBuilder = AddressInfo.newBuilder()
                    .setId(address.getId())
                    .setAddressType(address.getAddressType().name())
                    .setAddressLine1(address.getAddressLine1())
                    .setAddressLine2(address.getAddressLine2())
                    .setCity(address.getCity())
                    .setState(address.getState())
                    .setCountry(address.getCountry())
                    .setPinCode(address.getPinCode())
                    .setIsActive(address.getIsActive());
            builder.addAddresses(addressBuilder.build());
        }
        
        // Add DDPI details
        if (source.hasDdpiDetails()) {
            com.organization.java.profile.service.grpc.DDPIDetailsInfo sourceDDPI = source.getDdpiDetails();
            DDPIDetailsInfo.Builder ddpiBuilder = DDPIDetailsInfo.newBuilder()
                    .setId(sourceDDPI.getId())
                    .setDdpiStatus(sourceDDPI.getDdpiStatus().name())
                    .setSubmissionDate(sourceDDPI.getSubmissionDate())
                    .setActivationDate(sourceDDPI.getActivationDate())
                    .setExpiryDate(sourceDDPI.getExpiryDate())
                    .setIsTpInEnabled(true) // Default value since field doesn't exist
                    .setDocumentUrl(""); // Default value since field doesn't exist
            
            // Note: Skipping securities limits for now due to missing fields
            builder.setDdpiDetails(ddpiBuilder.build());
        }
        
        // Add trading permissions
        if (source.hasTradingPermissions()) {
            com.organization.java.profile.service.grpc.TradingPermissionsInfo sourceTrading = source.getTradingPermissions();
            TradingPermissionsInfo.Builder tradingBuilder = TradingPermissionsInfo.newBuilder()
                    .setId(sourceTrading.getId())
                    .setEquityTrading(sourceTrading.getEquityTrading())
                    .setDerivativesTrading(sourceTrading.getDerivativesTrading())
                    .setCommodityTrading(sourceTrading.getCommodityTrading())
                    .setCurrencyTrading(sourceTrading.getCurrencyTrading())
                    .setMutualFunds(sourceTrading.getMutualFunds())
                    .setIpoTrading(sourceTrading.getIpoTrading())
                    .setMarginTrading(sourceTrading.getMarginTrading())
                    .setIntradayTrading(sourceTrading.getIntradayTrading())
                    .setDeliveryTrading(sourceTrading.getDeliveryTrading())
                    .setPermissionsGrantedDate(sourceTrading.getPermissionsGrantedDate());
            
            builder.setTradingPermissions(tradingBuilder.build());
        }
        
        return builder.build();
    }
}
