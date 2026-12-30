package com.axonivy.portal.selenium.page;

import static com.codeborne.selenide.Condition.appear;
import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

import org.openqa.selenium.By;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

public class SearchResultPage extends TemplatePage {

  @Override
  protected String getLoadedLocator() {
    return "[id$='search-results-tabview']";
  }

  public void openTaskTab() {
    waitForPageLoad();
    waitForElementClickableThenClick($(By.cssSelector("li.task-tab-title")));
  }

  public TaskDetailsPage openTaskDetails(String taskName) {
    $(By.id("search-results-tabview:task-results:task-list-scroller"))
        .$$("[id$=':task-info'] [id$=':task-name']").findBy(exactText(taskName)).shouldBe(appear).click();
    return new TaskDetailsPage();
  }

  public void assertTaskTabSelected() {
    waitForPageLoad();
    $("li.task-tab-title").shouldHave(cssClass("ui-state-active"), DEFAULT_TIMEOUT);
  }

  public void assertTaskSearchKeyword(String keyword) {
    $(By.id("search-results-tabview:task-results:global-search-text"))
        .shouldBe(appear, DEFAULT_TIMEOUT).shouldHave(text("\"" + keyword + "\""), DEFAULT_TIMEOUT);
  }

  public void openCaseTab() {
    waitForPageLoad();
    waitForElementClickableThenClick($(By.cssSelector("li.case-tab-title")));
  }

  public void startProcess(String name) {
    ProcessWidgetPage processWidgetPage = getProcessWidget();
    if (processWidgetPage.isImageModeActivated()) {
      SelenideElement processListElement = $("[id='search-results-tabview:process-results']");
      SelenideElement processItemElement = processWidgetPage.getStartImageProcess(name, processListElement);
      processItemElement.click();
      return;
    }
    processWidgetPage.startProcess(name);
  }

  public String getProcessResult(String name) {
    ProcessWidgetPage processWidgetPage = getProcessWidget();
    if (processWidgetPage.isImageModeActivated()) {
      SelenideElement processItem = processWidgetPage.getProcessItem(name);
      SelenideElement processNameElement = processItem.$(".js-process-start-list-item-name");
      return processNameElement.getText();
    }
    return processWidgetPage.getProcess(name).getText();
  }

  public String getTaskResult(int index) {
    TaskWidgetPage taskWidgetPage = new TaskWidgetPage("search-results-tabview:task-results");
    return taskWidgetPage.getNameOfTaskAt(index);
  }

  public String getCaseResult(int index) {
    waitCaseWidgetLoaded();
    waitForElementDisplayed(By.className("js-case-list"), true);
    SelenideElement name =
        $("[id$='case-list-scroller:" + index + ":case-item:case-name-component:case-header-name-cell']");
    return name.getText();
  }

  public int countCase() {
    waitCaseWidgetLoaded();
    ElementsCollection caseItems = $$("li[class='ui-datascroller-item']");
    return caseItems.size();
  }

  private void waitCaseWidgetLoaded() {
    $(".js-case-widget-header").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public boolean isCaseResultEmpty() {
    waitCaseWidgetLoaded();
    return isElementDisplayed(By.id("search-results-tabview:case-results:case-empty-message"));
  }

  public boolean isProcessGroupDisplay(String group) {
    ProcessWidgetPage processWidgetPage = getProcessWidget();
    return processWidgetPage.isProcessGroupDisplay(group);
  }

  private ProcessWidgetPage getProcessWidget() {
    return new ProcessWidgetPage("search-results-tabview:process-results");
  }

  public boolean isTaskCategoryColumnDisplayed() {
    return findElementByCssSelector("span[id$=':task-category-cell']").isDisplayed();
  }

  public boolean isCaseCategoryColumnDisplayed() {
    waitForPageLoad();
    return findElementByCssSelector("span[id$=':case-category-cell']").isDisplayed();
  }

  public void waitForFirstTabFinishedLoading() {
    waitForElementDisplayed(By.className("js-loading-process-list"), false);
    waitForElementDisplayed(By.className("js-process-start-list-container"), true);
  }
}
