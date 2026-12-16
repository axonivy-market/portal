package com.axonivy.portal.selenium.document.screenshot;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.ScreenshotBaseTest;
import com.axonivy.portal.selenium.common.ScreenshotUtils;
import com.axonivy.portal.selenium.common.Sleeper;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.common.Variable;
import com.axonivy.portal.selenium.page.DashboardConfigurationPage;
import com.axonivy.portal.selenium.page.NewDashboardDetailsEditPage;
import com.axonivy.portal.selenium.page.NewDashboardPage;

@IvyWebTest
public class DashboardCloneWidgetScreenshotTest extends ScreenshotBaseTest {

  private NewDashboardPage newDashboardPage;

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
    updatePortalSetting(Variable.ENABLE_GROUP_CHAT.getKey(), "true");
    redirectToRelativeLink(createTestingTasksUrl);
    redirectToRelativeLink(createTestingTasksUrl);
    login(TestAccount.ADMIN_USER);

    permissions().grantDashboardWritePublicPermission();
    permissions().grantDashboardWriteOwnPermission();

    redirectToNewDashBoard();
    newDashboardPage = new NewDashboardPage();
  }

  @Test
  public void screenshotCloneWidget() throws IOException {
    DashboardConfigurationPage configurationPage = newDashboardPage
        .openDashboardConfigurationPage();
    configurationPage.openEditPublicDashboardsPage();
    configurationPage
        .clickButtonOnDashboardConfigurationActionMenu("Edit Layout", 0);

    NewDashboardDetailsEditPage detailsEditPage = new NewDashboardDetailsEditPage();
    detailsEditPage.waitDocumentReady();

    detailsEditPage.openWelcomeWidgetActionMenu("welcome_1");
    ScreenshotUtils.executeDecorateJs("highlightWelcomeWidgetCloneMenu()");
    ScreenshotUtils.captureElementScreenshot(
        detailsEditPage.getWelcomeWidgetActionMenu("welcome_1")
            .getWrappedElement(),
        ScreenshotUtils.DASHBOARD_CONFIGURATION_FOLDER
            + "clone-widget-menu-option");

    ScreenshotUtils.executeDecorateJs(
        String.format("highlightCloneButtonByIndex(%d)", 7));
    detailsEditPage.getCloneButtonByIndex(7);

    newDashboardPage = new NewDashboardPage();

    ScreenshotUtils.captureElementScreenshot(
        newDashboardPage.getWidgetByName("Tasks By Priority").parent().parent()
            .getWrappedElement(),
        ScreenshotUtils.DASHBOARD_CONFIGURATION_FOLDER + "clone-widget-button");

    detailsEditPage.openCloneWidgetDialog(0);
    detailsEditPage.chooseDashboardToClone("Dashboard");
    detailsEditPage.waitCloneButtonClickable();
    Sleeper.sleep(500); // Explicitly wait for better screenshots

    ScreenshotUtils.captureElementScreenshot(
        detailsEditPage.getCloneWidgetDialog().getWrappedElement(),
        ScreenshotUtils.DASHBOARD_CONFIGURATION_FOLDER
            + "clone-widget-dialog");

    detailsEditPage.closeCloneWidgetDialog();

    ScreenshotUtils.executeDecorateJs("highlightCloneFromButton()");
    ScreenshotUtils
        .captureHalfTopPageScreenShot(ScreenshotUtils.DASHBOARD_CONFIGURATION_FOLDER + "clone-widget-from-button");

    detailsEditPage.openCloneFromDialog();
    detailsEditPage.fillCloneWidgetDialog("Dashboard", "Your Tasks");
    detailsEditPage.waitCloneFromButtonClickable();
    Sleeper.sleep(500); // Explicitly wait for better screenshots

    ScreenshotUtils.captureElementScreenshot(
        detailsEditPage.getCloneWidgetFromDialog().getWrappedElement(),
        ScreenshotUtils.DASHBOARD_CONFIGURATION_FOLDER
            + "clone-widget-from-dialog");
  }
}
