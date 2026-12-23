package io.mosip.packet_utility.dto;

import lombok.Data;
import java.util.Map;

@Data
public class NinBioExceptionStatusDto {
    private String nin;
    private String status;
    private Map<String, Boolean> biometricStatus;
}
