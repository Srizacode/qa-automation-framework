package com.qa.framework.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Takes a screenshot (used on failure). Returns raw bytes for Allure + saves a PNG copy. */
public final class ScreenshotUtil {

    private ScreenshotUtil() { }

    public static byte[] capture(WebDriver driver, String testName) {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        try {
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Files.write(dir.resolve(testName + "_" + ts + ".png"), png);
        } catch (IOException ignored) {
            // the Allure attachment is the important copy; file copy is a convenience
        }
        return png;
    }
}
