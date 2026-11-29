package com.qa.framework.listeners;

import com.qa.framework.config.ConfigReader;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test up to retry.count times (handles occasional network blips on public demo sites). */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int max = ConfigReader.getInt("retry.count");
        if (attempt < max) {
            attempt++;
            return true;
        }
        return false;
    }
}
