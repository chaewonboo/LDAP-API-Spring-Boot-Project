package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.dsmentoring.ldapapi.service.attribute.LdapReplaceAttributeService;
import com.dsmentoring.ldapapi.scheduler.SyncScheduler;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.quartz.impl.matchers.GroupMatcher;

@Service
public class SyncConfigUpdateService {

    @Autowired
    private LdapReplaceAttributeService ldapReplaceAttributeService;

    @Autowired
    private SyncScheduler syncScheduler;

    @Autowired
    private Scheduler quartzScheduler;

    public String updateAndReschedule(LdapReplaceAttributeRequest request) throws Exception {
        System.out.println(">>> [DEBUG] updateAndReschedule() 호출됨");
        System.out.println(">>> 요청된 DN: " + request.getDn());
        System.out.println(">>> [UpdateService] quartzScheduler 객체 ID: " + System.identityHashCode(quartzScheduler));

        for (String groupName : quartzScheduler.getJobGroupNames()) {
            for (JobKey jobKey : quartzScheduler.getJobKeys(GroupMatcher.jobGroupEquals(groupName))) {
                System.out.println(">>> 현재 등록된 JobKey: " + jobKey.getName() + ", 그룹: " + jobKey.getGroup());
            }
        }
        // 1. 기존 스케줄 제거
        String systemName = extractSystemNameFromDn(request.getDn());
        JobKey jobKey = JobKey.jobKey(systemName + "_job");
        if (quartzScheduler.checkExists(jobKey)) {
            quartzScheduler.deleteJob(jobKey);
            System.out.println("기존 스케줄 제거 완료: " + systemName);
        }

        // 2. Entry 수정
        String modifyResult = ldapReplaceAttributeService.replaceAttributesInEntry(request);
        System.out.println("Entry 수정 결과: " + modifyResult);

        // 3. 새 스케줄 등록 (isActive 가 true 일 경우만
        if (isActiveTrue(request)) {
            syncScheduler.scheduleSingleJob(systemName);
            return "수정 후 스케줄 재등록 완료: " + systemName;
        } else {
            return "수정 완료 (스케줄 비활성화 상태 유지): " + systemName;
        }
    }

    private String extractSystemNameFromDn(String dn) {
        // 예: "system=싱크정보,systemName=정부디렉토리,ou=syncConfigs,o=dsmentoring"
        for (String part : dn.split(",")) {
            if (part.trim().startsWith("systemName=")) {
                return part.substring("systemName=".length()).trim();
            }
        }
        throw new IllegalArgumentException("DN에서 systemName을 찾을 수 없습니다.");
    }

    private boolean isActiveTrue(LdapReplaceAttributeRequest request) {
        for (var attr : request.getAttributes()) {
            if (attr.containsKey("isActive")) {
                System.out.println(">>> isActive 속성 값: " + attr.get("isActive"));
            }
        }

        return request.getAttributes().stream()
                .filter(attr -> attr.containsKey("isActive"))
                .map(attr -> attr.get("isActive"))
                .anyMatch(value -> "true".equalsIgnoreCase(value));
    }
}