package com.dsmentoring.ldapapi.service.auth;

import com.dsmentoring.ldapapi.utils.AESUtil;
import com.dsmentoring.ldapapi.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Value("${ldap.bind-dn}")
    private String storedBindDn;

    @Value("${ldap.password}")
    private String encryptedStoredPassword; // AES 암호화된 비밀번호

    private final JwtUtil jwtUtil; // JWT 유틸 주입

    @Autowired
    public AuthService(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public String authenticate(String inputBindDn, String inputPassword) {
        try {
            // AES 복호화하여 저장된 LDAP 비밀번호 가져오기
            String decryptedPassword = AESUtil.decrypt(encryptedStoredPassword);

            // User가 입력한 PW와 복호화한 LDAP PW 결과 비교
            if (storedBindDn.equals(inputBindDn) && decryptedPassword.equals(inputPassword)) {
                // 동일할 시 JWT 토큰 생성 후 반환
                return jwtUtil.generateToken(inputBindDn);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // 로그인 실패 시 null 반환
    }
}
