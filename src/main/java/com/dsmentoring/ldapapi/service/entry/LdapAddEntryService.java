package com.dsmentoring.ldapapi.service.entry;

import com.dsmentoring.ldapapi.dto.entry.LdapAddEntryRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LdapAddEntryService {

    @Autowired
    private LDAPConnection ldapConnection;

    public String addLdapEntry(LdapAddEntryRequest request) throws LDAPException {
        // 속성을 저장할 리스트 생성
        List<Attribute> attributes = new ArrayList<>();

        // ObjectClass 속성만 모아서 Attribute 리스트에 추가
        attributes.add(new Attribute("objectClass", request.getObjectClassInput()));

        // 일반 Attributes 추가
        for (Map.Entry<String, List<String>> entry : request.getAttributeValue().entrySet()) {
            attributes.add(new Attribute(entry.getKey(), entry.getValue()));
        }

        // AddRequest 객체 생성 (DN + Collection<Attribute>)
        // collection<Attribute>는 아래와 같은 형식
        /*
        "objectClassInput": ["top", "person"],
        "attributeValue": {
            "sn": ["testtt"],
            "cn": ["test.2"]
        }
        * */
        AddRequest addRequest = new AddRequest(
                request.getDistinguishedName(),
                attributes
        );

        // LDAP 서버에 엔트리 추가 요청
        LDAPResult result = ldapConnection.add(addRequest);
        if (result.getResultCode() == ResultCode.SUCCESS) {
            return "Entry added successfully";
        } else {
            throw new LDAPException(result);
        }
    }
}
