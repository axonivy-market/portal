package com.axonivy.portal.selenium.page;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

import com.axonivy.portal.selenium.common.SelectOneMenu;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;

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

  public void submitAndExpectErrors(String... messages) {
    $(By.id("leave-request:button-submit")).click();
    $$("span.ui-messages-error-summary").shouldHave(CollectionCondition.exactTexts(messages), DEFAULT_TIMEOUT);
  }

  public void enterLeaveRequestInformation(String leaveType, String from, String to, String approver,
      String requesterComment) {
    SelectOneMenu.select($(By.id("leave-request:leave-type")), leaveType);
    enterDate("leave-request:from", from);
    enterDate("leave-request:to", to);
    findElementById("leave-request:requester-comment").sendKeys(requesterComment);
    SelectOneMenu.select($(By.id("leave-request:approver")), approver);
  }

  private void enterDate(String id, String value) {
    var input = findElementById(id + "_input").shouldBe(Condition.editable, DEFAULT_TIMEOUT);
    input.sendKeys(value);
    // PrimeFaces ignores Escape until the picker has opened and bound its dismiss handler.
    input.shouldHave(Condition.attribute("aria-expanded", "true"), DEFAULT_TIMEOUT).sendKeys(Keys.ESCAPE);
    input.shouldHave(Condition.exactValue(value), DEFAULT_TIMEOUT);
    $(By.id(id + "_panel")).shouldBe(Condition.hidden, DEFAULT_TIMEOUT);
  }

  public void enterApproverComment(String approverComment) {
    $(By.id("leave-request:approver-comment")).setValue(approverComment)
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
    $(By.id("leave-request:rejected-btn")).click();
    waitPageDisappear();
    switchBackToParent();
    return new NewDashboardPage();
  }
}
