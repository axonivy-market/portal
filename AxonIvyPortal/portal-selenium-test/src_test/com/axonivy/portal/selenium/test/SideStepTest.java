package com.axonivy.portal.selenium.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.page.CaseWidgetNewDashBoardPage;
import com.axonivy.portal.selenium.page.MainMenuPage;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.axonivy.portal.selenium.page.TaskTemplatePage;
import com.axonivy.portal.selenium.page.TopMenuTaskWidgetPage;

@IvyWebTest
public class SideStepTest extends BaseTest {

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
    redirectToRelativeLink(createTestingCaseMapUrl);
  }

  @Test
  public void testSideStepInCaseList() {
    NewDashboardPage newDashboardPage = new NewDashboardPage();
    MainMenuPage mainMenuPage = newDashboardPage.openMainMenu();
    CaseWidgetNewDashBoardPage casePage = mainMenuPage.selectCaseMenu();
    int sideSteps = casePage.countSideStepItems(0, "default_case_list_dashboard_case_1");
    assertEquals(2, sideSteps);
  }

  @Test
  public void testSideSteps() {
    new NewDashboardPage().openMainMenu().selectTaskMenuItem();
    TaskTemplatePage task = new TopMenuTaskWidgetPage().startTaskByIndex(0);
    task.clickTaskActionMenu();
    assertEquals(2, task.countSideSteps());
  }
}
