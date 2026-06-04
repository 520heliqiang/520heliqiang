package com.xl.copyright.portal.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String realName;
    private String idNumber;
    private String email;
    private String address;
    private String professionalIdentity;
    private String yearsInIndustry;
    private String bio;
    private String avatar;
}
