package com.axonivy.portal.selenium.test;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WindowType;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.DateTimePattern;
import com.axonivy.portal.selenium.common.FileHelper;
import com.axonivy.portal.selenium.common.NavigationHelper;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.common.Variable;
import com.axonivy.portal.selenium.common.WaitHelper;
import com.axonivy.portal.selenium.page.CaseDetailsPage;
import com.axonivy.portal.selenium.page.CaseWidgetNewDashBoardPage;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.axonivy.portal.selenium.page.TaskDetailsPage;
import com.axonivy.portal.selenium.page.TaskIFrameTemplatePage;
import com.axonivy.portal.selenium.page.TopMenuTaskWidgetPage;
import com.codeborne.selenide.WebDriverRunner;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import ch.ivy.addon.portalkit.enums.PortalVariable;
import ch.ivy.addon.portalkit.util.DashboardUtils;


@IvyWebTest
public class BackNavigationTest extends BaseTest {
  private static final String CASE_LIST_TITLE = "Cases - Portal - Axon Ivy";
  private static final String CASE_DETAILS_TITLE = "Case Details - Portal - Axon Ivy";
  private static final String TASK_LIST_TITLE = "Tasks - Portal - Axon Ivy";
  private static final String DASHBOARD_TITLE = "Dashboard - Portal - Axon Ivy";
  private static final String TASK_DETAILS_TITLE = "Task Details - Portal - Axon Ivy";

  private static final String LEAVE_REQUEST_CASE_NAME = "Leave Request";
  private static final String PAYMENT_CASE_NAME = "Create New Payment";
  private static final String PAYMENT_TASK_NAME = "Do New Payment";
  private static final String SIGNAL_NEW_PAYMENT = "Signal create New Payment";
  private static final String DASHBOARD_TASK_NAME = "Maternity Leave Request";

  private CaseDetailsPage caseDetailsPage;
  private CaseWidgetNewDashBoardPage caseWidgetPage;
  private TaskDetailsPage taskDetailsPage;
  private NewDashboardPage taskWidgetPage;

  @Override
  @BeforeEach
  public void setup() {
    updateGlobalVariable(Variable.TASK_BEHAVIOUR_WHEN_CLICKING_ON_LINE_IN_TASK_LIST.getKey(), "ACCESS_TASK_DETAILS");
    login(TestAccount.DEMO_USER);
  }

  @Test
  public void testEnterTaskDetailAndGoBack() {
    createTestingTasks();
    NavigationHelper.navigateToTaskList();
    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();
    taskDetailsPage = taskWidget.openDashboardTaskDetails(DASHBOARD_TASK_NAME);
    taskDetailsPage.assertPageTitle(TASK_DETAILS_TITLE);
    taskWidgetPage = taskDetailsPage.goBackToTaskListFromTaskDetails();
    taskWidgetPage.assertPageTitle(TASK_LIST_TITLE);
    taskWidget = new TopMenuTaskWidgetPage();
    taskDetailsPage = taskWidget.openTaskDetailsPageByAction(0);
    taskDetailsPage.assertPageTitle(TASK_DETAILS_TITLE);

    taskWidgetPage = taskDetailsPage.goBackToTaskListFromTaskDetails();
    taskWidgetPage.assertPageTitle(TASK_LIST_TITLE);
  }

  @Test
  public void testEnterCaseDetailAndGoBack() {
    createTestingTasks();
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(LEAVE_REQUEST_CASE_NAME);
    caseDetailsPage.waitPageLoaded();
    caseDetailsPage.assertPageTitle(CASE_DETAILS_TITLE);
    caseWidgetPage = caseDetailsPage.goBackToCaseListFromCaseDetails();
    caseWidgetPage.assertPageTitle(CASE_LIST_TITLE);
  }

