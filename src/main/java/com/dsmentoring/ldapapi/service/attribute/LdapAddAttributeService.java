package com.dsmentoring.ldapapi.service.attribute;

import com.dsmentoring.ldapapi.dto.attribute.LdapAddAttributeRequest;

import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.ModificationType;
import com.unboundid.ldap.sdk.ModifyRequest;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.LDAPException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LdapAddAttributeService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String addAttributesToEntry(LdapAddAttributeRequest request) {
        try {
            // 여러 개의 Attributes 추가 리스트 생성
            // Attribute 수정 (ADD, DELETE, Replace)는 모두 modification class의 속성으로 정의
            List<Modification> modifications = new ArrayList<>();

            for (Map<String, String> attribute : request.getAttributes()) {
                for (Map.Entry<String, String> entry : attribute.entrySet()) {
                    modifications.add(new Modification(ModificationType.ADD, entry.getKey(), entry.getValue()));
                }
            }

            ModifyRequest modifyRequest = new ModifyRequest(request.getDn(),
                    modifications.toArray(new Modification[0]));

            LDAPResult result = ldapConnection.modify(modifyRequest);

            if (result.getResultCode() == ResultCode.SUCCESS) {
                return "속성 추가 성공! [DN: " + request.getDn() + "]";
            } else {
                return "속성 추가 실패: " + result.getDiagnosticMessage();
            }
        } catch (LDAPException e) {
            return "LDAPException 발생: " + e.getMessage();
        }
    }
}
