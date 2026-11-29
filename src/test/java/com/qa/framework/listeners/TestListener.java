package com.qa.framework.listeners;

import com.qa.framework.driver.DriverManager;
import com.qa.framework.utils.ScreenshotUtil;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

/**
 * REPORTING - runs automatically around every test:
 *  - logs start / pass / fail
 *  - attaches a screenshot to Allure when a UI test fails
 *  - writes target/execution-times.csv (test, status, seconds) -> use it for the
 *    "manual vs automated" comparison in the dissertation
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);
    private static final Path CSV = Paths.get("target", "execution-times.csv");
    private long suiteStart;

    @Override
    public void onStart(ISuite suite) {
        suiteStart = System.currentTimeMillis();
        try {
            Files.createDirectories(CSV.getParent());
            if (!Files.exists(CSV)) {
                Files.writeString(CSV, "timestamp,suite,class,test,status,seconds\n");
            }
        } catch (IOException e) {
            LOG.warn("Could not create {}", CSV, e);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        double secs = (System.currentTimeMillis() - suiteStart) / 1000.0;
        LOG.info("==== Suite '{}' finished in {} seconds ====", suite.getName(), secs);
        append(String.format("%s,%s,ALL,TOTAL_SUITE_TIME,DONE,%.2f%n",
                LocalDateTime.now(), suite.getName(), secs));
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info(">>> START {}", name(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS {}", name(result));
        record(result, "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL {} -> {}", name(result), String.valueOf(result.getThrowable()));
        if (DriverManager.hasDriver()) {
            try {
                byte[] png = ScreenshotUtil.capture(DriverManager.getDriver(), result.getMethod().getMethodName());
                Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
            } catch (Exception e) {
                LOG.warn("Screenshot failed: {}", e.getMessage());
            }
        }
        record(result, "FAIL");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP {}", name(result));
        record(result, "SKIP");
    }

    private void record(ITestResult r, String status) {
        double secs = (r.getEndMillis() - r.getStartMillis()) / 1000.0;
        append(String.format("%s,%s,%s,%s,%s,%.2f%n", LocalDateTime.now(),
                r.getTestContext().getSuite().getName(), r.getTestClass().getRealClass().getSimpleName(),
                r.getMethod().getMethodName(), status, secs));
    }

    private static synchronized void append(String line) {
        try {
            Files.write(CSV, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // timing file is optional
        }
    }

    private static String name(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName();
    }
}
