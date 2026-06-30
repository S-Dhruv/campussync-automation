package com.cognizant.listeners;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReportListener implements ITestListener {
	private static ExtentReports extentReports;
	private static final ThreadLocal<ExtentTest> EXTENT_TEST = new ThreadLocal<>();

	@Override
	public void onStart(ITestContext context) {
		String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
		String reportDirectory = System.getProperty("user.dir") + File.separator + "reports";
		new File(reportDirectory).mkdirs();

		String reportPath = reportDirectory + File.separator + "ExtentReport-" + timestamp + ".html";
		ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
		sparkReporter.config().setDocumentTitle("CampusSync Automation Report");
		sparkReporter.config().setReportName("CampusSync Test Execution");

		extentReports = new ExtentReports();
		extentReports.attachReporter(sparkReporter);
		extentReports.setSystemInfo("Project", "CampusSync");
		extentReports.setSystemInfo("Suite", context.getSuite().getName());
		extentReports.setSystemInfo("Browser", "Chrome");
		extentReports.setSystemInfo("Report Path", reportPath);
	}

	@Override
	public void onTestStart(ITestResult result) {
		ExtentTest test = extentReports.createTest(result.getMethod().getMethodName());
		EXTENT_TEST.set(test);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		EXTENT_TEST.get().log(Status.PASS, "Test passed");
	}

	@Override
	public void onTestFailure(ITestResult result) {
		EXTENT_TEST.get().log(Status.FAIL, "Test failed");
		if (result.getThrowable() != null) {
			EXTENT_TEST.get().fail(result.getThrowable());
		}
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		EXTENT_TEST.get().log(Status.SKIP, "Test skipped");
		if (result.getThrowable() != null) {
			EXTENT_TEST.get().skip(result.getThrowable());
		}
	}

	@Override
	public void onFinish(ITestContext context) {
		if (extentReports != null) {
			extentReports.flush();
		}
		EXTENT_TEST.remove();
	}
}
