package com.dsmentoring.ldapapi.dto.entry;

import jakarta.validation.constraints.NotNull;

// LDAP Entry DN정보 수정 요청(Rename)을 위한 DTO 클래스 추가
public class LdapModifyDNEntryRequest {

    // oldDN (e.g., cn=test.2, ou=신입사원, o=dsmentoring)
    @NotNull(message = "Old DN cannot be null")
    private String oldDN;

    // newRDN (e.g., cn=test.3)
    @NotNull(message = "New RDN cannot be null")
    private String newRDN;

    // deleteOldRDN기존 RDN 삭제 여부 (e.g., true = 삭제, false = 유지)
    private boolean deleteOldRDN = true;

    // 새로운 상위 DN으로 이동 원하는 경우 (e.g., null = 가능, 이동할 경우 필요)
    private String newSuperiorDN;

    // Getters and Setters function
    public String getOldDN() {
        return oldDN;
    }

    public void setOldDN(String oldDN) {
        this.oldDN = oldDN;
    }

    public String getNewRDN() {
        return newRDN;
    }

    public void setNewRDN(String newRDN) {
        this.newRDN = newRDN;
    }

    public boolean isDeleteOldRDN() {
        return deleteOldRDN;
    }

    public void setDeleteOldRDN(boolean deleteOldRDN) {
        this.deleteOldRDN = deleteOldRDN;
    }

    public String getNewSuperiorDN() {
        return newSuperiorDN;
    }

    public void setNewSuperiorDN(String newSuperiorDN) {
        this.newSuperiorDN = newSuperiorDN;
    }
}
