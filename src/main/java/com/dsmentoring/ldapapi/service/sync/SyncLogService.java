package com.dsmentoring.ldapapi.service.sync;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;

@Service
public class SyncLogService {

    private static final String LOG_DIR = "logs/sync/";

    public String readSyncLog(String systemName) throws IOException {
        String safeName = systemName.replaceAll("[^a-zA-Z0-9가-힣_\\-]", "_");
        String filePath = LOG_DIR + safeName + ".log";

        return Files.lines(Paths.get(filePath))
                .collect(Collectors.joining("\n"));
    }
}
