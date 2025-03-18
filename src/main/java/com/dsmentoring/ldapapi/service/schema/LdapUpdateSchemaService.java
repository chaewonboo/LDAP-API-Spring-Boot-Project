package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapUpdateSchemaRequest;
import com.unboundid.ldap.sdk.*;
import com.unboundid.ldap.sdk.schema.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.StringJoiner;

@Service
public class LdapUpdateSchemaService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String updateSchema(LdapUpdateSchemaRequest request) throws LDAPException{
        String objectClassName = request.getObjectClassName();

        // 0. 기존 ObjectClass (스키마) 삭제
        deleteExistingSchema(objectClassName);

        // 4. 새로운 ObjectClass 추가 (재등록)
        String ldif = registerNewSchema(request);
        System.out.println("생성된 LDIF:\n" + ldif);

        // 9. LDAP에 Update Schema 추가 요청 수행
        return applyLdif(ldif);
    }

    // 기존 ObjectClass 삭제
    private void deleteExistingSchema(String objectClassName) throws LDAPException{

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
            // 연결을 끊어볼까?
            // 이부분 소용 없는듯????? attribute 속성을 새롭게 정의해줘야함 넣고싶은!!!!!!!!!!!!!!!!!
            ldapConnection.close();
            ldapConnection = new LDAPConnection("localhost", 2389, "cn=Directory Manager", "dirmanager");
            System.out.println("LDAP Schema 삭제 성공!");
        } else {
            System.out.println("LDAP Schema 삭제 실패");
        }
    }

    // 새로운 ObjectClass 등록
    private String registerNewSchema(LdapUpdateSchemaRequest request) throws LDAPException {
        StringBuilder objectClassDef = new StringBuilder();

        objectClassDef.append("( ").append(request.getOid())
                .append(" NAME '").append(request.getObjectClassName()).append("'")
                .append(request.getDescription() != null ? " DESC '" + request.getDescription() + "'" : "")
                .append(" ").append(request.getObjectClassType()); // STRUCTURAL, AUXILIARY, ABSTRACT

        // objectClasses: ( 1.3.6.1.4.1.99999.1.1 NAME 'customPerson' DESC '사용자 정의
        // Person 클래스' STRUCTURAL
        // 현재까지 잘 나오는지 출력 테스트
        System.out.println("1. objectClassDef 추가 확인: " + objectClassDef);

        // 5. schema의 상위 ObjectClass가 있으면 추가
        // SUP ( person )
        if (request.getSuperiorClasses() != null && !request.getSuperiorClasses().isEmpty()) {
            objectClassDef.append(" SUP ( ")
                    .append(String.join(" $ ", request.getSuperiorClasses()))
                    .append(" )");
        }
        System.out.println("2. 상위 entry 추가 확인: " + objectClassDef);

        // 6. Must Attributes 추가
        // MUST ( cn $ sn )
        if (request.getMustAttributes() != null && !request.getMustAttributes().isEmpty()) {
            objectClassDef.append(" MUST ( ")
                    .append(String.join(" $ ", request.getMustAttributes()))
                    .append(" )");
        }
        System.out.println("3. Must Attributes 추가 확인: " + objectClassDef);

        // 7. May Attributes 추가
        // MAY ( description $ telephoneNumber ) )
        if (request.getMayAttributes() != null && !request.getMayAttributes().isEmpty()) {
            objectClassDef.append(" MAY ( ")
                    .append(String.join(" $ ", request.getMayAttributes()))
                    .append(" )");
        }
        System.out.println("4. May Attributes 추가 확인: " + objectClassDef);

        // 8. objectClass 최종 괄호 닫기
        objectClassDef.append(" )");
        return objectClassDef.toString();
    }


    private String applyLdif(String ldif) throws LDAPException {
        // objectClasses 속성을 추가하는 Modification 객체 생성
        // chakanLDAP 에서는 ldif 파일이 보내지던데 그냥 string문자열이라 그런가? 파일 생성 후 보내야하나?
        Modification modification = new Modification(ModificationType.ADD, "objectClasses", ldif);

        // ModifyRequest를 생성하여 LDAP 변경 요청 수행
        ModifyRequest modifyRequest = new ModifyRequest("cn=schema", modification);
        LDAPResult result = ldapConnection.modify(modifyRequest);

        if (result.getResultCode() == ResultCode.SUCCESS) {
            return "LDAP Schema 등록 성공!";
        } else {
            return "LDAP Schema 등록 실패: " + result.getDiagnosticMessage();
        }
    }
}
