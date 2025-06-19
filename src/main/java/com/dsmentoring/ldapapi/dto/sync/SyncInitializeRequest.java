package com.dsmentoring.ldapapi.dto.sync;

import jakarta.validation.constraints.NotNull;

public class SyncInitializeRequest {

    @NotNull(message = "DN 값은 필수입니다.")
    private String dn;

    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }
}
