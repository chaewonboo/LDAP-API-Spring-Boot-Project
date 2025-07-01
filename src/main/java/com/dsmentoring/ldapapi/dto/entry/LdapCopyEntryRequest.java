package com.dsmentoring.ldapapi.dto.entry;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

public class LdapCopyEntryRequest {
    // originalDN (복사할 원본 Entry DN e.g., "cn=user1,ou=People,dc=example,dc=com")
    @NotNull(message = "Original DN cannot be null")
    private String originalDN;

    // newDN (복사된 Entry의 새 DN e.g., "cn=user1-copy,ou=People,dc=example,dc=com")
    @NotNull(message = "New DN cannot be null")
    private String newDN;

    @Schema(description = "하위 엔트리도 복사할지 여부 (true = 하위 엔트리 포함 복사, false = 단일 엔트리 복사)", defaultValue = "false")
    private boolean includeChildren = false;

    @Schema(description = "복사 후 기존 RDN Entry 삭제 여부 (true = 삭제, false = 유지)", defaultValue = "false")
    private boolean deleteOldRDN = false;

    // Getter & Setter
    public String getOriginalDN() {
        return originalDN;
    }

    public void setOriginalDN(String originalDN) {
        this.originalDN = originalDN;
    }

    public String getNewDN() {
        return newDN;
    }

    public void setNewDN(String newDN) {
        this.newDN = newDN;
    }

    public boolean isIncludeChildren() {
        return includeChildren;
    }

    public void setIncludeChildren(boolean includeChildren) {
        this.includeChildren = includeChildren;
    }

    public boolean isDeleteOldRDN() {
        return deleteOldRDN;
    }

    public void setDeleteOldRDN(boolean deleteOldRDN) {
        this.deleteOldRDN = deleteOldRDN;
    }
}
