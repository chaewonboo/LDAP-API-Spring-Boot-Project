package com.dsmentoring.ldapapi.service.entry;

import com.dsmentoring.ldapapi.dto.entry.LdapModifyDNEntryRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LdapModifyDNEntryService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String ldapModifyDNEntry(LdapModifyDNEntryRequest request) throws LDAPException {
        ModifyDNRequest modifyDNRequest;
        // 다른 상위 Entry 자식으로 이동할 경우 newSuperiorDN 추가 조건문
        if (request.getNewSuperiorDN() != null && !request.getNewSuperiorDN().isEmpty()) {
            modifyDNRequest = new ModifyDNRequest(
                    request.getOldDN(),
                    request.getNewRDN(),
                    request.isDeleteOldRDN(),
                    request.getNewSuperiorDN()
            );
        } else {
            modifyDNRequest = new ModifyDNRequest(
                    request.getOldDN(),
                    request.getNewRDN(),
                    request.isDeleteOldRDN()
            );
        }

        // LDAP ModifyDNRequest 실행
        LDAPResult modifyDNResult = ldapConnection.modifyDN(modifyDNRequest);

        // 결과 확인
        if (modifyDNResult.getResultCode() == ResultCode.SUCCESS) {
            return "Entry DN Rename Success!";
        } else {
            throw new LDAPException(modifyDNResult);
        }
    }
}
