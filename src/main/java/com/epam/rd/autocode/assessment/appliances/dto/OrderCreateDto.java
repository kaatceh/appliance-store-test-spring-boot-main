package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreateDto {

    private Long id;

    @NotNull(message = "{order.error.client}")
    private Long clientId;

    @NotNull(message = "{order.error.employee}")
    private Long employeeId;
}