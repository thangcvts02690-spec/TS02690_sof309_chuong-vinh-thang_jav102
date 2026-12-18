package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;

public class TestNGExtentListener implements ITestListener, ISuiteListener {

    static {
        // Hỗ trợ Mockito/ByteBuddy khi chạy cục bộ trên JDK mới (ví dụ JDK 25)
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    @Override
    public void onStart(ISuite suite) {
        File reportDir = new File("reports");
        if (!reportDir.exists()) {
            reportDir.mkdirs();
        }
        ExtentSparkReporter spark = new ExtentSparkReporter("reports/testng-extent-report.html");
        spark.config().setReportName("Pet Spa Mini - TestNG Servlet Report");
        spark.config().setDocumentTitle("SOF309 TestNG Report");
        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Suite", suite.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        if (extent != null) {
            String desc = result.getMethod().getDescription();
            String name = (desc != null && !desc.isEmpty())
                    ? result.getMethod().getMethodName() + " - " + desc
                    : result.getMethod().getMethodName();
            ExtentTest test = extent.createTest(name);
            for (String group : result.getMethod().getGroups()) {
                test.assignCategory(group);
            }
            TEST.set(test);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().log(Status.PASS, "Test passed");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().log(Status.FAIL, result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().log(Status.SKIP, result.getThrowable());
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) {
            extent.flush();
        }
    }
}
