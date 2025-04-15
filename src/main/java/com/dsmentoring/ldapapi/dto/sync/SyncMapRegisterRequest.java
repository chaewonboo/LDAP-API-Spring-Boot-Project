package com.dsmentoring.ldapapi.dto.sync;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

public class SyncMapRegisterRequest {

    @NotNull(message = "시스템명은 필수입니다.")
    private String systemName;

    @NotNull(message = "매핑 유형은 필수입니다.")
    private String mapType; // 예: userMap, orgMap 등

    @NotNull(message = "매핑 속성은 필수입니다.")
    private Map<String, String> mappingAttributes;

    public String getSystemName() {
        return systemName;
    }

    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }

    public String getMapType() {
        return mapType;
    }

    public void setMapType(String mapType) {
        this.mapType = mapType;
    }

    public Map<String, String> getMappingAttributes() {
        return mappingAttributes;
    }

    public void setMappingAttributes(Map<String, String> mappingAttributes) {
        this.mappingAttributes = mappingAttributes;
    }
}
