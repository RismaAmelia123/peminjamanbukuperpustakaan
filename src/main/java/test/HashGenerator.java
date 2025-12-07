package test;

import util.PasswordUtil;

public class HashGenerator {
    public static void main(String[] args) {
        String password = "admin";
        String hashedPassword = PasswordUtil.hashPassword(password);
        System.out.println("Hashed password for 'admin': " + hashedPassword);
    }
}