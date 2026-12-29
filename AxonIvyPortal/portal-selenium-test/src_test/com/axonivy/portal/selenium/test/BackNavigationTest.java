package com.axonivy.portal.selenium.test;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.DateTimePattern;
import com.axonivy.portal.selenium.common.NavigationHelper;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.common.Variable;
import com.axonivy.portal.selenium.page.CaseDetailsPage;
import com.axonivy.portal.selenium.page.CaseWidgetNewDashBoardPage;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.axonivy.portal.selenium.page.SearchResultPage;
import com.axonivy.portal.selenium.page.TaskDetailsPage;
import com.axonivy.portal.selenium.page.TaskIFrameTemplatePage;
import com.axonivy.portal.selenium.page.TaskWidgetNewDashBoardPage;
import com.axonivy.portal.selenium.page.TaskWidgetPage;
import com.axonivy.portal.selenium.page.TopMenuTaskWidgetPage;


@IvyWebTest
public class BackNavigationTest extends BaseTest {
  private static final String CASE_LIST_TITLE = "Cases - Portal";
  private static final String CASE_DETAILS_TITLE = "Case Details - Portal";
  private static final String TASK_LIST_TITLE = "Tasks - Portal";
  private static final String TASK_DETAILS_TITLE = "Task Details - Portal";
  private static final String DASHBOARD_TITLE = "Dashboard - Portal";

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
    super.setup();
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
  public void testFinishTaskFromDashboardDetailsReturnsToTaskList() {
    createTestingTasks();
    redirectToNewDashBoard();
    new NewDashboardPage().assertPageTitle(DASHBOARD_TITLE);

    finishTaskFromDetails(new TaskWidgetNewDashBoardPage());

    taskWidgetPage = new NewDashboardPage();
    taskWidgetPage.assertPageTitle(TASK_LIST_TITLE);
    assertTrue(taskWidgetPage.isTaskListDisplayed());
  }

  @Test
  public void testFinishTaskFromTaskListDetailsReturnsToTaskList() {
    createTestingTasks();
    taskWidgetPage = NavigationHelper.navigateToTaskList();
    taskWidgetPage.assertPageTitle(TASK_LIST_TITLE);

    finishTaskFromDetails(new TopMenuTaskWidgetPage());

    taskWidgetPage = new NewDashboardPage();
    taskWidgetPage.assertPageTitle(TASK_LIST_TITLE);
    assertTrue(taskWidgetPage.isTaskListDisplayed());
  }

  @Test
  public void testFinishTaskFromGlobalSearchDetailsReturnsToSearchResults() {
    createTestingTasks();
    redirectToNewDashBoard();
    SearchResultPage searchResultPage =
        new NewDashboardPage().getGlobalSearch().inputSearchKeyword(DASHBOARD_TASK_NAME);
    searchResultPage.openTaskTab();
    assertEquals(DASHBOARD_TASK_NAME, searchResultPage.getTaskResult(0));

    TaskWidgetPage taskWidget = new TaskWidgetPage("search-results-tabview:task-results");
    taskDetailsPage = taskWidget.openTaskDetailsFromActionMenu(0);
    finishTaskFromDetails(taskDetailsPage, DASHBOARD_TASK_NAME);

    searchResultPage = new SearchResultPage();
    searchResultPage.assertTaskTabSelected();
    searchResultPage.assertTaskSearchKeyword(DASHBOARD_TASK_NAME);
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
  public void testFinishTaskFromCaseListDetailsReturnsToCaseDetails() {
    createTestingTasks();
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(LEAVE_REQUEST_CASE_NAME);
    caseDetailsPage.waitPageLoaded();
    String caseName = caseDetailsPage.getCaseName();

    String taskName = "Sick Leave Request";
    caseDetailsPage.clickRelatedTaskActionButton(taskName);
    taskDetailsPage = caseDetailsPage.openTasksOfCasePageViaDetailsAction(caseDetailsPage.getTaskRowIndex(taskName));
    finishTaskFromDetails(taskDetailsPage, taskName);

    caseDetailsPage = new CaseDetailsPage();
    caseDetailsPage.assertPageTitle(CASE_DETAILS_TITLE);
    assertEquals(caseName, caseDetailsPage.getCaseName());

    caseWidgetPage = caseDetailsPage.goBackToCaseListFromCaseDetails();
    caseWidgetPage.assertPageTitle(CASE_LIST_TITLE);
  }

  @Test
  public void testNavigateFromTechToBusinessCase() {
    redirectToRelativeLink(createNewPaymentUrl);
    caseWidgetPage = NavigationHelper.navigateToCaseList();

    caseDetailsPage = caseWidgetPage.openDetailsCase(PAYMENT_CASE_NAME);
    caseDetailsPage.gotoCaseDetailsPageOfRelatedCase(SIGNAL_NEW_PAYMENT);
    caseDetailsPage.waitForCaseDetailsDisplay();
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

  private void finishTaskFromDetails(TaskWidgetNewDashBoardPage taskWidget) {
    taskWidget.countTasks(DASHBOARD_TASK_NAME).shouldHave(size(1), DEFAULT_TIMEOUT);
    int taskIndex = taskWidget.countAllTasks().texts().indexOf(DASHBOARD_TASK_NAME);
    taskWidget.getActiveTaskActions(taskIndex).filter(exactText("Details")).first().click();
    taskDetailsPage = new TaskDetailsPage();
    finishTaskFromDetails(taskDetailsPage, DASHBOARD_TASK_NAME);
  }

  private void finishTaskFromDetails(TaskDetailsPage taskDetailsPage, String taskName) {
    taskDetailsPage.assertPageTitle(TASK_DETAILS_TITLE);
    assertEquals(taskName, taskDetailsPage.getTaskName());

    TaskIFrameTemplatePage taskTemplatePage = taskDetailsPage.clickStartTask();
    String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    String yesterday =
        LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN));
    taskTemplatePage.waitForPageLoad();
    taskTemplatePage.inputValue("tester", yesterday, today, "tester");
    taskTemplatePage.clickOnSubmitButton();
    taskDetailsPage.getGlobalGrowlMessage()
        .shouldHave(text("You have finished the task successfully."), DEFAULT_TIMEOUT);
  }

}
