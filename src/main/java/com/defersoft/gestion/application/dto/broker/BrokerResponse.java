package com.defersoft.gestion.application.dto.broker;

import com.defersoft.gestion.domain.model.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BrokerResponse {
    private Long id;
    private Long userId;
    private String email;
    private String rfc;
    private String phone;
    private String mobilePhone;
    private String companyName;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    private String licenseNumber;
    private LocalDate licenseExpiryDate;
    private BigDecimal commissionRate;
    private String notes;
    private UserStatus userStatus;
}
