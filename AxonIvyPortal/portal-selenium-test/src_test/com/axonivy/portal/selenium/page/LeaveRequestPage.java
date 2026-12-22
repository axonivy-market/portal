package com.axonivy.portal.selenium.page;

import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import com.axonivy.portal.selenium.common.SelectOneMenu;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;

public class LeaveRequestPage extends TaskTemplateIFramePage {

  @Override
  protected String getLoadedLocator() {
    return "[id='content-container']";
  }

  @Override
  public void waitForIFrameContentVisible() {
    $("div[id='content']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void fulfillAndSendMaternityLeaveRequest() {
    findElementById("leave-request:from_input").sendKeys("Jun 23, 2023 10:37");
    findElementById("leave-request:to_input").sendKeys("Jun 24, 2023 10:37");
    findElementById("leave-request:fullname").sendKeys("John Doe");
    findElementById("leave-request:substitute").sendKeys("John Wick");
    clickByJavaScript($(By.id("leave-request:button-submit")));
  }

  public void clickSubmitLeaveRequest() {
    waitForElementClickableThenClick(By.id("leave-request:button-submit"));
  }

  public String clickSubmitAndGetValidationMsg() {
    int numberOfErrors = $$("span.ui-messages-error-summary").size();
    try {
      clickSubmitAndWaitValidationSummary(numberOfErrors);
    } catch (AssertionError e) {
      if (!$("[id='leave-request:leave-request-validation-msg']").isDisplayed()) {
        clickSubmitAndWaitValidationSummary(numberOfErrors);
      }
    }
    return getValidationMsg();
  }

  private void clickSubmitAndWaitValidationSummary(int numberOfErrors) {
    clickSubmitLeaveRequest();
    waitForPageLoad();
    $$("span.ui-messages-error-summary").shouldBe(CollectionCondition.sizeNotEqual(numberOfErrors), DEFAULT_TIMEOUT);
  }

  public String getValidationMsg() {
    ElementsCollection messages = $$("span.ui-messages-error-summary");
    return StringUtils.join(messages.asFixedIterable().stream().map(WebElement::getText).collect(Collectors.toList()), ",");
  }

  public void enterLeaveRequestInformation(String leaveType, String from, String to, String approver,
      String requesterComment) {
    selectLeaveType(leaveType);
    enterDate("leave-request:from", from);
    enterDate("leave-request:to", to);
    findElementById("leave-request:requester-comment").sendKeys(requesterComment);
    selectApprover(approver);
  }

  private void selectLeaveType(String leaveType) {
    SelectOneMenu.select($(By.id("leave-request:leave-type")), leaveType);
  }

  private void enterDate(String id, String value) {
    var input = findElementById(id + "_input").shouldBe(Condition.editable, DEFAULT_TIMEOUT);
    input.sendKeys(value);
    // PrimeFaces ignores Escape until the picker has opened and bound its dismiss handler.
    input.shouldHave(Condition.attribute("aria-expanded", "true"), DEFAULT_TIMEOUT).sendKeys(Keys.ESCAPE);
    input.shouldHave(Condition.attribute("aria-expanded", "false"), DEFAULT_TIMEOUT)
        .shouldHave(Condition.exactValue(value), DEFAULT_TIMEOUT);
    $(By.id(id + "_panel")).shouldBe(Condition.hidden, DEFAULT_TIMEOUT);
  }

  private void selectApprover(String approver) {
    SelectOneMenu.select($(By.id("leave-request:approver")), approver);
  }

  public void enterApproverComment(String approverComment) {
    var comment = $(By.id("leave-request:approver-comment")).shouldBe(Condition.editable, DEFAULT_TIMEOUT);
    comment.click();
    comment.shouldBe(Condition.focused, DEFAULT_TIMEOUT).setValue(approverComment)
        .shouldHave(Condition.exactValue(approverComment), DEFAULT_TIMEOUT);
  }

  public NewDashboardPage clickApproveBtn() {
    clickByJavaScript($("button[id$='leave-request:approved-btn']"));
    waitPageDisappear();
    switchBackToParent();
    return new NewDashboardPage();
  }

  public TaskTemplatePage finishLeaveRequest() {
    waitForElementClickableThenClick(By.id("leave-request:finish-btn"));
    waitPageDisappear();
    switchBackToParent();
    return new TaskTemplatePage();
  }

  public NewDashboardPage clickRejectBtn() {
    $("button[id$='leave-request:rejected-btn']").should(clickable(), DEFAULT_TIMEOUT).click();;
    $("button[id$='leave-request:rejected-btn']").should(disappear, DEFAULT_TIMEOUT);
    waitPageDisappear();
    switchBackToParent();
    return new NewDashboardPage();
  }
}
