package com.hms.projectSpringBoot.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards Prometheus / Grafana / Actuator monitoring assets (audit P2).
 */
class ObservabilityConfigFilesTest {

    @Test
    void prometheusScrapeTargetsBackendActuator() throws Exception {
        Path conf = resolve("docker/prometheus/prometheus.yml");
        assertTrue(Files.isRegularFile(conf), "prometheus.yml missing");
        String yml = Files.readString(conf);
        assertTrue(yml.contains("backend:8080"), "must scrape backend service");
        assertTrue(yml.contains("/actuator/prometheus"), "Micrometer path required");
        assertTrue(yml.contains("hms-backend"), "job label expected");
    }

    @Test
    void grafanaProvisioningPresent() throws Exception {
        assertTrue(Files.isRegularFile(resolve("docker/grafana/provisioning/datasources/datasource.yml")));
        assertTrue(Files.isRegularFile(resolve("docker/grafana/provisioning/dashboards/dashboards.yml")));
        assertTrue(Files.isRegularFile(resolve("docker/grafana/dashboards/hms-backend.json")));
        String ds = Files.readString(resolve("docker/grafana/provisioning/datasources/datasource.yml"));
        assertTrue(ds.contains("prometheus:9090"), "Grafana → Prometheus URL");
    }

    @Test
    void applicationPropertiesExposePrometheus() throws Exception {
        Path props = resolve("projectSpringBoot/src/main/resources/application.properties");
        String text = Files.readString(props);
        assertTrue(text.contains("management.endpoints.web.exposure.include"), "actuator exposure");
        assertTrue(text.toLowerCase().contains("prometheus"), "prometheus export");
    }

    private static Path resolve(String relative) {
        Path cwd = Path.of("").toAbsolutePath();
        Path[] candidates = {
                cwd.resolve("../" + relative),
                cwd.resolve(relative),
                cwd.getParent() != null ? cwd.getParent().resolve(relative) : null
        };
        for (Path p : candidates) {
            if (p != null && Files.exists(p)) {
                return p;
            }
        }
        Path dir = cwd;
        for (int i = 0; i < 5 && dir != null; i++) {
            Path p = dir.resolve(relative);
            if (Files.exists(p)) {
                return p;
            }
            dir = dir.getParent();
        }
        return cwd.resolve(relative);
    }
}
