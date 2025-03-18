package com.dsmentoring.ldapapi.controller;

import com.dsmentoring.ldapapi.dto.schema.LdapUpdateSchemaRequest;
import com.dsmentoring.ldapapi.service.schema.LdapUpdateSchemaService;
import com.dsmentoring.ldapapi.dto.schema.LdapDeleteSchemaRequest;
import com.dsmentoring.ldapapi.service.schema.LdapDeleteSchemaService;
import com.dsmentoring.ldapapi.dto.schema.LdapRegisterSchemaRequest;
import com.dsmentoring.ldapapi.service.schema.LdapRegisterSchemaService;
import com.dsmentoring.ldapapi.dto.schema.LdapSearchAllSchemaResponse;
import com.dsmentoring.ldapapi.service.schema.LdapSearchAllSchemaService;
import com.dsmentoring.ldapapi.dto.schema.LdapSearchSchemaRequest;
import com.dsmentoring.ldapapi.dto.schema.LdapSearchSchemaResponse;
import com.dsmentoring.ldapapi.service.schema.LdapSearchSchemaService;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldif.LDIFException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ldap/schema")
public class LdapSchemaController {
    @Autowired
    private LdapSearchSchemaService ldapSearchSchemaService;

    @Autowired
    private LdapSearchAllSchemaService ldapSearchAllSchemaService;

    @Autowired
    private LdapRegisterSchemaService ldapRegisterSchemaService;

    @Autowired
    private LdapDeleteSchemaService ldapDeleteSchemaService;

    @Autowired
    private LdapUpdateSchemaService ldapUpdateSchemaService;

    @PostMapping("/search_schema")
    public ResponseEntity<LdapSearchSchemaResponse> getSchemaForObjectClass(
            @RequestBody LdapSearchSchemaRequest request) {
        try {
            LdapSearchSchemaResponse response = ldapSearchSchemaService.getSchemaForObjectClass(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/search_all_schema")
    public ResponseEntity<LdapSearchAllSchemaResponse> getAllSchemaNames() {
        try {
            LdapSearchAllSchemaResponse response = ldapSearchAllSchemaService.getAllSchemaNames();
            return ResponseEntity.ok(response);
        } catch (LDAPException e) {
            return ResponseEntity.status(500).body(new LdapSearchAllSchemaResponse());
        }
    }

    @PostMapping("/register_schema")
    public String registerSchema(@RequestBody LdapRegisterSchemaRequest request) {
        try {
            return ldapRegisterSchemaService.registerSchema(request);
        } catch (LDAPException e) {
            return "LDAP Schema 등록 실패: " + e.getMessage();
        }
    }

    @DeleteMapping("/delete_schema")
    public ResponseEntity<String> deleteSchema(@RequestBody LdapDeleteSchemaRequest request) {
        try {
            String response = ldapDeleteSchemaService.deleteSchema(request);
            return ResponseEntity.ok(response);
        } catch (LDAPException e) {
            return ResponseEntity.status(500).body("LDAP Schema 삭제 중 오류 발생: " + e.getMessage());
        }
    }

    @PostMapping("/update_schema")
    public String updateSchema(@RequestBody LdapUpdateSchemaRequest request) {
        try {
            return ldapUpdateSchemaService.updateSchema(request);
        } catch (LDAPException e) {
            return "LDAP Schema 업데이트 실패: " + e.getMessage();
        }
    }
}
