package com.axonivy.portal.selenium.test.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.NavigationHelper;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.common.Variable;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.axonivy.portal.selenium.page.TaskDetailsPage;
import com.axonivy.portal.selenium.page.TopMenuTaskWidgetPage;

@IvyWebTest
public class TaskPriorityChangeTest extends BaseTest {

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
    updateGlobalVariable(Variable.TASK_BEHAVIOUR_WHEN_CLICKING_ON_LINE_IN_TASK_LIST.getKey(), "ACCESS_TASK_DETAILS");
    createTestingTasks();
  }

  @Test
  public void testChangeTaskPriority() {
    login(TestAccount.ADMIN_USER);
    resizeBrowserToFullHDResolution();
    int firstTask = 0;
    int priorityIntValue = 2;
    String priorityStringValue = "Normal";
    redirectToNewDashBoard();
    NewDashboardPage dashboard = new NewDashboardPage();
    dashboard.waitForSignedInUser(TestAccount.ADMIN_USER.getFullName());
    dashboard.openMainMenu().selectTaskMenuItem();
    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();
    TaskDetailsPage taskDetailsPage = taskWidget.openTaskDetailsPageByAction(firstTask);
    taskDetailsPage.changePriorityOfTask(priorityIntValue);
    assertTrue(priorityStringValue.equals(taskDetailsPage.getPriorityOfTask().getText()));
  }

  @Test
  public void testUserWithoutPermissionCannotChangeTaskPriority() {
    int firstTask = 0;
    NavigationHelper.navigateToTaskList();
    TopMenuTaskWidgetPage taskWidget = new TopMenuTaskWidgetPage();
    taskWidget.openTaskDetailsPageByAction(firstTask);
    assertFalse(taskWidget.isTaskPriorityChangeComponentPresented(firstTask));
  }

}
