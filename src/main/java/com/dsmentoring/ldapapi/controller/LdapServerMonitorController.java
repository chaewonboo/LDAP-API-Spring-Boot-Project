package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.monitor.LdapServerStatusResponse;
import com.dsmentoring.ldapapi.service.monitor.LdapServerStatusService;
import com.unboundid.ldap.sdk.LDAPException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ldap/status")
public class LdapServerMonitorController {
    @Autowired
    private LdapServerStatusService ldapServerStatusService;

    @GetMapping("/server_status")
    public ResponseEntity<LdapServerStatusResponse> getLdapServerStatus() {
        try {
            LdapServerStatusResponse response = ldapServerStatusService.getLdapServerStatus();
            return ResponseEntity.ok(response);
        } catch (LDAPException e) {
            return ResponseEntity.status(500).body(null);
        }
    }
}
