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

@Service
public class SyncExecuteService {

    @Autowired
    private LdapSearchEntryService ldapSearchEntryService;

    public String syncToDatabase(String systemName) throws Exception {
        Map<String, Object> dbConfig = getDbConfigFromLdap(systemName);
        Map<String, String> mapping = getAttributeMappingFromLdap(systemName);

        if (dbConfig == null || mapping == null) {
            throw new IllegalArgumentException("LDAP에서 DB 설정 또는 매핑 정보를 찾을 수 없습니다: " + systemName);
        }

        HikariDataSource dataSource = createDataSource(dbConfig);
        List<Map<String, Object>> entries = getLdapEntries();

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
                    try (PreparedStatement deleteStmt = conn.prepareStatement("DELETE FROM ldap_entries WHERE dn = ?")) {
                        deleteStmt.setString(1, dn);
                        deleteStmt.executeUpdate();
                    }
                }
                System.out.println("삭제된 DN 수: " + dnToDelete.size());
            }

            // LDAP 데이터 → DB 삽입/업데이트
            int count = 0;
            for (Map<String, Object> entry : entries) {
                Map<String, Object> attrs = (Map<String, Object>) entry.get("attributes");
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

                StringBuilder columns = new StringBuilder();
                StringBuilder placeholders = new StringBuilder();
                StringBuilder updates = new StringBuilder();
                List<String> values = new ArrayList<>();

                for (Map.Entry<String, String> col : columnValues.entrySet()) {
                    String colName = col.getKey();
                    String colValue = col.getValue();

                    if (columns.length() > 0) {
                        columns.append(", ");
                        placeholders.append(", ");
                    }

                    columns.append("`").append(colName).append("`");
                    placeholders.append("?");
                    values.add(colValue);

                    if (!"dn".equalsIgnoreCase(colName)) {
                        if (updates.length() > 0) updates.append(", ");
                        updates.append("`").append(colName).append("`=VALUES(`").append(colName).append("`)");
                    }
                }

                String sql = "INSERT INTO ldap_entries (" + columns + ") VALUES (" + placeholders + ")"
                        + (updates.length() > 0 ? " ON DUPLICATE KEY UPDATE " + updates : "");

                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    for (int i = 0; i < values.size(); i++) {
                        stmt.setString(i + 1, values.get(i));
                    }
                    stmt.executeUpdate();
                    count++;
                }
            }

            return "Sync 완료! 총 " + count + "개의 entry가 동기화되었고, 삭제된 DN 수: " + (entries.size() - count);
        } finally {
            dataSource.close();
        }
    }

    private Map<String, Object> getDbConfigFromLdap(String systemName) throws Exception {
        return getAttributesFromDn("systemName=" + systemName + ",ou=syncConfigs,o=dsmentoring");
    }

    private Map<String, String> getAttributeMappingFromLdap(String systemName) throws Exception {
        Map<String, Object> attrs = getAttributesFromDn("systemMapping=" + systemName + ",ou=syncMapping,o=dsmentoring");
        if (attrs == null) return null;

        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : attrs.entrySet()) {
            String key = entry.getKey();
            if (!key.equalsIgnoreCase("createdAt")
                    && !key.equalsIgnoreCase("updatedAt")
                    && !key.equalsIgnoreCase("systemMapping")) {
                result.put(key, extract(entry.getValue()));
            }
        }
        return result;
    }

    private Map<String, Object> getAttributesFromDn(String dn) throws Exception {
        LdapSearchEntryRequest request = new LdapSearchEntryRequest();
        request.setSearchBase(dn);
        request.setSearchFilter("(objectClass=*)");
        request.setAttributesInput(List.of("*"));

        List<Map<String, Object>> result = ldapSearchEntryService.searchLdapEntries(request);
        if (result.isEmpty()) return null;

        return (Map<String, Object>) result.get(0).get("attributes");
    }

    private List<Map<String, Object>> getLdapEntries() throws Exception {
        LdapSearchEntryRequest searchRequest = new LdapSearchEntryRequest();
        searchRequest.setSearchBase("o=dsmentoring");
        searchRequest.setSearchFilter("(objectClass=*)");
        searchRequest.setAttributesInput(List.of("*"));

        return ldapSearchEntryService.searchLdapEntries(searchRequest);
    }

    private HikariDataSource createDataSource(Map<String, Object> config) {
        HikariConfig hikari = new HikariConfig();
        String dbUrl = "jdbc:" + extract(config.get("dbType")) + "://" +
                extract(config.get("dbHost")) + ":" +
                extract(config.get("dbPort")) + "/" +
                extract(config.get("dbName"));

        hikari.setJdbcUrl(dbUrl);
        hikari.setUsername(extract(config.get("dbUser")));
        hikari.setPassword(extract(config.get("dbPassword")));
        hikari.setDriverClassName(extract(config.get("dbDriver")));
        return new HikariDataSource(hikari);
    }

    private String extract(Object value) {
        if (value instanceof String) return (String) value;
        if (value instanceof List<?>) return String.join(",", (List<String>) value);
        return null;
    }

    private String extractList(Object value) {
        if (value instanceof String) return (String) value;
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
}
