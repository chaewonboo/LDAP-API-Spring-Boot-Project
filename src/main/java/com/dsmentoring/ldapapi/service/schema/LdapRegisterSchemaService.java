package com.dsmentoring.ldapapi.service.schema;

import com.dsmentoring.ldapapi.dto.schema.LdapRegisterSchemaRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.StringJoiner;

@Service
public class LdapRegisterSchemaService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String registerSchema(LdapRegisterSchemaRequest request) throws LDAPException {
        // LDIF 형식으로 ObjectClass 생성
        // 1. LDIF 생성 함수 호출
        String ldif = buildLdif(request);
        System.out.println("생성된 LDIF:\n" + ldif);

        // LDAP에 추가 요청 수행
        return applyLdif(ldif);
    }

    // 2. 사용자의 입력을 LDIF 포맷으로 변환
    private String buildLdif(LdapRegisterSchemaRequest request) {
        // StringJoiner ldif = new StringJoiner("\n");
        // 3. Test Schema에 맨위 기본적으로 추가될 3가지
        // 현재는 Test용 Schema임, Schema 고정 틀 양식을 정확히 파악하지 못함
        // ldif.add("dn: cn=schema");
        // ldif.add("changetype: modify");
        // ldif.add("add: objectClasses");
        // 250205 - wbchae 해보니 위에 3가지는 들어갈 필요 없고 objectClass 정보만 들어가면 됨

        // 4. objectClasses 추가 테스트
        StringBuilder objectClassDef = new StringBuilder();
        // objectClasses: ( 1.3.6.1.4.1.99999.1.1 NAME 'customPerson' DESC '사용자 정의 Person 클래스' STRUCTURAL
        // schema의 기본적인 objectClass 정보 등록
        // SUP ( person ) MUST ( cn $ sn ) MAY ( description $ telephoneNumber ) )
        objectClassDef.append("( ").append(request.getOid())
                .append(" NAME '").append(request.getObjectClassName()).append("'")
                .append(request.getDescription() != null ? " DESC '" + request.getDescription() + "'" : "")
                .append(" ").append(request.getObjectClassType()); // STRUCTURAL, AUXILIARY, ABSTRACT

        // objectClasses: ( 1.3.6.1.4.1.99999.1.1 NAME 'customPerson' DESC '사용자 정의 Person 클래스' STRUCTURAL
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

        // ldif.add("objectClasses: " + objectClassDef.toString());

        // return ldif.toString();
    }

    // LDIF 파일 LDAP 적용 함수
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
