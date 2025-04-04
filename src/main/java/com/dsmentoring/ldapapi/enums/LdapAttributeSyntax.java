package com.dsmentoring.ldapapi.enums;

public enum LdapAttributeSyntax {

    DIRECTORY_STRING("directory string", "1.3.6.1.4.1.1466.115.121.1.15"),
    BOOLEAN("boolean", "1.3.6.1.4.1.1466.115.121.1.7"),
    INTEGER("integer", "1.3.6.1.4.1.1466.115.121.1.27"),
    DN("dn", "1.3.6.1.4.1.1466.115.121.1.12"),
    GENERALIZED_TIME("generalized time", "1.3.6.1.4.1.1466.115.121.1.24"),
    UTC_TIME("utc time", "1.3.6.1.4.1.1466.115.121.1.53"),
    PRINTABLE_STRING("printable string", "1.3.6.1.4.1.1466.115.121.1.44"),
    IA5_STRING("ia5 string", "1.3.6.1.4.1.1466.115.121.1.26"),
    NUMERIC_STRING("numeric string", "1.3.6.1.4.1.1466.115.121.1.36"),
    TELEPHONE_NUMBER("telephone number", "1.3.6.1.4.1.1466.115.121.1.50"),
    OCTET_STRING("octet string", "1.3.6.1.4.1.1466.115.121.1.40"),
    OBJECT_IDENTIFIER("object identifier", "1.3.6.1.4.1.1466.115.121.1.38"),
    POSTAL_ADDRESS("postal address", "1.3.6.1.4.1.1466.115.121.1.41"),
    BIT_STRING("bit string", "1.3.6.1.4.1.1466.115.121.1.6"),
    JPEG("jpeg", "1.3.6.1.4.1.1466.115.121.1.28"),
    DELIVERY_METHOD("delivery method", "1.3.6.1.4.1.1466.115.121.1.14"),
    FAX("fax", "1.3.6.1.4.1.1466.115.121.1.23");

    private final String displayName;
    private final String oid;

    LdapAttributeSyntax(String displayName, String oid) {
        this.displayName = displayName;
        this.oid = oid;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getOid() {
        return oid;
    }

    public static String getOidByName(String inputName) {
        for (LdapAttributeSyntax syntax : values()) {
            if (syntax.displayName.equalsIgnoreCase(inputName.trim())) {
                return syntax.getOid();
            }
        }
        throw new IllegalArgumentException("지원하지 않는 Syntax입니다: " + inputName);
    }
}
