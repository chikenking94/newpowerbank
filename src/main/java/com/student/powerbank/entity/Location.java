package com.student.powerbank.entity;

import lombok.Data;

@Data
public class Location {
    private Long locationId;
    private String locationName;
    private String locationAddress;


    public Location() {
    }

    public Location(Long locationId,String locationName,String locationAddress) {
        this.locationAddress = locationAddress;
        this.locationId = locationId;
        this.locationName = locationName;
    }
}