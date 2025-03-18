package com.dsmentoring.ldapapi.config;

import com.dsmentoring.ldapapi.utils.AESUtil;
import com.unboundid.ldap.sdk.LDAPConnection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LdapConfig {

    @Value("${ldap.host}")
    private String host;

    @Value("${ldap.port}")
    private int port;

    @Value("${ldap.bind-dn}")
    private String bindDn;

    @Value("${ldap.password}")
    private String encryptedPassword;

    @Bean
    public LDAPConnection ldapConnection() throws Exception {
        String decryptedPassword = AESUtil.decrypt(encryptedPassword); // 🔹 AES 복호화
        LDAPConnection connection = new LDAPConnection(host, port, bindDn, decryptedPassword);

        if (connection.isConnected()) {
            System.out.println("✅ LDAP Connected Successfully");
        } else {
            throw new RuntimeException("❌ Failed to connect to LDAP server");
        }
        return connection;
    }
}
