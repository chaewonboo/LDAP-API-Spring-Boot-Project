package com.dsmentoring.ldapapi.service.entry;

import com.dsmentoring.ldapapi.dto.entry.LdapDeleteEntryRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LdapDeleteEntryService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String deleteLdapEntry(LdapDeleteEntryRequest request) throws LDAPException {
        // 삭제 할 Entry DN
        String deleteDN = request.getDistinguishedName();

        DeleteRequest deleteRequest = new DeleteRequest(deleteDN);
        LDAPResult deleteResult = ldapConnection.delete(deleteRequest);

        // 삭제 성공 여부 확인
        if (deleteResult.getResultCode() == ResultCode.SUCCESS) {
            return "Entry 삭제 성공!";
        } else {
            throw new LDAPException(deleteResult);
        }
    }
}
