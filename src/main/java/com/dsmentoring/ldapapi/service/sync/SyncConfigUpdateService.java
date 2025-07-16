package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.attribute.LdapReplaceAttributeRequest;
import com.dsmentoring.ldapapi.service.attribute.LdapReplaceAttributeService;
import com.dsmentoring.ldapapi.scheduler.SyncScheduler;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.quartz.impl.matchers.GroupMatcher;

@Service
public class SyncConfigUpdateService {

    @Autowired
    private LdapReplaceAttributeService ldapReplaceAttributeService;

    @Autowired
    private SyncScheduler syncScheduler;

    @Autowired
    @Qualifier("mainQuartzScheduler")
    private Scheduler quartzScheduler;

    public String updateAndReschedule(LdapReplaceAttributeRequest request) throws Exception {
        String dn = request.getDn();
        String systemName = extractSystemNameFromDn(dn);

        logSection(">>> updateAndReschedule() 호출됨");
        System.out.println(">>> 요청된 DN: " + dn);
        System.out.println(">>> systemName: " + systemName);
        System.out.println(">>> quartzScheduler 객체 ID: " + System.identityHashCode(quartzScheduler));

        JobKey jobKey = JobKey.jobKey(systemName + "_job");

        // 1. 기존 스케줄 제거
        if (quartzScheduler.checkExists(jobKey)) {
            quartzScheduler.deleteJob(jobKey);
            System.out.println(">>> 기존 스케줄 제거 완료: " + jobKey);
        } else {
            System.out.println(">>> 제거할 기존 스케줄 없음: " + jobKey);
        }

        // 2. LDAP Entry 속성 수정
        String modifyResult = ldapReplaceAttributeService.replaceAttributesInEntry(request);
        System.out.println(">>> Entry 수정 결과: " + modifyResult);

        // 3. isActive=true면 스케줄 재등록
        if (isActiveTrue(request)) {
            syncScheduler.scheduleSingleJob(systemName);
            logCurrentJobs("📋 스케줄 재등록 완료 후 현재 등록된 Job 목록:");
            return "수정 후 스케줄 재등록 완료: " + systemName;
        } else {
            logCurrentJobs("📋 스케줄 제거 후 현재 등록된 Job 목록:");
            return "수정 완료 (스케줄 비활성화 상태 유지): " + systemName;
        }
    }

    private void logCurrentJobs(String header) throws SchedulerException {
        System.out.println("\n" + header);
        for (String groupName : quartzScheduler.getJobGroupNames()) {
            for (JobKey jobKey : quartzScheduler.getJobKeys(GroupMatcher.jobGroupEquals(groupName))) {
                System.out.println(">>> JobKey: " + jobKey.getName() + ", Group: " + jobKey.getGroup());
            }
        }
        System.out.println();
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

    private String extractSystemNameFromDn(String dn) {
        for (String part : dn.split(",")) {
            if (part.trim().startsWith("systemName=")) {
                return part.substring("systemName=".length()).trim();
            }
        }
        throw new IllegalArgumentException("DN에서 systemName을 찾을 수 없습니다.");
    }

    private void logSection(String title) {
        System.out.println("\n====================");
        System.out.println(title);
        System.out.println("====================");
    }
}
