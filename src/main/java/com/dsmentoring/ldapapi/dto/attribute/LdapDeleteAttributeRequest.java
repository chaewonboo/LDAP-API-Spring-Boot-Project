package com.dsmentoring.ldapapi.dto.attribute;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class LdapDeleteAttributeRequest {
    @NotNull(message = "DN cannot be null")
    private String dn;

    @NotNull(message = "Attributes cannot be null")
    private List<String> attributes;

    // Getters and Setters
    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }

    public List<String> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<String> attributes) {
        this.attributes = attributes;
    }
}
