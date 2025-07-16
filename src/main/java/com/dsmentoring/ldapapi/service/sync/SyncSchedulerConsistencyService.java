package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.dsmentoring.ldapapi.service.attribute.LdapReplaceAttributeService;
import com.dsmentoring.ldapapi.service.entry.LdapSearchEntryService;
import com.dsmentoring.ldapapi.dto.entry.LdapSearchEntryRequest;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SyncSchedulerConsistencyService {

    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    @Autowired
    private LdapReplaceAttributeService ldapReplaceAttributeService;

    @Autowired
    @Qualifier("mainQuartzScheduler")
    private Scheduler scheduler;

    public void syncLdapWithScheduler() {
        try {
            System.out.println("1. [초기화] Quartz와 LDAP 상태 비교 중...");

            Set<JobKey> jobKeys = scheduler.getJobKeys(null); // 모든 JobKey
            Set<String> existingSystemNames = new HashSet<>();
            System.out.println("2. 현재 Quartz 등록된 Job 목록:");
            for (JobKey key : jobKeys) {
                System.out.println(">>> JobKey: " + key.getName() + " (Group: " + key.getGroup() + ")");
                if (key.getName().endsWith("_job")) {
                    existingSystemNames.add(key.getName().replace("_job", ""));
                }
            }

            // LDAP 검색 요청 구성
            LdapSearchEntryRequest request = new LdapSearchEntryRequest();
            request.setSearchBase("ou=syncConfigs,o=dsmentoring");
            request.setSearchFilter("(objectClass=syncConfig)");
            request.setAttributesInput(List.of("systemName", "isActive"));
            request.setSearchScope("sub"); // 바로 하위만

            List<Map<String, Object>> entries = ldapSearchEntryService.searchLdapEntries(request);
            System.out.println("🔍 LDAP 검색 결과 수: " + entries.size());

            for (Map<String, Object> entry : entries) {
                System.out.println("------------------------------------------------------------");
                String dn = (String) entry.get("dn");
                Map<String, Object> attrs = (Map<String, Object>) entry.get("attributes");

                System.out.println(">>> DN: " + dn);
                System.out.println(">>> Attributes: " + attrs);

                String systemName = String.valueOf(attrs.get("systemName"));
                String isActive = String.valueOf(attrs.get("isActive"));

                System.out.println(">>> systemName 값: " + attrs.get("systemName"));
                System.out.println(">>> isActive 값: " + attrs.get("isActive"));
                if (systemName == null || isActive == null) {
                    System.out.println("Error >>> [건너뜀] systemName 또는 isActive 누락됨 → DN: " + dn);
                    continue;
                }

                if ("true".equalsIgnoreCase(isActive) && !existingSystemNames.contains(systemName)) {
                    System.out.println("Warning >>> [불일치] " + systemName + " 은 LDAP에서는 활성화지만 Quartz에는 없음 → 비활성화 처리 시도");

                    LdapReplaceAttributeRequest replaceRequest = new LdapReplaceAttributeRequest();
                    replaceRequest.setDn(dn);
                    replaceRequest.setAttributes(List.of(Map.of("isActive", "false")));

                    String result = ldapReplaceAttributeService.replaceAttributesInEntry(replaceRequest);
                    System.out.println("Success >>> isActive false로 수정 결과: " + result);
                }
                System.out.println("------------------------------------------------------------\n");
            }

            System.out.println("Complete >>> [완료] 스케줄러 동기화 완료");

        } catch (Exception e) {
            System.err.println("Fail >>> [오류] 동기화 중 예외 발생: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
