package com.dsmentoring.ldapapi.scheduler;

import com.dsmentoring.ldapapi.service.sync.SyncExecuteService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SyncJob implements Job {

    @Autowired
    private SyncExecuteService syncExecuteService;

    @Override
    public void execute(JobExecutionContext context) {
        String systemName = context.getJobDetail().getJobDataMap().getString("systemName");

        try {
            String result = syncExecuteService.syncToDatabase(systemName);
            System.out.println("[" + systemName + "] Quartz Sync 성공: " + result);
        } catch (Exception e) {
            System.err.println("[" + systemName + "] Quartz Sync 실패: " + e.getMessage());
        }
    }
}