  @Test
  public void testFinishTaskFromCaseDetailAndGoBack() {
    createTestingTasks();
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(LEAVE_REQUEST_CASE_NAME);
    caseDetailsPage.waitPageLoaded();

    TaskDetailsPage taskDetailsPage = caseDetailsPage.openTasksOfCasePage("Sick Leave Request");
    taskDetailsPage.waitPageLoaded();

    TaskIFrameTemplatePage taskTemplatePage = taskDetailsPage.clickStartTask();
    String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    String yesterday =
        LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    taskTemplatePage.waitForPageLoad();
    taskTemplatePage.inputValue("tester", yesterday, today, "tester");
    taskTemplatePage.clickOnSubmitButton();

    caseDetailsPage = new CaseDetailsPage();
    caseDetailsPage.assertPageTitle(CASE_DETAILS_TITLE);

    caseWidgetPage = caseDetailsPage.goBackToCaseListFromCaseDetails();
    caseWidgetPage.assertPageTitle(CASE_LIST_TITLE);
  }

  @Test
  public void testFinishTaskFromTaskListDetailsReturnsToTaskList() {
    createTestingTasks();
    NavigationHelper.navigateToTaskList();

    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();
    taskDetailsPage = taskWidget.openTaskDetailsPageByAction(findSickLeaveTask(taskWidget));
    taskDetailsPage.assertPageTitle(TASK_DETAILS_TITLE);
    finishSickLeaveTask(taskDetailsPage.clickStartTask());

    new TopMenuTaskWidgetPage().assertPageTitle(TASK_LIST_TITLE);
  }

  @Test
  public void testFinishTaskReturnsHomeWhenTaskDashboardPermissionIsMissing() throws IOException {
    assertTaskReturnsHomeAfterRestrictingTasksDashboard(false);
  }

  @Test
  public void testFinishTaskFromDetailsReturnsHomeWhenTaskDashboardPermissionIsMissing() throws IOException {
    assertTaskReturnsHomeAfterRestrictingTasksDashboard(true);
  }

  private void assertTaskReturnsHomeAfterRestrictingTasksDashboard(boolean viaDetails) throws IOException {
    createJSonFile("default-dashboard.json", PortalVariable.DASHBOARD.key);
    createTestingTasks();
    NavigationHelper.navigateToTaskList();
    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();
    int taskIndex = findSickLeaveTask(taskWidget);
    if (viaDetails) {
      taskWidget.openTaskDetailsPageByAction(taskIndex).clickStartTask();
    } else {
      WaitHelper.waitForNavigation(() -> taskWidget.startTask(taskIndex));
    }

    try {
      restrictTaskDashboardToTester();
      WaitHelper.waitForIFrameAvailable(WebDriverRunner.getWebDriver(), "iFrame");
      finishSickLeaveTask(new TaskIFrameTemplatePage());

      $(".js-welcome-widget").shouldBe(visible);
      new NewDashboardPage().assertPageTitle(DASHBOARD_TITLE);
    } finally {
      createJSonFile("default-dashboard.json", PortalVariable.DASHBOARD.key);
    }
  }

  private int findSickLeaveTask(TopMenuTaskWidgetPage taskWidget) {
    int taskIndex = taskWidget.countAllTasks().texts().indexOf("Sick Leave Request");
    assertTrue(taskIndex >= 0, "Sick Leave Request task is visible in the task list");
    return taskIndex;
  }

  private void finishSickLeaveTask(TaskIFrameTemplatePage taskTemplatePage) {
    String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    String yesterday =
        LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    taskTemplatePage.waitForPageLoad();
    taskTemplatePage.inputValue("tester", yesterday, today, "tester");
    taskTemplatePage.clickOnSubmitButton();
  }

