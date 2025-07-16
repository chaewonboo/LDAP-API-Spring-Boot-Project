package com.dsmentoring.ldapapi.config;

import com.dsmentoring.ldapapi.service.sync.SyncSchedulerConsistencyService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SchedulerStartupVerifier implements ApplicationRunner {

    private final SyncSchedulerConsistencyService consistencyService;

    public SchedulerStartupVerifier(SyncSchedulerConsistencyService consistencyService) {
        this.consistencyService = consistencyService;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("🔄 서버 시작 시 스케줄러와 LDAP 상태 동기화 수행...");
        consistencyService.syncLdapWithScheduler();
    }
}
