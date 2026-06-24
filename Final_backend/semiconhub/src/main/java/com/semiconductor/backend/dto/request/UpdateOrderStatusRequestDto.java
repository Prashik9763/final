package com.semiconductor.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequestDto {

    private String orderStatus;

    private String trackingNumber;

    private String logisticsPartner;

    private String trackingLocation;

    private String trackingUrl;

    private String shippingNotes;
}
