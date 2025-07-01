package com.dsmentoring.ldapapi.service.entry;

import com.dsmentoring.ldapapi.dto.entry.LdapCopyEntryRequest;
import com.unboundid.ldap.sdk.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class LdapCopyEntryService {
    @Autowired
    private LDAPConnection ldapConnection;

    public String copyLdapEntry(LdapCopyEntryRequest request) throws LDAPException {
        // 원본 및 새로운 DN 가져오기
        String originalDN = request.getOriginalDN();
        String newDN = request.getNewDN();
        boolean includeChildren = request.isIncludeChildren();
        boolean deleteOldRDN = request.isDeleteOldRDN();

        String result;
        if (!includeChildren) {
            result = copySingleEntry(originalDN, newDN);
        } else {
            result = copyEntryWithChildren(originalDN, newDN);
        }

        // 복사 후 원본 삭제 옵션
        if (deleteOldRDN) {
            LDAPResult deleteResult = ldapConnection.delete(originalDN);
            if (deleteResult.getResultCode() == ResultCode.SUCCESS) {
                result += " | 원본 Entry 삭제 완료!";
            } else {
                result += " | 원본 Entry 삭제 실패!";
            }
        }

        return result;
    }

    private String copySingleEntry(String originalDN, String newDN) throws LDAPException {
        // includeChildren 값이 false일 경우 단일 entry 복사만 진행
        SearchResultEntry originalEntry = ldapConnection.getEntry(originalDN);
        if (originalEntry == null) {
            return "원본 엔트리를 찾을 수 없습니다.";
        }

        Entry copiedEntry = new Entry(newDN, originalEntry.getAttributes());
        ldapConnection.add(new AddRequest(copiedEntry));

        return "단일 엔트리 복사 완료!";
    }

    private String copyEntryWithChildren(String originalDN, String newDN) throws LDAPException {
        // Copy하고자 하는 Entry의 하위 Entry 포함 검색
        SearchRequest searchRequest = new SearchRequest(originalDN, SearchScope.SUB, "(objectClass=*)");
        SearchResult searchResult = ldapConnection.search(searchRequest);

        // Copy하고자 하는 모든 entry를 검색
        if (searchResult.getEntryCount() == 0) {
            return "복사하고자 하는 엔트리를 찾을 수 없습니다.";
        }

        // Copy할 모든 Entry를 List의 원소로 저장
        List<SearchResultEntry> entries = searchResult.getSearchEntries();
        // System.out.println("1. 복사하고자 하는 Entries: " + entries);

        for (SearchResultEntry entry : entries) {
            String currentDN = entry.getDN();
            // System.out.println("2. 현재 처리 중인 DN: " + currentDN);
            // System.out.println("3. currentDN 자료형: " + currentDN.getClass().getName());
            // System.out.println("4. 비교할 Original DN: " + originalDN);
            // 기존 DN에서 원본 DN 제거 후 상대 경로 생성
            if (!currentDN.replaceAll("\\s+", "").contains(originalDN.replaceAll("\\s+", ""))) {
                return "잘못된 DN 구조입니다.";
            }
            // System.out.println("5. 통과했다!!");

            // System.out.println("6. 제거할 DN 찾기");
            // 부모 DN: "cn=홍길동.1, ou=신입사원, o=dsmentoring"
            // 자식 DN: "cn=A7BACD8CF97..., cn=홍길동.1, ou=신입사원, o=dsmentoring"
            // 위 경우, 자식 DN에서 cn=A7BACD8CF97... 만 남기고 뒤에 newDN을 붙이기 위해 제거할 DN 정보를 지정
            originalDN = originalDN.replaceAll("\\s+", "");
            String remainDN = currentDN.replaceFirst(Pattern.quote(originalDN), "");
            // System.out.println("7. 남은 " + remainDN);
            remainDN = remainDN.trim();

            // 남은 DN이 없을 경우 newDN 적용 & 있을 경우 (남은 DN + newDN)
            String newEntryDN = remainDN.isEmpty() ? newDN : remainDN + newDN;
            // System.out.println("8. 새로운 DN: " + newEntryDN);

            // 새로운 Entry 객체 생성 및 LDAP에 추가 (Copy)
            Entry copiedEntry = new Entry(newEntryDN, entry.getAttributes());
            ldapConnection.add(new AddRequest(copiedEntry));

            // System.out.println("9. 복사된 Entry: " + copiedEntry.getDN());
        }

        return "하위 엔트리를 포함하여 복사 완료!";
    }
}
