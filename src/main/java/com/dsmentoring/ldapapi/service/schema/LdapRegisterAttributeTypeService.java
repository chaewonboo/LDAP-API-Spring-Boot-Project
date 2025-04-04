package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapRegisterAttributeTypeRequest;
import com.dsmentoring.ldapapi.enums.LdapAttributeSyntax;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LdapRegisterAttributeTypeService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String registerAttribute(LdapRegisterAttributeTypeRequest request) throws LDAPException {
        String ldif = buildLdif(request);
        return applyLdif(ldif);
    }

    private String buildLdif(LdapRegisterAttributeTypeRequest request) {
        StringBuilder ldifBuilder = new StringBuilder();

        ldifBuilder.append("( ").append(request.getOid())
                .append(" NAME '").append(request.getAttributeName()).append("'");

        if (request.getDescription() != null && !request.getDescription().isEmpty()) {
            ldifBuilder.append(" DESC '").append(request.getDescription()).append("'");
        }

        // Enum을 사용해 Syntax OID 가져오기
        String syntaxOid = LdapAttributeSyntax.getOidByName(request.getSyntax());
        ldifBuilder.append(" SYNTAX ").append(syntaxOid).append(" )");

        return ldifBuilder.toString();
    }

    private String applyLdif(String ldif) throws LDAPException {
        Modification modification = new Modification(ModificationType.ADD, "attributeTypes", ldif);
        ModifyRequest modifyRequest = new ModifyRequest("cn=schema", modification);
        LDAPResult result = ldapConnection.modify(modifyRequest);

        if (result.getResultCode() == ResultCode.SUCCESS) {
            return "LDAP Attribute 등록 성공!";
        } else {
            return "LDAP Attribute 등록 실패: " + result.getDiagnosticMessage();
        }
    }
}
