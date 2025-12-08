package com.example.lap8.dto;

public class CustomerResponseDTOV2 extends CustomerResponseDTO {
    
    private String apiVersion;
    private String supportContact; // New field for V2

    public CustomerResponseDTOV2() {
        super();
    }

    // Constructor copy từ V1 sang V2
    public CustomerResponseDTOV2(CustomerResponseDTO source) {
        super(source.getId(), source.getCustomerCode(), source.getFullName(), 
              source.getEmail(), source.getPhone(), source.getAddress(), 
              source.getStatus(), source.getCreatedAt());
        this.apiVersion = "v2.0";
        this.supportContact = "support@example.com";
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public String getSupportContact() {
        return supportContact;
    }

    public void setSupportContact(String supportContact) {
        this.supportContact = supportContact;
    }
}
