package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapDeleteSchemaRequest;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.schema.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LdapDeleteSchemaService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String deleteSchema(LdapDeleteSchemaRequest request) throws LDAPException {
        String objectClassName = request.getObjectClassName();

        // 1. Schema에서 ObjectClass 존재 확인
        Schema schema = ldapConnection.getSchema();
        if (schema == null) {
            throw new LDAPException(ResultCode.OTHER, "LDAP Schema 정보를 가져올 수 없습니다.");
        }

        ObjectClassDefinition objDef = schema.getObjectClass(objectClassName);
        if (objDef == null) {
            throw new LDAPException(ResultCode.NO_SUCH_OBJECT, "해당 ObjectClass를 찾을 수 없습니다.");
        }

        // 2. ModifyRequest를 통해 ObjectClass 삭제
        Modification modification = new Modification(ModificationType.DELETE, "objectClasses", objDef.toString());
        ModifyRequest modifyRequest = new ModifyRequest("cn=schema", modification);

        // 3. LDAP 서버에 수정 요청
        LDAPResult result = ldapConnection.modify(modifyRequest);

        if (result.getResultCode() == ResultCode.SUCCESS) {
            return "LDAP Schema 삭제 성공!";
        } else {
            return "LDAP Schema 삭제 실패: " + result.getDiagnosticMessage();
        }
    }
}
