package com.dsmentoring.ldapapi.service.attribute;

import com.dsmentoring.ldapapi.dto.attribute.LdapSearchAttributeSchemaRequest;
import com.dsmentoring.ldapapi.dto.attribute.LdapSearchAttributeSchemaResponse;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.schema.ObjectClassDefinition;
import com.unboundid.ldap.sdk.schema.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

// Entry의 DN 획득 후 해당 DN의 Schema정보를 활용
// Entry의 ObjectClass에 따른 Must/May Attribute 조회
@Service
public class LdapSearchAttributeSchemaService {
    @Autowired
    private LDAPConnection ldapConnection;

    public LdapSearchAttributeSchemaResponse getAttributesForEntry(LdapSearchAttributeSchemaRequest request) {
        try {
            // 추가 가능한 Attribute를 조회하고자 하는 Entry 검색
            SearchResultEntry entry = ldapConnection.getEntry(request.getDn());

            if (entry == null) {
                // 해당 DN의 Entry 존재 안할 때 종료
                throw new LDAPException(ResultCode.NO_SUCH_OBJECT, "해당 DN의 엔트리를 찾을 수 없습니다.");
            }

            // 해당 Entry ObjectClass 값 목록 가져오기
            List<String> objectClasses = Arrays.asList(entry.getAttributeValues("objectClass"));
            if (objectClasses.isEmpty()) {
                // ObjectClass가 없을 수 도 있나?
                throw new LDAPException(ResultCode.OTHER, "ObjectClass 속성을 찾을 수 없습니다.");
            }

            // LDAP Schema 가져오기
            Schema schema = ldapConnection.getSchema();
            // schema data가 어떻게 나오나 디버깅
            // ObjectClassDefinition objDef2 = schema.getObjectClass("inetOrgPerson");
            // System.out.println(objDef2);

            // Must / May Attribute 분류
            // objectClass 목록들이 서로 같은 Attribute를 가질 수 있기에 HashSet으로 중복 방지
            Set<String> mustAttributes = new HashSet<>();
            Set<String> mayAttributes = new HashSet<>();

            for (String objectClass : objectClasses) {
                ObjectClassDefinition objDef = schema.getObjectClass(objectClass);
                if (objDef != null) {
                    // Hash Set이기 때문에 중복 추가 안됨
                    mustAttributes.addAll(new ArrayList<>(List.of(objDef.getRequiredAttributes())));
                    mayAttributes.addAll(new ArrayList<>(List.of(objDef.getOptionalAttributes())));
                }
            }

            // 결과 DTO 생성 및 반환
            return new LdapSearchAttributeSchemaResponse(
                    request.getDn(),
                    objectClasses,
                    new ArrayList<>(mustAttributes),
                    new ArrayList<>(mayAttributes)
            );

        } catch (LDAPException e) {
            throw new RuntimeException("LDAP 오류 발생: " + e.getMessage());
        }
    }
}
