package com.nhnacademy.accountapi.dto.response;

public record UserAvailabilityResponse(

        Boolean loginIdAvailable,
        Boolean emailAvailable
) {
}
