package com.dsmentoring.ldapapi.dto.entry;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import com.unboundid.ldap.sdk.SearchScope;

// DTO (Data Trasfer Object) Class
// API 요청 데이터를 캡슐화하여 컨트롤러와 서비스에서 사용
public class LdapSearchEntryRequest {
    // Search시 필요한 Parameter Field값

    // searchBase (e.g., c=KR)
    @NotNull
    private String searchBase;

    // searchFilter (e.g., objectclass=*)
    // searchFilter만 기본값으로 "(objectclass=*)"가 설정, 미입력시 null
    private String searchFilter = "(objectclass=*)";

    // attributesInput (e.g., cn sn description)
    private List<String> attributesInput;

    // base, one, sub
    private String searchScope = "sub";

    // Getter & Setter Method 추가 (Lombok 쓸 경우 안해도 자동 생성됨)
    // DTO 객체를 Service나 Controller에서 사용하려면 Getter Method를 통해 필드값 읽을수 있음
    // Getter & Setter 없을 경우, Spring이 해당 Field를 읽을 수 없어서 예외 발생
    // e.g., Failed to bind request data to object: No setter found for property
    // 'searchBase'
    // Getter and Setter for searchBase
    public String getSearchBase() {
        return searchBase;
    }

    public void setSearchBase(String searchBase) {
        this.searchBase = searchBase;
    }

    // Getter and Setter for searchFilter
    public String getSearchFilter() {
        return searchFilter;
    }

    public void setSearchFilter(String searchFilter) {
        this.searchFilter = searchFilter;
    }

    // Getter and Setter for attributesInput
    public List<String> getAttributesInput() {
        return attributesInput;
    }

    public void setAttributesInput(List<String> attributesInput) {
        this.attributesInput = attributesInput;
    }

    public String getSearchScope() {
        return searchScope;
    }

    public void setSearchScope(String searchScope) {
        this.searchScope = searchScope;
    }
}
