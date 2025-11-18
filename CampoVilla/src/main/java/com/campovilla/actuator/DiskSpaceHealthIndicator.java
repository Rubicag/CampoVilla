package com.campovilla.actuator;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * Health Indicator para verificar espacio en disco
 */
@Component("diskSpace")
public class DiskSpaceHealthIndicator implements HealthIndicator {

    private static final long THRESHOLD_BYTES = 1024 * 1024 * 1024; // 1 GB

    @Override
    public Health health() {
        try {
            File root = new File("/");
            long freeSpace = root.getFreeSpace();
            long totalSpace = root.getTotalSpace();
            long usedSpace = totalSpace - freeSpace;
            
            double usedPercentage = (double) usedSpace / totalSpace * 100;

            if (freeSpace < THRESHOLD_BYTES) {
                return Health.down()
                        .withDetail("freeSpace", formatBytes(freeSpace))
                        .withDetail("totalSpace", formatBytes(totalSpace))
                        .withDetail("usedPercentage", String.format("%.2f%%", usedPercentage))
                        .withDetail("error", "Low disk space")
                        .build();
            }

            return Health.up()
                    .withDetail("freeSpace", formatBytes(freeSpace))
                    .withDetail("totalSpace", formatBytes(totalSpace))
                    .withDetail("usedPercentage", String.format("%.2f%%", usedPercentage))
                    .build();

        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }
}
