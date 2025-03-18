package com.dsmentoring.ldapapi.dto.schema;

import java.util.List;

// 특정 objectClass를 입력 받아, 해당 objectClass 정보를 출력
// LdapSearchSchemaRequest 클래스와 연동됨
// 출력할 objectClass에 대한 정보를 정의함
public class LdapSearchSchemaResponse {
    private String oid;
    private String objectClass;
    private String description;
    private String type;
    private List<String> mustAttributes;
    private List<String> mayAttributes;
    private List<String> superiorClasses;
    private List<String> subClasses;
    private String definition;

    // Constructor
    /* person을 입력했을 때 출력하고자 하는 내용 예시
    OID : 2.5.6.6
    ObjectClass : person
    설명: -
    종류: STRUCTURAL
    Must Attributes: cn, sn
    May Attributes: description, telephoneNumber, userPassword, seeAlso
    상위 ObjectClass: top
    하위 ObjectClass: inetOrgPerson, organizationalPerson, pilotPerson, residentialPerson
    정책: ( 2.5.6.6 NAME 'person' SUP top STRUCTURAL MUST ( sn $ cn ) MAY
         ( userPassword $ telephoneNumber $ seeAlso $ description ) X-ORIGIN
         'RFC 4519' X-SCHEMA-FILE '00-core.ldif' )
    */

    public LdapSearchSchemaResponse(String oid, String objectClass, String description, String type,
                              List<String> mustAttributes, List<String> mayAttributes,
                              List<String> superiorClasses, List<String> subClasses,
                              String definition) {
        this.oid = oid;
        this.objectClass = objectClass;
        this.description = description;
        this.type = type;
        this.mustAttributes = mustAttributes;
        this.mayAttributes = mayAttributes;
        this.superiorClasses = superiorClasses;
        this.subClasses = subClasses;
        this.definition = definition;
    }

    // Getters
    public String getOid() { return oid; }
    public String getObjectClass() { return objectClass; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public List<String> getMustAttributes() { return mustAttributes; }
    public List<String> getMayAttributes() { return mayAttributes; }
    public List<String> getSuperiorClasses() { return superiorClasses; }
    public List<String> getSubClasses() { return subClasses; }
    public String getDefinition() { return definition; }
}
