package com.dsmentoring.ldapapi.service.sync;

import com.dsmentoring.ldapapi.dto.entry.LdapSearchEntryRequest;
import com.dsmentoring.ldapapi.service.entry.LdapSearchEntryService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import com.unboundid.ldap.sdk.*;
import java.security.MessageDigest;
import java.util.Base64;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.slf4j.MDC;

@Service
public class SyncExecuteService {

    // 1. Sync 하려는 정보 확인을 위해 SeachEntry Service 실행
    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    @Autowired
    private LDAPConnection ldapConnection;

    private static final Logger log = LoggerFactory.getLogger(SyncExecuteService.class);

    // 2. 실제 Run Controller 에서 실행하는 함수
    public String syncToDatabase(String systemName) throws Exception {

        log.info("[{}] 동기화 시작", systemName);
        Map<String, Object> dbConfig = getDbConfigFromLdap(systemName);

        // cubrid와 mariadb에 따라 다른 타입의 db 정보 가져오게 설정
        String dbType = extract(dbConfig.get("dbType")).toLowerCase();

        if ("ldap".equals(dbType)) {
            // DB 객체가 미리 생성되지 않도록 LDAP의 경우 앞에서 예외처리 진행
            return syncToLdapServer(systemName, dbConfig);
        }

        Map<String, String> mapping = getAttributeMappingFromLdap(systemName);

        if (dbConfig == null || mapping == null) {
            throw new IllegalArgumentException("LDAP에서 DB 설정 또는 매핑 정보를 찾을 수 없습니다: " + systemName);
        }

        HikariDataSource dataSource = createDataSource(dbConfig);
        List<Map<String, Object>> entries = getLdapEntries();
        log.info("[{}] LDAP 엔트리 수: {}", systemName, entries.size());

        // LDAP에서 현재 존재하는 DN 리스트 확보
        Set<String> ldapDnSet = new HashSet<>();
        for (Map<String, Object> entry : entries) {
            ldapDnSet.add(String.valueOf(entry.get("dn")));
        }

        try (Connection conn = dataSource.getConnection()) {
            // MariaDB에 존재하지만 LDAP에 없는 DN은 삭제
            try (PreparedStatement stmt = conn.prepareStatement("SELECT dn FROM ldap_entries")) {
                ResultSet rs = stmt.executeQuery();
                List<String> dnToDelete = new ArrayList<>();

                while (rs.next()) {
                    String dbDn = rs.getString("dn");
                    if (!ldapDnSet.contains(dbDn)) {
                        dnToDelete.add(dbDn);
                    }
                }

                for (String dn : dnToDelete) {
                    try (PreparedStatement deleteStmt = conn
                            .prepareStatement("DELETE FROM ldap_entries WHERE dn = ?")) {
                        deleteStmt.setString(1, dn);
                        deleteStmt.executeUpdate();
                    }
                }
                log.info("[{}] 삭제된 DN 수: {}", systemName, dnToDelete.size());
                System.out.println("삭제된 DN 수: " + dnToDelete.size());
            }

            // LDAP 데이터 → DB 삽입/업데이트
            int count = 0;
            for (Map<String, Object> entry : entries) {
                Map<String, Object> attrs = (Map<String, Object>) entry.get("attributes");

                attrs.remove("updatedAt");
                attrs.remove("createdAt");

                String dn = extract(entry.get("dn"));

                Map<String, String> columnValues = new LinkedHashMap<>();
                columnValues.put("dn", dn);

                for (Map.Entry<String, String> map : mapping.entrySet()) {
                    String ldapAttr = map.getKey();
                    String dbColumn = map.getValue();

                    if ("objectClass".equalsIgnoreCase(ldapAttr)) {
                        columnValues.put("object_class", extractList(attrs.get("objectClass")));
                    } else {
                        columnValues.put(dbColumn, extract(attrs.get(ldapAttr)));
                    }
                }

                // other_attribute 처리
                Map<String, Object> otherAttrs = new LinkedHashMap<>();
                for (Map.Entry<String, Object> attrEntry : attrs.entrySet()) {
                    String ldapAttr = attrEntry.getKey();
                    if (!mapping.containsKey(ldapAttr) && !"objectClass".equalsIgnoreCase(ldapAttr)) {
                        otherAttrs.put(ldapAttr, attrEntry.getValue());
                    }
                }

                if (!otherAttrs.isEmpty()) {
                    String otherJson = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(otherAttrs);
                    columnValues.put("other_attributes", otherJson);
                }

                String sql;
                if ("mariadb".equals(dbType)) {
                    sql = buildInsertOrUpdateMariaDB(columnValues);
                } else if ("cubrid".equals(dbType)) {
                    sql = buildInsertOrUpdateCUBRID(columnValues);
                } else if ("postgresql".equals(dbType)) {
                    sql = buildInsertOrUpdatePostgreSQL(columnValues);
                } else if ("tibero".equals(dbType)) {
                    sql = buildInsertOrUpdateTibero(columnValues);
                } else if ("oracle".equals(dbType)) {
                    sql = buildInsertOrUpdateOracle(columnValues);
                } else {
                    throw new IllegalArgumentException("지원하지 않는 DB 유형: " + dbType);
                }

                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    int idx = 1;

                    if ("cubrid".equals(dbType)) {
                        stmt.setString(idx++, columnValues.get("dn"));

                        for (Map.Entry<String, String> entry1 : columnValues.entrySet()) {
                            if (!"dn".equalsIgnoreCase(entry1.getKey())) {
                                stmt.setString(idx++, entry1.getValue());
                            }
                        }

                        for (String val : columnValues.values()) {
                            stmt.setString(idx++, val);
                        }

                    } else if ("mariadb".equals(dbType)) {
                        for (String val : columnValues.values()) {
                            stmt.setString(idx++, val);
                        }

                        for (Map.Entry<String, String> entry2 : columnValues.entrySet()) { // entry → entry2
                            if (!"dn".equalsIgnoreCase(entry2.getKey())) {
                                stmt.setString(idx++, entry2.getValue());
                            }
                        }
                    } else if ("postgresql".equals(dbType)) {
                        for (String val : columnValues.values()) {
                            stmt.setString(idx++, val);
                        }
                    } else if ("tibero".equals(dbType)) {
                        // 1. USING 절 dn
                        stmt.setString(idx++, columnValues.get("dn"));

                        // 2. UPDATE SET col1 = ?, col2 = ?, ...
                        for (Map.Entry<String, String> entry3 : columnValues.entrySet()) {
                            if (!"dn".equalsIgnoreCase(entry3.getKey())) {
                                stmt.setString(idx++, entry3.getValue());
                            }
                        }

                        // 3. INSERT INTO (...) VALUES (?, ?, ...)
                        for (String val : columnValues.values()) {
                            stmt.setString(idx++, val);
                        }
                    } else if ("oracle".equals(dbType)) {
                        stmt.setString(idx++, columnValues.get("dn")); // USING 절

                        for (Map.Entry<String, String> entry3 : columnValues.entrySet()) {
                            if (!"dn".equalsIgnoreCase(entry3.getKey())) {
                                stmt.setString(idx++, entry3.getValue()); // UPDATE SET
                            }
                        }

                        for (String val : columnValues.values()) {
                            stmt.setString(idx++, val); // INSERT VALUES
                        }
                    }

                    stmt.executeUpdate();
                    count++;
                }
            }
            log.info("[{}] DB에 동기화된 entry 수: {}", systemName, count);
            updateSyncUpdatedAt(systemName);
            log.info("[{}] Sync 완료 - 삽입/갱신: {}, 삭제: {}", systemName, count, (entries.size() - count));
            return "Sync 완료! 총 " + count + "개의 entry가 동기화되었고, 삭제된 DN 수: " + (entries.size() - count);
        } catch (Exception e) {
            log.error("[{}] 동기화 중 오류 발생", systemName, e);
            throw e;
        } finally {
            dataSource.close();
        }
    }

    // ***MariaDB & Cubrid DB 분할!

    private String buildInsertOrUpdateMariaDB(Map<String, String> columnValues) {
        // Maria DB일 경우 사용할 SQL 문
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        StringBuilder updates = new StringBuilder();

        for (String col : columnValues.keySet()) {
            if (columns.length() > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append("`").append(col).append("`");
            placeholders.append("?");

            if (!"dn".equalsIgnoreCase(col)) {
                if (updates.length() > 0)
                    updates.append(", ");
                updates.append("`").append(col).append("`=VALUES(`").append(col).append("`)");
            }
        }

        return "INSERT INTO ldap_entries (" + columns + ") VALUES (" + placeholders + ")"
                + (updates.length() > 0 ? " ON DUPLICATE KEY UPDATE " + updates : "");
    }

    private String buildInsertOrUpdateCUBRID(Map<String, String> columnValues) {
        // Cubrid DB일 경우 사용할 sql 문
        StringBuilder sql = new StringBuilder();

        // 1. MERGE 기본 구문
        sql.append(
                "MERGE INTO ldap_entries target USING (SELECT ? AS dn FROM db_root) source ON target.dn = source.dn ");

        // 2. UPDATE 구문
        sql.append("WHEN MATCHED THEN UPDATE SET ");
        boolean first = true;
        for (String col : columnValues.keySet()) {
            if (!col.equalsIgnoreCase("dn")) {
                if (!first)
                    sql.append(", ");
                sql.append(col).append(" = ?");
                first = false;
            }
        }

        // 3. INSERT 구문
        sql.append(" WHEN NOT MATCHED THEN INSERT (");
        sql.append(String.join(", ", columnValues.keySet()));
        sql.append(") VALUES (");
        sql.append("?,".repeat(columnValues.size()));
        sql.setLength(sql.length() - 1); // 마지막 콤마 제거
        sql.append(")");

        return sql.toString();
    }

    private String buildInsertOrUpdatePostgreSQL(Map<String, String> columnValues) {
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        StringBuilder updates = new StringBuilder();

        for (String col : columnValues.keySet()) {
            if (columns.length() > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append("\"").append(col).append("\""); // PostgreSQL은 컬럼명 큰따옴표로 감싸야 함
            placeholders.append("?");

            if (!"dn".equalsIgnoreCase(col)) {
                if (updates.length() > 0)
                    updates.append(", ");
                updates.append("\"").append(col).append("\"=EXCLUDED.").append("\"").append(col).append("\"");
            }
        }

        return "INSERT INTO ldap_entries (" + columns + ") VALUES (" + placeholders + ")"
                + (updates.length() > 0 ? " ON CONFLICT (dn) DO UPDATE SET " + updates : "");
    }

    private String buildInsertOrUpdateTibero(Map<String, String> columnValues) {
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        StringBuilder updates = new StringBuilder();

        for (String col : columnValues.keySet()) {
            if (columns.length() > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append(col);
            placeholders.append("?");

            if (!"dn".equalsIgnoreCase(col)) {
                if (updates.length() > 0)
                    updates.append(", ");
                updates.append(col).append(" = ?");
            }
        }

        return "MERGE INTO ldap_entries target " +
                "USING (SELECT ? AS dn FROM DUAL) source ON (target.dn = source.dn) " +
                "WHEN MATCHED THEN UPDATE SET " + updates +
                " WHEN NOT MATCHED THEN INSERT (" + columns + ") VALUES (" + placeholders + ")";
    }

    private String buildInsertOrUpdateOracle(Map<String, String> columnValues) {
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();
        StringBuilder updates = new StringBuilder();

        for (String col : columnValues.keySet()) {
            if (columns.length() > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append(col);
            placeholders.append("?");

            if (!"dn".equalsIgnoreCase(col)) {
                if (updates.length() > 0)
                    updates.append(", ");
                updates.append(col).append(" = ?");
            }
        }

        return "MERGE INTO ldap_entries target " +
                "USING (SELECT ? AS dn FROM dual) source ON (target.dn = source.dn) " +
                "WHEN MATCHED THEN UPDATE SET " + updates +
                " WHEN NOT MATCHED THEN INSERT (" + columns + ") VALUES (" + placeholders + ")";
    }

    private String syncToLdapServer(String systemName, Map<String, Object> config) throws Exception {
        List<Map<String, Object>> entries = getLdapEntries();
        LDAPConnection targetConn = createTargetLdapConnection(config);
        String targetBaseDn = extract(config.get("targetBaseDn"));

        int count = 0;
        for (Map<String, Object> entry : entries) {
            String dn = extract(entry.get("dn"));
            if (dn.equalsIgnoreCase(targetBaseDn)) {
                continue;
            }

            if (dn.toLowerCase().contains("ou=syncconfigs")) {
                System.out.println("제외된 DN: " + dn);
                continue;
            }

            Map<String, Object> attrs = (Map<String, Object>) entry.get("attributes");

            Entry newEntry = new Entry(dn);
            for (Map.Entry<String, Object> attr : attrs.entrySet()) {
                String key = attr.getKey();
                Object val = attr.getValue();

                if ("userPassword".equalsIgnoreCase(key)) {
                    String rawPw = null;
                    if (val instanceof String) {
                        rawPw = (String) val;
                    } else if (val instanceof List<?>) {
                        List<?> list = (List<?>) val;
                        if (!list.isEmpty())
                            rawPw = list.get(0).toString();
                    }

                    if (rawPw != null) {
                        // 사전 인코딩된 값이면 제거하고 재해싱
                        if (rawPw.startsWith("{")) {
                            System.out.println("사전 인코딩된 비밀번호 감지됨 → 무시하고 해싱 처리");
                            rawPw = stripHash(rawPw); // {SSHA256}abc123 → abc123
                        }
                        newEntry.addAttribute("userPassword", hashSHA(rawPw));
                    }
                } else {
                    // 일반 속성 처리
                    if (val instanceof List<?>) {
                        List<String> strList = new ArrayList<>();
                        for (Object o : (List<?>) val) {
                            strList.add(String.valueOf(o));
                        }
                        newEntry.addAttribute(key, strList);
                    } else if (val instanceof String) {
                        newEntry.addAttribute(key, (String) val);
                    }
                }
            }

            try {
                System.out.println(newEntry);
                System.out.println("추가중 --------------------");
                targetConn.add(newEntry);
            } catch (LDAPException e) {
                if (e.getResultCode() == ResultCode.ENTRY_ALREADY_EXISTS) {
                    ModifyRequest modifyRequest = buildModifyRequest(newEntry);
                    targetConn.modify(modifyRequest);
                } else {
                    System.out.println(e);
                    throw e;
                }
            }

            count++;
        }
        updateSyncUpdatedAt(systemName);
        targetConn.close();
        return "LDAP 간 동기화 완료: 총 " + count + "개의 entry 복사됨";
    }

    private String stripHash(String hashed) {
        int idx = hashed.indexOf('}');
        if (idx != -1)
            return hashed.substring(idx + 1);
        return hashed;
    }

    private String hashSHA(String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(password.getBytes("UTF-8"));
        return "{SHA}" + Base64.getEncoder().encodeToString(digest);
    }

    private ModifyRequest buildModifyRequest(Entry newEntry) {
        List<Modification> mods = new ArrayList<>();
        for (Attribute attr : newEntry.getAttributes()) {
            mods.add(new Modification(ModificationType.REPLACE, attr.getName(), attr.getValues()));
        }
        return new ModifyRequest(newEntry.getDN(), mods);
    }

    private Map<String, Object> getDbConfigFromLdap(String systemName) throws Exception {
        // 3. 현재로는 고정된 o=dsmentoring을 받음 추후 이부분을 수정, ou=syncConfigs는 괜찮은듯
        return getAttributesFromDn("system=싱크정보,systemName=" + systemName + ",ou=syncConfigs,o=dsmentoring");
    }

    private Map<String, String> getAttributeMappingFromLdap(String systemName) throws Exception {
        Map<String, Object> attrs = getAttributesFromDn(
                "userMap=매핑정보,systemName=" + systemName + ",ou=syncConfigs,o=dsmentoring");
        if (attrs == null)
            return null;

        Map<String, String> result = new LinkedHashMap<>();
        Set<String> ignoreKeys = Set.of(
                "objectClass", "createdAt", "updatedAt", "systemMapping", "systemName", "userMap", "orgMap");

        for (Map.Entry<String, Object> entry : attrs.entrySet()) {
            String key = entry.getKey();
            if (!ignoreKeys.contains(key)) {
                result.put(key, extract(entry.getValue()));
            }
        }
        return result;
    }

    private Map<String, Object> getAttributesFromDn(String dn) throws Exception {
        // 4. 정부디렉토리 syncConfigs에 있는 데이터를 가져옴
        LdapSearchEntryRequest request = new LdapSearchEntryRequest();
        request.setSearchBase(dn);
        request.setSearchFilter("(objectClass=*)");
        request.setAttributesInput(List.of("*"));

        List<Map<String, Object>> result = ldapSearchEntryService.searchLdapEntries(request);
        if (result.isEmpty()) {
            return null;
        }

        return (Map<String, Object>) result.get(0).get("attributes");
    }

    private List<Map<String, Object>> getLdapEntries() throws Exception {
        LdapSearchEntryRequest searchRequest = new LdapSearchEntryRequest();
        searchRequest.setSearchBase("o=dsmentoring");
        searchRequest.setSearchFilter("(objectClass=*)");
        searchRequest.setAttributesInput(List.of("*"));

        List<Map<String, Object>> all = ldapSearchEntryService.searchLdapEntries(searchRequest);

        return all.stream()
                .filter(e -> {
                    String dn = String.valueOf(e.get("dn")).toLowerCase();
                    return !dn.contains("ou=syncconfigs");
                })
                .toList();
    }

    // LDAP2LDAP 연결용 createDataSource 코드를 대체함
    private LDAPConnection createTargetLdapConnection(Map<String, Object> config) throws LDAPException {
        return new LDAPConnection(
                extract(config.get("dbHost")),
                Integer.parseInt(extract(config.get("dbPort"))),
                extract(config.get("dbUser")),
                extract(config.get("dbPassword")));
    }

    private HikariDataSource createDataSource(Map<String, Object> config) {
        HikariConfig hikari = new HikariConfig();

        // DB 종류에 따라 JDBC 다르게 수정
        String dbType = extract(config.get("dbType")).toLowerCase();
        String dbUrl;
        if ("cubrid".equals(dbType)) {
            dbUrl = "jdbc:CUBRID:" +
                    extract(config.get("dbHost")) + ":" +
                    extract(config.get("dbPort")) + ":" +
                    extract(config.get("dbName")) + ":" +
                    extract(config.get("dbUser")) + ":" +
                    extract(config.get("dbPassword")) + ":";

            // CUBRID는 URL에 계정 정보를 넣기 때문에 setUsername/setPassword 필요 없음
            hikari.setJdbcUrl(dbUrl);
            hikari.setDriverClassName(extract(config.get("dbDriver")));

        } else if ("tibero".equals(dbType)) {
            dbUrl = "jdbc:tibero:thin:@" +
                    extract(config.get("dbHost")) + ":" +
                    extract(config.get("dbPort")) + ":" +
                    extract(config.get("dbName"));

            hikari.setJdbcUrl(dbUrl);
            hikari.setUsername(extract(config.get("dbUser")));
            hikari.setPassword(extract(config.get("dbPassword")));
            hikari.setDriverClassName("com.tmax.tibero.jdbc.TbDriver");
        } else if ("oracle".equals(dbType)) {
            dbUrl = "jdbc:oracle:thin:@" +
                    extract(config.get("dbHost")) + ":" +
                    extract(config.get("dbPort")) + ":" +
                    extract(config.get("dbName"));

            hikari.setJdbcUrl(dbUrl);
            hikari.setUsername(extract(config.get("dbUser")));
            hikari.setPassword(extract(config.get("dbPassword")));
            hikari.setDriverClassName("oracle.jdbc.OracleDriver");
        } else {
            dbUrl = "jdbc:" + dbType + "://" +
                    extract(config.get("dbHost")) + ":" +
                    extract(config.get("dbPort")) + "/" +
                    extract(config.get("dbName"));

            hikari.setJdbcUrl(dbUrl);
            hikari.setUsername(extract(config.get("dbUser")));
            hikari.setPassword(extract(config.get("dbPassword")));
            hikari.setDriverClassName(extract(config.get("dbDriver")));
        }

        System.out.println("[DEBUG] DB URL: " + dbUrl);
        System.out.println("[DEBUG] DB USER: " + extract(config.get("dbUser")));
        return new HikariDataSource(hikari);
    }

    private String extract(Object value) {
        if (value instanceof String)
            return (String) value;
        if (value instanceof List<?>)
            return String.join(",", (List<String>) value);
        return null;
    }

    private String extractList(Object value) {
        if (value instanceof String)
            return (String) value;
        if (value instanceof List<?>) {
            List<?> list = (List<?>) value;
            List<String> stringList = new ArrayList<>();
            for (Object o : list) {
                stringList.add(String.valueOf(o));
            }
            return String.join(",", stringList);
        }
        return null;
    }

    private void updateSyncUpdatedAt(String systemName) throws LDAPException {
        String dn = "system=싱크정보,systemName=" + systemName + ",ou=syncConfigs,o=dsmentoring";
        String now = java.time.LocalDateTime.now().toString();

        Modification mod = new Modification(ModificationType.REPLACE, "updatedAt", now);
        ModifyRequest modifyRequest = new ModifyRequest(dn, mod);

        ldapConnection.modify(modifyRequest);
        System.out.println("updatedAt 수정 완료: " + now);
    }
}
