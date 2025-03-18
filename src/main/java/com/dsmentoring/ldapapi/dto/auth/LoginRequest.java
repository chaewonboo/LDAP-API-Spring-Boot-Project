package com.dsmentoring.ldapapi.dto.auth;

public class LoginRequest {
    private String bindDn;
    private String password;

    // 기본 생성자
    public LoginRequest() {}

    // 생성자
    public LoginRequest(String bindDn, String password) {
        this.bindDn = bindDn;
        this.password = password;
    }

    // Getter & Setter
    public String getBindDn() {
        return bindDn;
    }

    public void setBindDn(String bindDn) {
        this.bindDn = bindDn;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