  private void restrictTaskDashboardToTester() throws IOException {
    var driver = WebDriverRunner.getWebDriver();
    String taskTab = driver.getWindowHandle();
    Path file = Files.createTempFile("restricted-tasks-dashboard", ".json");
    try {
      ObjectMapper mapper = new ObjectMapper();
      Path defaultDashboard = Path.of(FileHelper.getAbsolutePathToTestFile("default-dashboard.json"));
      var dashboards = (ArrayNode) mapper.readTree(defaultDashboard.toFile());
      var taskDashboard = dashboards.addObject();
      taskDashboard.put("id", DashboardUtils.DEFAULT_TASK_LIST_DASHBOARD);
      taskDashboard.put("version", "12.0.0");
      taskDashboard.put("templateId", "create-from-scratch");
      taskDashboard.put("isTopMenu", true);
      taskDashboard.putArray("titles").addObject().put("locale", "en").put("value", "Tasks");
      taskDashboard.putArray("permissions").add("Tester");
      taskDashboard.putArray("widgets");
      mapper.writeValue(file.toFile(), dashboards);

      driver.switchTo().newWindow(WindowType.TAB);
      try {
        redirectToRelativeLink(String.format(createJSonFileUrl,
            URLEncoder.encode(file.toString(), StandardCharsets.UTF_8), PortalVariable.DASHBOARD.key));
      } finally {
        driver.close();
        driver.switchTo().window(taskTab);
      }
    } finally {
      Files.deleteIfExists(file);
    }
  }

  @Test
  public void testNavigateFromTechToBusinessCase() {
    redirectToRelativeLink(createNewPaymentUrl);
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(PAYMENT_CASE_NAME);
    caseDetailsPage.gotoCaseDetailsPageOfRelatedCase(SIGNAL_NEW_PAYMENT);
    caseDetailsPage.waitPageLoaded();
    assertEquals(SIGNAL_NEW_PAYMENT, caseDetailsPage.getCaseName());

    caseDetailsPage.clickBackButton();
    caseDetailsPage.waitPageLoaded();
    assertEquals(PAYMENT_CASE_NAME, caseDetailsPage.getCaseName());

    caseWidgetPage = caseDetailsPage.goBackToCaseListFromCaseDetails();
    caseWidgetPage.assertPageTitle(CASE_LIST_TITLE);
  }

  @Test
  public void testNavigateAfterFinishedTaskToCaseDetails() {
    redirectToRelativeLink(simplePaymentUrl);
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(PAYMENT_CASE_NAME);

    assertEquals(PAYMENT_CASE_NAME, caseDetailsPage.getCaseName());

    taskDetailsPage = caseDetailsPage.openTasksOfCasePage(PAYMENT_TASK_NAME);
    taskDetailsPage.waitPageLoaded();
    caseDetailsPage = taskDetailsPage.backToCaseDetails();
    assertEquals(PAYMENT_CASE_NAME, caseDetailsPage.getCaseName());

    taskDetailsPage = caseDetailsPage.openTasksOfCasePage(PAYMENT_TASK_NAME);

    TaskIFrameTemplatePage taskTemplatePage = taskDetailsPage.clickStartTask();
    taskTemplatePage.sendKeys("[id$='payment-request:fullname']", "Demo");
    String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    taskTemplatePage.sendKeys("[id$='payment-request:from_input']", today);

    taskTemplatePage.clickOnSubmitButton();
    caseDetailsPage = new CaseDetailsPage();
    caseDetailsPage.waitPageLoaded();
    assertEquals(PAYMENT_CASE_NAME, caseDetailsPage.getCaseName());

    caseWidgetPage = caseDetailsPage.goBackToCaseListFromCaseDetails();
    caseWidgetPage.assertPageTitle(CASE_LIST_TITLE);

  }

  @Test
  public void testNavigateAfterCancelTaskToCaseDetails() {
    redirectToRelativeLink(simplePaymentUrl);
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(PAYMENT_CASE_NAME);

    taskDetailsPage = caseDetailsPage.openTasksOfCasePage(PAYMENT_TASK_NAME);

    TaskIFrameTemplatePage taskTemplatePage = taskDetailsPage.clickStartTask();
    taskTemplatePage.clickCancelLink();
    taskDetailsPage = new TaskDetailsPage();
    assertEquals(PAYMENT_TASK_NAME, taskDetailsPage.getTaskName());
    taskDetailsPage.clickBackButton();

    caseDetailsPage = new CaseDetailsPage();
    caseDetailsPage.assertPageTitle(CASE_DETAILS_TITLE);


    caseWidgetPage = caseDetailsPage.goBackToCaseListFromCaseDetails();
    caseWidgetPage.assertPageTitle(CASE_LIST_TITLE);

  }

}
