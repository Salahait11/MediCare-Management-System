package com.hms.projectSpringBoot.hospital.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicineRequestDto {
    private Long id;
    private String medicineName;
    private String dosageForm;
    private String instructions;
    private String medicineStrength;
    private Integer price;
    private Integer stock;
    private Long manufacturerId;
    private IdRef manufacturer;

    public Long resolveManufacturerId() {
        return manufacturerId != null ? manufacturerId
                : (manufacturer != null ? manufacturer.getId() : null);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IdRef {
        private Long id;
    }
}
