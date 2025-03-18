package com.dsmentoring.ldapapi.service.attribute;

import com.dsmentoring.ldapapi.dto.attribute.LdapDeleteAttributeRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class LdapDeleteAttributeService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String deleteAttributesFromEntry(LdapDeleteAttributeRequest request) {
        try {
            // 여러 개 Attribute 삭제 Modification 리스트
            List<Modification> modifications = new ArrayList<>();

            for (String attribute : request.getAttributes()) {
                modifications.add(new Modification(ModificationType.DELETE, attribute));
            }

            ModifyRequest modifyRequest = new ModifyRequest(request.getDn(), modifications.toArray(new Modification[0]));

            LDAPResult result = ldapConnection.modify(modifyRequest);

            if (result.getResultCode() == ResultCode.SUCCESS) {
                return "속성 삭제 성공! [DN: " + request.getDn() + "]";
            } else {
                return "속성 삭제 실패: " + result.getDiagnosticMessage();
            }
        } catch (LDAPException e) {
            return "LDAPException 발생: " + e.getMessage();
        }
    }
}
