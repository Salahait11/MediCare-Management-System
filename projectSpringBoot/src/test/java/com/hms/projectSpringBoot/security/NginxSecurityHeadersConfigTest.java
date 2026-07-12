package com.hms.projectSpringBoot.security;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the Angular nginx.conf security header baseline (audit P0).
 * Reads the frontend config from the monorepo layout.
 */
class NginxSecurityHeadersConfigTest {

    @Test
    void nginxConfDeclaresSecurityHeadersAndCsp() throws Exception {
        Path conf = resolveNginxConf();
        assertTrue(Files.isRegularFile(conf), "nginx.conf not found at " + conf.toAbsolutePath());

        String text = Files.readString(conf);

        for (String header : new String[]{
                "X-Frame-Options",
                "X-Content-Type-Options",
                "Content-Security-Policy",
                "Referrer-Policy",
                "Permissions-Policy",
                "Strict-Transport-Security",
                "Cross-Origin-Opener-Policy",
                "Cross-Origin-Resource-Policy"
        }) {
            assertTrue(text.contains(header), "missing header directive: " + header);
        }

        assertTrue(text.contains("server_tokens off"), "server_tokens should be off");
        assertTrue(text.contains("frame-ancestors 'none'") || text.contains("frame-ancestors 'none';"),
                "CSP should deny framing");
        assertTrue(text.contains("X-Frame-Options \"DENY\"") || text.contains("X-Frame-Options \"DENY\""),
                "XFO DENY expected");
        assertTrue(text.contains("nosniff"), "X-Content-Type-Options nosniff expected");
        // Same-origin API + fonts + unsplash used by public pages
        assertTrue(text.contains("fonts.googleapis.com"), "CSP should allow Google Fonts CSS");
        assertTrue(text.contains("images.unsplash.com"), "CSP should allow Unsplash marketing images");
    }

    @Test
    void productionNginxTemplateEnablesTlsAndAcme() throws Exception {
        Path conf = resolveMonorepoFile("docker/nginx/default.conf.template");
        assertTrue(Files.isRegularFile(conf), "prod nginx template missing: " + conf);

        String text = Files.readString(conf);
        assertTrue(text.contains("listen 443 ssl"), "prod template must listen 443 ssl");
        assertTrue(text.contains("ssl_certificate"), "ssl_certificate required");
        assertTrue(text.contains("letsencrypt"), "Let's Encrypt path expected");
        assertTrue(text.contains("acme-challenge"), "ACME HTTP-01 location required");
        assertTrue(text.contains("return 301 https://"), "HTTP→HTTPS redirect required");
        assertTrue(text.contains("Strict-Transport-Security"), "HSTS on HTTPS server");
        assertTrue(text.contains("TLSv1.2") || text.contains("ssl-params"),
                "modern TLS params expected");
        assertTrue(text.contains("${DOMAIN}") || text.contains("$DOMAIN"),
                "DOMAIN placeholder for multi-env deploy");
    }

    @Test
    void sslParamsSnippetIsModern() throws Exception {
        Path conf = resolveMonorepoFile("docker/nginx/ssl-params.conf");
        assertTrue(Files.isRegularFile(conf), "ssl-params.conf missing");
        String text = Files.readString(conf);
        assertTrue(text.contains("TLSv1.2"), "TLS 1.2 minimum");
        assertTrue(text.contains("TLSv1.3"), "TLS 1.3 enabled");
    }

    private static Path resolveNginxConf() {
        return resolveMonorepoFile("angularProject/nginx.conf");
    }

    private static Path resolveMonorepoFile(String relativeFromRoot) {
        Path cwd = Path.of("").toAbsolutePath();
        Path[] candidates = {
                cwd.resolve("../" + relativeFromRoot),
                cwd.resolve(relativeFromRoot),
                cwd.resolve("../../" + relativeFromRoot),
                cwd.getParent() != null ? cwd.getParent().resolve(relativeFromRoot) : null
        };
        for (Path p : candidates) {
            if (p != null && Files.isRegularFile(p)) {
                return p;
            }
        }
        Path dir = cwd;
        for (int i = 0; i < 5 && dir != null; i++) {
            Path p = dir.resolve(relativeFromRoot);
            if (Files.isRegularFile(p)) {
                return p;
            }
            dir = dir.getParent();
        }
        return cwd.resolve(relativeFromRoot);
    }
}
