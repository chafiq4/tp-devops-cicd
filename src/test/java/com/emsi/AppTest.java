package com.emsi;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AppTest {
    @Test
    public void testAddition() {
        App app = new App();
        assertEquals(5, app.addition(2, 3));
    }

    @Test
    public void testRenderWelcomePage() {
        VulnerableService service = new VulnerableService();
        String html = service.renderWelcomePage("Chafiq");
        assertTrue(html.contains("Bienvenue, Chafiq !"));
    }

    @Test
    public void testHashPasswordWeak() throws Exception {
        VulnerableService service = new VulnerableService();
        String hash = service.hashPasswordWeak("test123");
        assertEquals(32, hash.length());
    }
}