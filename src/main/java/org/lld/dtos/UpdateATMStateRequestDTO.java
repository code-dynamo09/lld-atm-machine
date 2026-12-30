package org.lld.dtos;

import lombok.Getter;

@Getter
public class UpdateATMStateRequestDTO {

    private final String atmId;
    private final String newState;
    private final Double remainingCash;

    public UpdateATMStateRequestDTO(String atmId, String newState, Double remainingCash) {
        this.atmId = atmId;
        this.newState = newState;
        this.remainingCash = remainingCash;
    }
}
