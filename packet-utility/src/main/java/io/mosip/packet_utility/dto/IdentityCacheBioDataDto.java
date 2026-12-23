package io.mosip.packet_utility.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IdentityCacheBioDataDto {
    private String cbeff;
    private Integer birCount;
    private List<String> includedKeys;
    private List<String> skippedKeys;
    private List<BioSegmentRemarkDTO> segments;
}
