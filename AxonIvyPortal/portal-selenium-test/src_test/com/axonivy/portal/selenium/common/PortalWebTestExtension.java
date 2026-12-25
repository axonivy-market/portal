package com.axonivy.portal.selenium.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.ex.UIAssertionError;

public class PortalWebTestExtension implements BeforeAllCallback, AfterTestExecutionCallback, AfterEachCallback {

  private static void initConfig() {
    FirefoxOptions options = new FirefoxOptions();
    options.addPreference("dom.disable_beforeunload", true);
    
    if (Configuration.browserCapabilities != null) {
      Configuration.browserCapabilities = Configuration.browserCapabilities.merge(options);
    } else {
      Configuration.browserCapabilities = options;
    }
  }
  
  @Override
  public void beforeAll(ExtensionContext context) throws Exception {
    initConfig();
  }
  
  @Override
  public void afterTestExecution(ExtensionContext context) {
    context.getExecutionException().ifPresent(this::captureMissingScreenshot);
  }

  private void captureMissingScreenshot(Throwable failure) {
    if (failure instanceof UIAssertionError error && error.getScreenshot().getImage() != null) {
      return;
    }
    if (!WebDriverRunner.hasWebDriverStarted() || Configuration.reportsFolder == null) {
      return;
    }
    try {
      var folder = Files.createDirectories(Path.of(Configuration.reportsFolder));
      var image = folder.resolve("failure-" + System.currentTimeMillis() + ".png");
      Files.write(image, Selenide.screenshot(OutputType.BYTES));
      System.err.println("Failure screenshot: " + image);
    } catch (IOException | RuntimeException | AssertionError e) {
      System.err.println("Cannot capture failure screenshot: " + e.getClass().getSimpleName());
    }
  }

  @Override
  public void afterEach(ExtensionContext context) throws Exception {
    WebDriverRunner.getWebDriver().quit();
  }
}
