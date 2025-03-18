package com.dsmentoring.ldapapi.utils;

public class Test {
    public static void main(String[] args) {
        try {
            String encryptedPassword = AESUtil.encrypt("dirmanager");
            System.out.println("암호화된 비밀번호: " + encryptedPassword);

            String decryptedPassword = AESUtil.decrypt(encryptedPassword);
            System.out.println("복호화된 비밀번호: " + decryptedPassword);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
