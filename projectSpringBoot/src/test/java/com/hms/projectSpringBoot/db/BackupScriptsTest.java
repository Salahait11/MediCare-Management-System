package com.hms.projectSpringBoot.db;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ensures backup / restore automation is present in the monorepo (audit P1).
 */
class BackupScriptsTest {

    @Test
    void backupScriptsExistAndUseMysqldump() throws Exception {
        Path backup = resolve("docker/backup/backup.sh");
        Path restore = resolve("docker/backup/restore.sh");
        Path entry = resolve("docker/backup/entrypoint.sh");
        Path dockerfile = resolve("docker/backup/Dockerfile");

        assertTrue(Files.isRegularFile(backup), "backup.sh missing");
        assertTrue(Files.isRegularFile(restore), "restore.sh missing");
        assertTrue(Files.isRegularFile(entry), "entrypoint.sh missing");
        assertTrue(Files.isRegularFile(dockerfile), "backup Dockerfile missing");

        String sh = Files.readString(backup).toLowerCase();
        assertTrue(sh.contains("mysqldump"), "backup must use mysqldump");
        assertTrue(sh.contains("single-transaction"), "InnoDB consistent dump");
        assertTrue(sh.contains("gzip"), "compressed dumps");
        assertTrue(sh.contains("retention") || sh.contains("mtime"), "retention pruning");
        assertTrue(
                sh.contains("backup_s3_uri")
                        || sh.contains("backup_rclone")
                        || sh.contains("backup_rsync"),
                "offsite hooks expected");
    }

    @Test
    void composeDefinesDbBackupService() throws Exception {
        Path compose = resolve("docker-compose.yml");
        String yml = Files.readString(compose);
        assertTrue(yml.contains("db-backup:"), "db-backup service in compose");
        assertTrue(yml.contains("backup") || yml.contains("profile"), "backup profile or service");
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
