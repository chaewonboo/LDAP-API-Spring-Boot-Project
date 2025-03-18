package com.dsmentoring.ldapapi.service.attribute;

import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
public class LdapReplaceAttributeService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String replaceAttributesInEntry(LdapReplaceAttributeRequest request) {
        try {
            // 여러 개의 속성 Replace용 Modification 리스트
            List<Modification> modifications = new ArrayList<>();

            for (Map<String, String> attribute : request.getAttributes()) {
                for (Map.Entry<String, String> entry : attribute.entrySet()) {
                    modifications.add(new Modification(ModificationType.REPLACE, entry.getKey(), entry.getValue()));
                }
            }

            ModifyRequest modifyRequest = new ModifyRequest(request.getDn(), modifications.toArray(new Modification[0]));

            LDAPResult result = ldapConnection.modify(modifyRequest);

            if (result.getResultCode() == ResultCode.SUCCESS) {
                return "속성 대체 성공! [DN: " + request.getDn() + "]";
            } else {
                return "속성 대체 실패: " + result.getDiagnosticMessage();
            }
        } catch (LDAPException e) {
            return "LDAPException 발생: " + e.getMessage();
        }
    }
}
