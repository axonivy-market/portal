package com.axonivy.portal.selenium.test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.DateTimePattern;
import com.axonivy.portal.selenium.common.FilterOperator;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.page.LeaveRequestPage;

@IvyWebTest
public class LeaveRequestTest extends BaseTest {
  private static final String LEAVE_REQUEST_START_LINK = "portal-user-examples/170321BD7F5539D6/start.ivp";
  private static final String APPROVAL_RESULT_TITLE = "Approval Result";
  private static final String APPROVAL_TITLE = "Approval";
  private static final String CREATE_LEAVE_REQUEST_TITLE = "Create leave request";
  
  private static final DateTimeFormatter DATE_TIME =
      DateTimeFormatter.ofPattern(DateTimePattern.DATE_TIME_PATTERN, Locale.ENGLISH);

  @BeforeEach
  @Override
  public void setup() {
    super.setup();
  }

  @Test
  public void testLeaveRequestValidation() {
    var request = startLeaveRequestProcess();
    request.submitAndExpectErrors("Leave type: This field is required", "From: This field is required",
        "To: This field is required", "Approver: This field is required", "Requester comment: This field is required");
    var today = LocalDateTime.now();
    request.enterLeaveRequestInformation("Maternity Leave", today.format(DATE_TIME), today.minusDays(1).format(DATE_TIME),
        TestAccount.DEMO_USER.getFullName(), "requester comment");
    request.submitAndExpectErrors("'To' must be later than 'From'.");
  }

  @Test
  public void testApproveScenario() {
    var approval = openRequestForApproval();
    approval.enterApproverComment("Approved");
    approval.clickApproveBtn();
    checkRequesterResult("Your leave request is approved");
  }

  @Test
  public void testRejectScenario() {
    var approval = openRequestForApproval();
    approval.enterApproverComment("Rejected");
    approval.clickRejectBtn();
    checkRequesterResult("Your leave request is rejected");
  }

  private LeaveRequestPage openRequestForApproval() {
    var request = startLeaveRequestProcess();
    request.assertPageTitle(CREATE_LEAVE_REQUEST_TITLE);
    var today = LocalDateTime.now();
    request.enterLeaveRequestInformation("Maternity Leave", today.minusDays(1).format(DATE_TIME), today.format(DATE_TIME),
        TestAccount.ADMIN_USER.getFullName(), "requester comment");
    request.clickSubmitButton();
    login(TestAccount.ADMIN_USER);
    openTaskListForSignedInUser(TestAccount.ADMIN_USER).startTaskIFrameByIndex(0);
    request.assertPageTitle(APPROVAL_TITLE);
    return request;
  }

  private void checkRequesterResult(String expectedTask) {
    login(TestAccount.DEMO_USER);
    var taskWidget = openTaskListForSignedInUser(TestAccount.DEMO_USER);
    taskWidget.applyTaskNameFilter(expectedTask, FilterOperator.IS);
    taskWidget.startTaskIFrameByIndex(0).assertPageTitle(APPROVAL_RESULT_TITLE);
  }

  private LeaveRequestPage startLeaveRequestProcess() {
    redirectToRelativeLinkWithEmbedInFrame(LEAVE_REQUEST_START_LINK);
    var leaveRequestPage = new LeaveRequestPage();
    leaveRequestPage.switchToIFrameOfTask();
    return leaveRequestPage;
  }
}
