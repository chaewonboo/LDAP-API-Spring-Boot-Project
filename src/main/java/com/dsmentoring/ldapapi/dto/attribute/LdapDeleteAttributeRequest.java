package com.dsmentoring.ldapapi.dto.attribute;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public class LdapDeleteAttributeRequest {

    @NotNull(message = "DN cannot be null")
    private String dn;

    @NotNull(message = "Attributes cannot be null")
    private List<Map<String, String>> attributes;

    // Getters and Setters
    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }

    public List<Map<String, String>> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<Map<String, String>> attributes) {
        this.attributes = attributes;
    }
}
