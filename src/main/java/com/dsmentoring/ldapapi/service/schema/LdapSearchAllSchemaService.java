package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapSearchAllSchemaResponse;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.schema.ObjectClassDefinition;
import com.unboundid.ldap.sdk.schema.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class LdapSearchAllSchemaService {
    @Autowired
    private LDAPConnection ldapConnection;

    public LdapSearchAllSchemaResponse getAllSchemaNames() throws LDAPException {
        // 현재 LDAP Schema 가져오기
        Schema schema = ldapConnection.getSchema();
        if (schema == null) {
            throw new LDAPException(ResultCode.OTHER, "LDAP Schema 정보를 가져올 수 없습니다.");
        }

        // 스키마(ObjectClass) 이름 목록 조회
        List<String> schemaNames = new ArrayList<>();
        for (ObjectClassDefinition objectClass : schema.getObjectClasses()) {
            schemaNames.add(objectClass.getNameOrOID());
        }

        return new LdapSearchAllSchemaResponse(schemaNames);
    }
}
