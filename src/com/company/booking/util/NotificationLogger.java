package com.company.booking.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public final class NotificationLogger {
    // Ghi thông báo ra console và lưu vào file logs/app.log.
    private static final Path LOG_PATH = Paths.get("logs", "app.log");

    private NotificationLogger() {
    }

    // Ghi một dòng log thông báo kèm timestamp.
    public static void log(String message) {
        String line = "[" + LocalDateTime.now() + "] " + message;
        System.out.println("[THÔNG BÁO] " + message);
        try {
            Files.createDirectories(LOG_PATH.getParent());
            Files.write(
                    LOG_PATH,
                    (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException ex) {
            System.out.println("Không thể ghi log thông báo: " + ex.getMessage());
        }
    }
}
