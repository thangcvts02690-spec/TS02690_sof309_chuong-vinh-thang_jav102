package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class BaseSeleniumTest {

    private static final AtomicInteger SEQ = new AtomicInteger(0);
    private static Tomcat embeddedTomcat;
    private static boolean startedByTest = false;
    protected static String baseUrl;

    private static ExtentReports extent;
    private static boolean shutdownHookRegistered = false;

    protected WebDriver driver;
    protected ExtentTest extentTest;

    @RegisterExtension
    TestWatcher screenshotWatcher = new TestWatcher() {
        @Override
        public void testSuccessful(ExtensionContext context) {
            recordResultAndQuit(context, Status.PASS, null);
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            recordResultAndQuit(context, Status.FAIL, cause);
        }

        @Override
        public void testAborted(ExtensionContext context, Throwable cause) {
            recordResultAndQuit(context, Status.SKIP, cause);
        }

        @Override
        public void testDisabled(ExtensionContext context, Optional<String> reason) {
            quitDriver();
        }
    };

    @BeforeAll
    static synchronized void initEnvironment() throws Exception {
        initExtentReport();
        if (baseUrl != null) {
            return;
        }
        String configuredUrl = System.getProperty("baseUrl", "http://localhost:8080");
        if (isServerReachable(configuredUrl)) {
            baseUrl = configuredUrl;
        } else {
            int freePort = findFreePort();
            embeddedTomcat = AppServer.createAndStart(freePort);
            startedByTest = true;
            baseUrl = "http://localhost:" + freePort;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (startedByTest && embeddedTomcat != null) {
                    try {
                        embeddedTomcat.stop();
                        embeddedTomcat.destroy();
                    } catch (Exception ignored) {
                    }
                }
            }));
        }
    }

    private static synchronized void initExtentReport() {
        if (extent == null) {
            File reportsDir = new File("reports");
            if (!reportsDir.exists()) {
                reportsDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/selenium-extent-report.html");
            spark.config().setReportName("Pet Spa Mini - Selenium E2E Report");
            spark.config().setDocumentTitle("SOF309 Selenium Report");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Browser", "Chrome");
            if (!shutdownHookRegistered) {
                shutdownHookRegistered = true;
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    if (extent != null) {
                        extent.flush();
                    }
                }));
            }
        }
    }

    @BeforeEach
    void setUpDriver(TestInfo testInfo) {
        ChromeOptions options = new ChromeOptions();
        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1440,900");

        File localChrome = new File(System.getProperty("user.home"),
                "AppData/Local/Google/Chrome/Application/chrome.exe");
        File sysChrome = new File("C:/Program Files/Google/Chrome/Application/chrome.exe");
        if (!sysChrome.exists() && localChrome.exists()) {
            options.setBinary(localChrome);
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        extentTest = extent.createTest(testInfo.getDisplayName());
    }

    @AfterEach
    void afterEachCleanup() {
        // Driver is quit inside screenshotWatcher after capturing the screenshot
    }

    protected String captureScreenshot(String namePrefix) {
        if (driver == null) {
            return null;
        }
        try {
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            String safeName = namePrefix.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path target = dir.resolve(safeName + ".png");
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(target, png);
            return "../screenshots/" + safeName + ".png";
        } catch (IOException e) {
            return null;
        }
    }

    private void recordResultAndQuit(ExtensionContext context, Status status, Throwable cause) {
        try {
            String methodName = context.getTestMethod().map(m -> m.getName()).orElse("test");
            String relativeScreenshot = captureScreenshot(methodName + "_" + status.name());
            if (extentTest != null) {
                if (relativeScreenshot != null) {
                    if (cause != null) {
                        extentTest.log(status, cause,
                                MediaEntityBuilder.createScreenCaptureFromPath(relativeScreenshot).build());
                    } else {
                        extentTest.log(status, "Completed with status: " + status,
                                MediaEntityBuilder.createScreenCaptureFromPath(relativeScreenshot).build());
                    }
                } else {
                    if (cause != null) {
                        extentTest.log(status, cause);
                    } else {
                        extentTest.log(status, "Completed with status: " + status);
                    }
                }
            }
            if (extent != null) {
                extent.flush();
            }
        } finally {
            quitDriver();
        }
    }

    private void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    protected static String uniqueCode6Digits() {
        long suffix = (System.currentTimeMillis() % 90000) * 10 + (SEQ.incrementAndGet() % 10);
        return String.format("PK-%06d", suffix);
    }

    protected static String uniqueUsername() {
        return "u" + (System.currentTimeMillis() % 1_000_000) + "_" + SEQ.incrementAndGet();
    }

    private static boolean isServerReachable(String urlStr) {
        try {
            URI uri = URI.create(urlStr);
            int port = uri.getPort() > 0 ? uri.getPort() : 80;
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(uri.getHost(), port), 500);
                return true;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
