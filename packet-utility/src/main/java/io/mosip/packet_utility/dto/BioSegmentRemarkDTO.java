package io.mosip.packet_utility.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BioSegmentRemarkDTO {
    private static final long serialVersionUID = 1L;
    private String key;
    private String biometricType;
    private String subtype;
    private String format;
    private Integer bdbLength;
    private boolean included;
    private String remarks;
}
