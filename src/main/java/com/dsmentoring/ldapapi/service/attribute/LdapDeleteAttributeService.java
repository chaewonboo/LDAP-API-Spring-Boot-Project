package com.dsmentoring.ldapapi.service.attribute;

import com.dsmentoring.ldapapi.dto.attribute.LdapDeleteAttributeRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LdapDeleteAttributeService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String deleteAttributesWithValues(LdapDeleteAttributeRequest request) {
        try {
            List<Modification> modifications = new ArrayList<>();

            for (Map<String, String> attrMap : request.getAttributes()) {
                for (Map.Entry<String, String> entry : attrMap.entrySet()) {
                    String attrName = entry.getKey();
                    String attrValue = entry.getValue();
                    modifications.add(new Modification(ModificationType.DELETE, attrName, attrValue));
                }
            }

            ModifyRequest modifyRequest = new ModifyRequest(
                    request.getDn(),
                    modifications.toArray(new Modification[0])
            );

            LDAPResult result = ldapConnection.modify(modifyRequest);

            if (result.getResultCode() == ResultCode.SUCCESS) {
                return "속성+값 기준 삭제 성공! [DN: " + request.getDn() + "]";
            } else {
                return "속성 삭제 실패: " + result.getDiagnosticMessage();
            }

        } catch (LDAPException e) {
            return "LDAPException 발생: " + e.getMessage();
        }
    }
}
