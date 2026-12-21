package com.emsi;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Random;

/**
 * Service contenant volontairement des vulnérabilités de sécurité (SAST)
 * pour la démonstration avec SonarQube.
 */
public class VulnerableService {

    // Vulnérabilité 1 : Identifiants codés en dur (Hardcoded Credentials - CWE-798)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/emsi_db";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "SuperSecretPassword123!";

    // Mauvaise pratique : utilisation de java.util.Random pour des jetons de sécurité (CWE-330)
    private final Random insecureRandom = new Random();

    /**
     * Vulnérabilité 2 : Injection SQL (SQL Injection - CWE-89).
     * Concaténation directe des entrées utilisateur dans une requête SQL.
     */
    public boolean authenticateUser(String username, String password) {
        String query = "SELECT * FROM users WHERE username = '" + username + "' AND password = '" + password + "'";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            return rs.next();
        } catch (Exception e) {
            // Mauvaise pratique : bloc catch vide / silencieux
        }
        return false;
    }

    /**
     * Vulnérabilité 3 : Cross-Site Scripting réfléchi (XSS - CWE-79).
     * Inclusion directe d'une entrée utilisateur non échappée dans du HTML.
     */
    public String renderWelcomePage(String userInput) {
        return "<html><body><h1>Bienvenue, " + userInput + " !</h1></body></html>";
    }

    /**
     * Vulnérabilité 4 : Injection de commande OS (Command Injection - CWE-78).
     */
    public Process pingHost(String host) throws IOException {
        return Runtime.getRuntime().exec("ping -c 1 " + host);
    }

    /**
     * Vulnérabilité 5 : Traversée de chemin (Path Traversal - CWE-22).
     */
    public File getUploadedFile(String filename) {
        return new File("/var/data/uploads/" + filename);
    }

    /**
     * Vulnérabilité 6 : Algorithme de hachage cryptographique faible MD5 (CWE-327).
     */
    public String hashPasswordWeak(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(password.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Mauvaise pratique : génération de token avec un PRNG non sécurisé.
     */
    public String generateSessionToken() {
        return "TOKEN-" + insecureRandom.nextInt(1000000);
    }
}
