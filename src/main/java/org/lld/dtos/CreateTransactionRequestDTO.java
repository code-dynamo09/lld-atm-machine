package org.lld.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CreateTransactionRequestDTO {

    private final String atmId;
}
