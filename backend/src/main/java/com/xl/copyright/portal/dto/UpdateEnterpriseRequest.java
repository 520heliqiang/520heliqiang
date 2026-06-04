package com.xl.copyright.portal.dto;

import lombok.Data;

@Data
public class UpdateEnterpriseRequest {
    private String companyName;
    private String companyType;
    private String creditCode;
    private String contactName;
    private String contactTitle;
    private String contactPhone;
    private String contactEmail;
    private String address;
    private String licenseUrl;
}
