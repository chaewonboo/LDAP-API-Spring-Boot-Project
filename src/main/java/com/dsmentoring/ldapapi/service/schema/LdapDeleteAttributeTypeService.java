package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapDeleteAttributeTypeRequest;
import com.dsmentoring.ldapapi.enums.LdapAttributeSyntax;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LdapDeleteAttributeTypeService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String deleteAttributeType(LdapDeleteAttributeTypeRequest request) throws LDAPException {
        String syntaxOid = getSyntaxOid(request.getSyntax());

        // AttributeType 전체 정의 LDIF 형태 생성
        StringBuilder attributeDef = new StringBuilder();
        attributeDef.append("( ").append(request.getOid())
                .append(" NAME '").append(request.getAttributeName()).append("'");

        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            attributeDef.append(" DESC '").append(request.getDescription()).append("'");
        }

        attributeDef.append(" SYNTAX ").append(syntaxOid).append(" SINGLE-VALUE )");

        // LDAP 삭제 요청
        Modification modification = new Modification(ModificationType.DELETE, "attributeTypes", attributeDef.toString());
        ModifyRequest modifyRequest = new ModifyRequest("cn=schema", modification);

        LDAPResult result = ldapConnection.modify(modifyRequest);

        if (result.getResultCode() == ResultCode.SUCCESS) {
            return "AttributeType 삭제 성공!";
        } else {
            return "삭제 실패: " + result.getDiagnosticMessage();
        }
    }

    // syntax 문자열 → OID 변환
    private String getSyntaxOid(String syntax) {
        return LdapAttributeSyntax.getOidByName(syntax);
    }
}
