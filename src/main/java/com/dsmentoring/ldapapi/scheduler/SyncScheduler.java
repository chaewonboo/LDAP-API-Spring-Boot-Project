package com.dsmentoring.ldapapi.scheduler;

import com.dsmentoring.ldapapi.dto.entry.LdapSearchEntryRequest;
import com.dsmentoring.ldapapi.service.entry.LdapSearchEntryService;
import com.dsmentoring.ldapapi.scheduler.SyncJob;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.quartz.impl.matchers.GroupMatcher;

import java.util.List;
import java.util.Map;

@Component
public class SyncScheduler {

    @Autowired
    @Qualifier("mainQuartzScheduler")
    private Scheduler scheduler;

    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    // 특정 systemName만 스케줄 등록 (Controller에서 호출)
    public void scheduleSingleJob(String systemName) throws Exception {
        // 1. LDAP에서 해당 systemName의 설정 조회
        LdapSearchEntryRequest request = new LdapSearchEntryRequest();
        request.setSearchBase("system=싱크정보,systemName=" + systemName + ",ou=syncConfigs,o=dsmentoring");
        request.setSearchFilter("(objectClass=syncConfig)");
        request.setAttributesInput(List.of("*"));

        List<Map<String, Object>> result = ldapSearchEntryService.searchLdapEntries(request);
        if (result.isEmpty()) {
            System.out.println("❌ 해당 systemName에 대한 LDAP 설정이 없습니다: " + systemName);
            return;
        }

        Map<String, Object> attr = (Map<String, Object>) result.get(0).get("attributes");
        String cron = getString(attr.get("cron"));
        String isActive = getString(attr.get("isActive"));
        System.out.println(">>> [SyncScheduler] scheduler 객체 ID: " + System.identityHashCode(scheduler));

        if (!"true".equalsIgnoreCase(isActive)) {
            System.out.println(">>> " + systemName + " 은 비활성화 상태입니다. 스케줄 등록 건너뜀.");
            return;
        }

        // 2. Job 등록
        JobDetail jobDetail = JobBuilder.newJob(SyncJob.class)
                .withIdentity(systemName + "_job")
                .usingJobData("systemName", systemName)
                .build();

        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(systemName + "_trigger")
                .withSchedule(CronScheduleBuilder.cronSchedule(cron))
                .build();

        System.out.println(">>> [등록 시도] JobKey: " + jobDetail.getKey());
        System.out.println(">>> [등록 시도] TriggerKey: " + trigger.getKey());
        // 3. 기존 스케줄 존재 시 먼저 제거 후 재등록
        if (scheduler.checkExists(jobDetail.getKey())) {
            scheduler.deleteJob(jobDetail.getKey());
        }

        scheduler.scheduleJob(jobDetail, trigger);
        System.out.println(">>> " + systemName + " 스케줄 등록 완료 (" + cron + ")");
        for (String group : scheduler.getJobGroupNames()) {
            for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(group))) {
                System.out.println(">>> [즉시 확인] 등록된 Job: " + jobKey.getName() + " (group=" + group + ")");
            }
        }
    }

    private String getString(Object value) {
        if (value instanceof List<?>) {
            return ((List<?>) value).get(0).toString();
        } else if (value != null) {
            return value.toString();
        }
        return null;
    }
}
