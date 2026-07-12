package com.hms.projectSpringBoot.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigFactoryTest {

    @Test
    void parseOriginsTrimsAndDropsEmpty() {
        List<String> o = CorsConfigFactory.parseOrigins(" https://a.ma , , http://localhost:4200/ ");
        assertEquals(List.of("https://a.ma", "http://localhost:4200"), o);
    }

    @Test
    void rejectsWildcardOrigin() {
        CorsProperties p = new CorsProperties();
        p.setAllowedOrigins("https://ok.ma,*");
        p.setAllowLocalhostPatterns(false);
        assertThrows(IllegalStateException.class, () -> CorsConfigFactory.build(p));
    }

    @Test
    void rejectsEmptyOrigins() {
        CorsProperties p = new CorsProperties();
        p.setAllowedOrigins("  , ");
        assertThrows(IllegalStateException.class, () -> CorsConfigFactory.build(p));
    }

    @Test
    void strictModeAllowsOnlyExactOrigin() {
        CorsProperties p = new CorsProperties();
        p.setAllowedOrigins("https://clinique-atlas.ma");
        p.setAllowLocalhostPatterns(false);

        CorsConfigurationSource source = CorsConfigFactory.build(p);
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/health");
        CorsConfiguration conf = source.getCorsConfiguration(req);
        assertNotNull(conf);

        assertNotNull(conf.checkOrigin("https://clinique-atlas.ma"));
        assertNull(conf.checkOrigin("http://localhost:4200"));
        assertNull(conf.checkOrigin("https://evil.example"));
        assertTrue(conf.getAllowedOriginPatterns() == null
                || conf.getAllowedOriginPatterns().isEmpty());
    }

    @Test
    void devModeAllowsLocalhostPatterns() {
        CorsProperties p = new CorsProperties();
        p.setAllowedOrigins("http://localhost:4200");
        p.setAllowLocalhostPatterns(true);

        CorsConfigurationSource source = CorsConfigFactory.build(p);
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/health");
        CorsConfiguration conf = source.getCorsConfiguration(req);
        assertNotNull(conf);

        assertNotNull(conf.checkOrigin("http://localhost:4200"));
        // pattern http://localhost:*
        assertNotNull(conf.checkOrigin("http://localhost:5173"));
        assertNull(conf.checkOrigin("https://evil.example"));
    }
}
