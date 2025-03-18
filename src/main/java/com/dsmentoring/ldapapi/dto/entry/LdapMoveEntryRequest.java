package com.dsmentoring.ldapapi.dto.entry;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public class LdapMoveEntryRequest {
    // originalDN (이동할 원본 Entry DN e.g., "cn=user1,ou=People,dc=example,dc=com")
    @NotNull(message = "Original DN cannot be null")
    private String originalDN;

    // newDN (이동된 Entry의 새 DN e.g., "cn=user1-move,ou=People,dc=example,dc=com")
    @NotNull(message = "Move DN cannot be null")
    private String moveDN;

    @Schema(description = "하위 엔트리도 이동할지 여부 (true = 하위 엔트리 포함 이동, false = 단일 엔트리 이동)", defaultValue = "false")
    private boolean includeChildren = false;

    // Getter & Setter
    public String getOriginalDN() {
        return originalDN;
    }

    public void setOriginalDN(String originalDN) {
        this.originalDN = originalDN;
    }

    public String getMoveDN() {
        return moveDN;
    }

    public void setMoveDN(String moveDN) {
        this.moveDN = moveDN;
    }

    public boolean isIncludeChildren() {
        return includeChildren;
    }

    public void setIncludeChildren(boolean includeChildren) {
        this.includeChildren = includeChildren;
    }
}
