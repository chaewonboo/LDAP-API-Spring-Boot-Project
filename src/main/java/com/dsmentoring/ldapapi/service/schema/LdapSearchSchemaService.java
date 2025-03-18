package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapSearchSchemaRequest;
import com.dsmentoring.ldapapi.dto.schema.LdapSearchSchemaResponse;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.schema.ObjectClassDefinition;
import com.unboundid.ldap.sdk.schema.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class LdapSearchSchemaService {
    @Autowired
    private LDAPConnection ldapConnection;

    public LdapSearchSchemaResponse getSchemaForObjectClass(LdapSearchSchemaRequest request) throws LDAPException {
        // 현재 LDAP Schema 전부 가져오기
        Schema schema = ldapConnection.getSchema();
        if (schema == null) {
            // 사실상 Schema가 null일 경우는 거의 없음. --> 연결 끊어진 경우 제외
            throw new LDAPException(ResultCode.OTHER, "LDAP Schema 정보를 가져올 수 없습니다.");
        }

        // 전체 objectClass에서 찾고자 하는 ObjectClass가 존재하는지 조회
        ObjectClassDefinition objDef = schema.getObjectClass(request.getObjectClass());
        if (objDef == null) {
            throw new LDAPException(ResultCode.NO_SUCH_OBJECT, "해당 ObjectClass를 찾을 수 없습니다.");
        }

        // <입력한 ObjectClass 필드 추출>
        String oid = objDef.getOID();
        String objectClassName = objDef.getNameOrOID();
        String description = (objDef.getDescription() != null) ? objDef.getDescription() : "-";
        String type = objDef.getObjectClassType().toString();
        List<String> mustAttributes = Arrays.asList(objDef.getRequiredAttributes());
        List<String> mayAttributes = Arrays.asList(objDef.getOptionalAttributes());
        List<String> superiorClasses = Arrays.asList(objDef.getSuperiorClasses());
        // 하위 ObjectClass 조회
        // 현재 LDAP에 존재하는 모든 스키마와 User에게 입력받은 objectClassName을 넘김
        List<String> subClasses = findSubClasses(schema, objectClassName);
        // LDAP 정책 (Definition) 가져오기 그냥 해당 oid
        // String definition = objDef.getDefinition();
        String definition = String.valueOf(objDef);

        // DTO 변환 후 반환
        return new LdapSearchSchemaResponse(oid, objectClassName, description, type, mustAttributes, mayAttributes, superiorClasses, subClasses, definition);
    }

    private List<String> findSubClasses(Schema schema, String objectClassName){
        // 하위 ObjectClass를 담을 변수 선언
        List<String> subClasses = new ArrayList<>();

        // LDAP에 존재하는 모든 Schema를 대상으로 탐색
        for (ObjectClassDefinition def : schema.getObjectClasses()) {
            if (hasAncestor(def, objectClassName, schema)) {

                subClasses.add(def.getNameOrOID());
            }
        }
        return subClasses;
    }

    private boolean hasAncestor(ObjectClassDefinition objDef, String targetClass, Schema schema) {
        List<String> superiorClasses = Arrays.asList(objDef.getSuperiorClasses());

        // 현재 ObjectClass의 상위 목록에 targetClass가 있으면 True
        // 자식 organizationalPerson	부모 person 이경우 True 반환하고 저장
        if (superiorClasses.contains(targetClass)) {
            return true;
        }

        // 자식: inetOrgPerson, 부모: organizationalPerson 이 경우도 들어가게 만드는 부분
        // organizationalPerson의 부모가 person이여서 들어가야 할 때
        // 상위 ObjectClass들에 대해 재귀적으로 검사
        for (String superior : superiorClasses) {
            ObjectClassDefinition parentDef = schema.getObjectClass(superior);
            if (parentDef != null && hasAncestor(parentDef, targetClass, schema)) {
                return true;
            }
        }
        return false;
    }
}
