package com.emsi;

public class App {
    public int addition(int a, int b) {
        return a + b;
    }

    public static void main(String[] args) {
        VulnerableService service = new VulnerableService();
        String html = service.renderWelcomePage("EMSI");
        String token = service.generateSessionToken();
        System.out.println("Application DevOps EMSI ! " + html + " | " + token);
    }
}