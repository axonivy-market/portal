package com.axonivy.portal.selenium.accessibility;

import static com.codeborne.selenide.Selenide.$;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.AccessibilityHelpers;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.FilterOperator;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.page.ChangePasswordPage;
import com.axonivy.portal.selenium.page.LoginPage;
import com.axonivy.portal.selenium.page.MainMenuPage;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.axonivy.portal.selenium.page.ProjectVersionPage;
import com.axonivy.portal.selenium.page.TopMenuTaskWidgetPage;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;

@IvyWebTest
public class DashboardAccessibilityTest extends BaseTest {

  @BeforeEach
  public void setup() {
    super.setup();
  }

  @Test
  public void loginPage() {
    redirectToNewDashBoard();
    new NewDashboardPage().waitPageLoaded();
    logoutViaUserMenu();
    new LoginPage().waitPageLoaded();
    $("main.login-panel").shouldBe(Condition.visible, DEFAULT_TIMEOUT);
    $("main.login-panel > h1.text-style-h4").shouldBe(Condition.visible, DEFAULT_TIMEOUT).shouldNotBe(Condition.empty);
    $("footer.login-footer").shouldBe(Condition.visible, DEFAULT_TIMEOUT);
    AccessibilityHelpers.makeA11yReport();
  }

  @Test
  public void changePassword() {
    redirectToNewDashBoard();
    var newDashboardPage = new NewDashboardPage();
    newDashboardPage.openChangePasswordPage();
    var changePasswordDialog = $("div[id$='change-password-dialog']").shouldBe(Condition.visible);
    AccessibilityHelpers.makeElementA11yReport(changePasswordDialog, "change-password-dialog");
  }

  @Test
  public void dashboard() {
    redirectToRelativeLink(createTestingTasksUrl);
    redirectToNewDashBoard();
    var homePage = new NewDashboardPage();
    homePage.waitForCaseWidgetLoaded();
    AccessibilityHelpers.makeA11yReport();

    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();
    // Check accessibility of TASK ACTION LINK IN TASK WIDGET
    taskWidget.clickOnTaskActionLink(0);
    var actionPanel = taskWidget.getSelectedTaskAction(0);
    AccessibilityHelpers.makeElementA11yReport(actionPanel, "task-widget-actions");
    Selenide.actions().sendKeys(Keys.ESCAPE).perform();
    actionPanel.shouldBe(Condition.disappear);

    ChangePasswordPage changePasswordPage = homePage.openChangePasswordPage();
    var changePasswordDialog = changePasswordPage.getChangePasswordDialog().shouldBe(Condition.visible);
    AccessibilityHelpers.makeElementA11yReport(changePasswordDialog, "change-password-dialog");
    changePasswordDialog.$("a[aria-label='Close']").shouldBe(Condition.visible).click();
    changePasswordDialog.shouldBe(Condition.disappear);

    ProjectVersionPage projectVersionPage = homePage.openProjectVersionPage();
    var projectVersionDialog = projectVersionPage.getProjectVersionDialog().shouldBe(Condition.visible);
    projectVersionDialog.$("h2#application-name.project-info-card__title").shouldBe(Condition.visible, DEFAULT_TIMEOUT);
    projectVersionDialog.$("h3.project-info-card__subtitle").shouldBe(Condition.visible, DEFAULT_TIMEOUT);
    projectVersionDialog.$("h3#application-name").shouldNot(Condition.exist);
    projectVersionDialog.$("h4.project-info-card__subtitle").shouldNot(Condition.exist);
    AccessibilityHelpers.makeElementA11yReport(projectVersionDialog, "project-version-dialog");
  }

  @Test
  public void taskWidget() {
    redirectToRelativeLink(createTestingTasksUrl);
    login(TestAccount.ADMIN_USER);
    redirectToNewDashBoard();
    NewDashboardPage dashboardPage = new NewDashboardPage();
    dashboardPage.waitForCaseWidgetLoaded();
    MainMenuPage menu = new MainMenuPage();
    menu.openTaskList();
    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();

    // Check accessibility of TASK FILTER WIDGET
    taskWidget.openFilterWidget();
    taskWidget.addFilter("Created", FilterOperator.YESTERDAY);
    taskWidget.saveFilter("TaskOpenYesterday");
    AccessibilityHelpers.makeElementA11yReport(taskWidget.getFilterOverlayPanel(0), "task-filter-widget");

    // Check accessibility of MANAGE FILTERS DIALOG
    taskWidget.openManageFiltersDialog();
    var manageFiltersDialog = $("div[id='manage-filter-dialog']").shouldBe(Condition.visible);
    taskWidget.getSavedFilterItemsByFilterNameOnWidgetManagement().shouldHave(CollectionCondition.size(1));
    manageFiltersDialog.$("thead.ui-datatable-scrollable-theadclone")
        .shouldHave(Condition.attribute("aria-hidden", "true"), DEFAULT_TIMEOUT)
        .shouldHave(Condition.attribute("role", "presentation"), DEFAULT_TIMEOUT);
    AccessibilityHelpers.makeElementA11yReport(manageFiltersDialog, "manage-filters-dialog");
    taskWidget.removeAllFilterItems();
    manageFiltersDialog.$("a[aria-label='Close']").shouldBe(Condition.visible).click();
    manageFiltersDialog.shouldBe(Condition.disappear);
    taskWidget.closeFilterWidget();

    // Check accessibility of TASK WIDGET INFORMATION DIALOG
    taskWidget.clickOnButtonWidgetInformation();
    var infoFooter = taskWidget.getWidgetInformation(0).shouldBe(Condition.visible);
    AccessibilityHelpers.makeElementA11yReport(infoFooter, "widget-information");
    taskWidget.closeWidgetInformationDialog();
  }
}
