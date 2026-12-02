package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplianceDto {

    private Long id;

    @NotBlank(message = "{appliance.error.name}")
    private String name;

    @NotNull(message = "{appliance.error.category}")
    private Category category;

    @NotBlank(message = "{appliance.error.model}")
    private String model;

    @NotNull(message = "{appliance.error.manufacturer}")
    private Long manufacturerId;

    @NotNull(message = "{appliance.error.powerType}")
    private PowerType powerType;

    @NotBlank(message = "{appliance.error.characteristic}")
    private String characteristic;

    @NotBlank(message = "{appliance.error.description}")
    private String description;

    @NotNull(message = "{appliance.error.power}")
    @Positive(message = "{appliance.error.power}")
    private Integer power;

    @NotNull(message = "{appliance.error.price}")
    @PositiveOrZero(message = "{appliance.error.price}")
    private BigDecimal price;
}