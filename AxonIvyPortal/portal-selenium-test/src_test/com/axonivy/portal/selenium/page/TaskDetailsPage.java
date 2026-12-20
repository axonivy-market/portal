package com.axonivy.portal.selenium.page;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Action;
import org.openqa.selenium.interactions.Actions;

import com.axonivy.portal.selenium.common.ScreenshotUtils;
import com.axonivy.portal.selenium.common.Sleeper;
import com.axonivy.portal.selenium.common.WaitHelper;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Condition.appear;
import static com.codeborne.selenide.Condition.disappear;
import static com.codeborne.selenide.Condition.text;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.ScrollIntoViewOptions;
import com.codeborne.selenide.ScrollIntoViewOptions.Block;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;

public class TaskDetailsPage extends TemplatePage {

  @Override
  protected String getLoadedLocator() {
    return "#role-and-user-information";
  }

  public void addNote(String noteContent) {
    $("button[id$=':task-notes:add-note-command']").shouldBe(appear, DEFAULT_TIMEOUT).scrollIntoCenter();
    $("button[id$=':task-notes:add-note-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("div[id$=':task-notes:add-new-note-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
    $("div[id$=':task-notes:add-new-note-dialog']").find("textarea").sendKeys(noteContent);
    $("button[id$=':task-notes:task-add-new-note-form:save-add-note-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("div[id$=':task-notes:task-add-new-note-form:save-add-note-command']").shouldBe(disappear, DEFAULT_TIMEOUT);
  }

  public ElementsCollection getNotesWithContent(String content) {
    $("span[id$=':task-notes:task-history-content-container']").shouldBe(appear, DEFAULT_TIMEOUT);
    return $$("span[id$=':task-notes:task-history-content-container'] table tbody tr td a").filter(text(content));
  }

  public CaseDetailsPage gotoTechnicalCase() {
    $("a[id$=':general-information:related-technical-case']").shouldBe(appear, DEFAULT_TIMEOUT);
    $("a[id$=':general-information:related-technical-case']").click();
    $("div[id$=':general-information:business-case-information']").shouldBe(appear, DEFAULT_TIMEOUT);
    return new CaseDetailsPage();
  }

  public void gotoBusinessCase() {
    $("a[id$=':general-information:related-case']").shouldBe(appear, DEFAULT_TIMEOUT);
    $("a[id$=':general-information:related-case']").click();
    $("div[id$=':general-information:business-case-information']").shouldBe(disappear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getBreadcrumbLastDisplayedItem() {
    return $("nav[id='portal-breadcrumb:breadcrumb-form:breadcrumb']").$$("span.ui-menuitem-text").last()
        .shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getInformationPanel() {
    return $("div[id$='task-details-information-panel'").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getStatusBanner() {
    return $("div[id$='task-detail-template:task-status-banner'");
  }

  public void openActionPanel() {
    $("[id$=':additional-options:task-detail-more-step']").shouldBe(Condition.appear, DEFAULT_TIMEOUT)
        .shouldBe(getClickableCondition()).click();
    $("[id$=':additional-options:side-steps-panel']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  private void openTriggerEscalationDialog() {
    $("a[id$='\\:task-trigger-escalation-command']").shouldBe(Condition.appear, DEFAULT_TIMEOUT)
        .shouldBe(getClickableCondition()).click();
    $("div[id$='\\:escalation-task-confirmation-dialog']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void triggerEscalation() {
    openTriggerEscalationDialog();
    $("button[id$='\\:confirm-escalation']").shouldBe(Condition.appear, DEFAULT_TIMEOUT)
        .shouldBe(getClickableCondition()).click();
  }

  public SelenideElement getPriorityOfTask() {
    return $("span[id$='task-priority']").shouldBe(Condition.appear, DEFAULT_TIMEOUT).$("i[class*='priority']")
        .closest("span");
  }

  public SelenideElement getStateOfTask() {
    return $("[id$=':task-detail-state']").shouldBe(Condition.appear, DEFAULT_TIMEOUT)
        .$("span[class*='task-state']");
  }

  public void back() {
    $("[id$=':task-detail-title-form:back-to-previous-page']").shouldBe(Condition.appear, DEFAULT_TIMEOUT)
        .shouldBe(getClickableCondition()).click();
  }

  public SelenideElement getResponsibleAvatar() {
    return $(".responsibles.has-avatar > .ui-avatar").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getShareButton() {
    return $("button[id$=':share-page-button']");
  }

  public SelenideElement getSharePanel() {
    return $("div[id$=':share-task-details-panel']");
  }

  public String getCreatedOnDateText() {
    return findElementByCssSelector("span[id$='start-date']").getText();
  }

  public boolean isActionLinkEnable() {
    return !$(".action-link").getAttribute("class").contains("ui-state-disabled");
  }

  public List<String> getActiveTaskAction() {
    openActionPanel();
    WebElement actionPanel = findElementByCssSelector("div[id$=':additional-options:side-steps-panel']");
    return actionPanel.findElements(By.cssSelector("a[class*='option-item']"))
        .stream()
        .filter(
            elem -> !elem.getDomAttribute("class").contains("ui-state-disabled"))
        .map(WebElement::getText)
        .collect(Collectors.toList());
  }

  public boolean isAddNoteButtonDisplayed(boolean expected) {
    return isElementDisplayed(By.cssSelector("[id$=':task-notes:add-note-command']"), expected);
  }

  public boolean isAddDocumentLinkDisplayed(boolean expected) {
    return isElementDisplayed(By.cssSelector("[id$=':task-documents:add-document-command']"), expected);
  }

  public boolean isShowMoreNoteButtonDisplayed(boolean expected) {
    return isElementDisplayed(By.cssSelector("[id$=':task-notes:show-more-note-link']"), expected);
  }

  public SelenideElement getSharePageButtonElement() {
    return $("[id$=':share-page-button']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getSwitchToEditModeButtonElement() {
    return $("[id$=':switch-to-edit-mode-button']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void clickOnSwitchToEditModeButton() {
    $(By.cssSelector("[id$=':switch-to-edit-mode-button']")).shouldBe(Condition.appear, DEFAULT_TIMEOUT)
        .shouldBe(getClickableCondition()).click();
    $("[id$='task-details-information-panel']").shouldBe(Condition.visible, DEFAULT_TIMEOUT).shouldHave(
        Condition.attribute(CLASS_PROPERTY, "grid-stack-item ui-draggable ui-resizable ui-resizable-autohide"));
  }

  public void waitForSwitchToViewModeButtonDisplayed() {
    $(By.cssSelector("[id$=':switch-to-view-mode-button']")).shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void drapAndDropWidgets(String sourceName, String destinationName) {
    SelenideElement sourceElement =
        $(String.format("[id$=':task-detail-%s-container']", sourceName)).shouldBe(appear, DEFAULT_TIMEOUT);
    SelenideElement destinationElement =
        $(By.cssSelector(String.format("[id$=':task-detail-%s-container']", destinationName))).shouldBe(appear,
            DEFAULT_TIMEOUT);
    sourceElement.scrollIntoView(ScrollIntoViewOptions.instant().block(Block.center));
    destinationElement.scrollIntoView(ScrollIntoViewOptions.instant().block(Block.center));
    Actions actions = new Actions(WebDriverRunner.getWebDriver());
    Action moveWidget = actions.dragAndDrop(sourceElement, destinationElement).build();
    moveWidget.perform();
  }

  public SelenideElement getSwitchToViewModeButtonElement() {
    return $("[id$=':switch-to-view-mode-button']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public void clickOnSwitchToViewModeButton() {
    $(By.cssSelector("[id$=':switch-to-view-mode-button']")).shouldBe(getClickableCondition()).click();
  }

  public SelenideElement getResetButtonElement() {
    return $(By.cssSelector("[id$=':reset-details-settings-button']")).shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public void clickOnResetToDefaultButton() {
    getResetButtonElement().shouldBe(getClickableCondition()).click();
  }

  public SelenideElement getTaskGeneralInformation() {
    return $("[id$=':task-detail-general-container']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void openAddNoteDialog() {
    $("[id$=':task-notes:add-note-command']").shouldBe(getClickableCondition()).click();
    $("[id$=':task-notes:add-new-note-dialog']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getAddNoteDialog() {
    var noteDialog = $("[id$=':task-notes:add-new-note-dialog']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    noteDialog.$("button[id$=':save-add-note-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT);
    Sleeper.sleep(500); // Explicitly wait for better screenshots
    return noteDialog;
  }

  public void closeAddNoteDialog() {
    $("a[id$=':task-notes:task-add-new-note-form:cancel-add-note-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("div[id$=':task-notes:task-add-new-note-form:save-add-note-command']").shouldBe(disappear, DEFAULT_TIMEOUT);
  }

  public void waitUtilsTaskDetailsDisplayed() {
    $("[id$=':task-detail-container']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void addNoteToTaskWithContent(String content) {
    $("div.ui-dialog[aria-hidden='false']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    SelenideElement addNoteDialog = $("div.ui-dialog[aria-hidden='false']").shouldBe(appear, DEFAULT_TIMEOUT);
    addNoteDialog.$("textarea[id$='note-content']").sendKeys(content);
    addNoteDialog.$("button[id$='save-add-note-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
  }

  public void openAddAttachmentDialog() {
    $("[id$=':task-documents:add-document-command']").shouldBe(appear, DEFAULT_TIMEOUT)
        .shouldBe(getClickableCondition()).click();
    $("[id$=':task-documents:document-upload-dialog']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    $("button[id$=':task-documents:document-upload-close-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT);
  }

  public SelenideElement getAddAttachmentDialog() {
    var uploadDialog = $("[id$=':task-documents:document-upload-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
    uploadDialog.$(".ui-dialog-title").shouldBe(appear, DEFAULT_TIMEOUT).click();
    Sleeper.sleep(500); // Explicitly wait for better screenshots
    return uploadDialog;
  }

  public void closeAddAttachmentDialog() {
    $("button[id$=':task-documents:document-upload-close-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("[id$=':task-documents:document-upload-dialog']").shouldBe(Condition.disappear, DEFAULT_TIMEOUT);
  }

  public void uploadDocument(String path) {
    uploadDocumentByPath(path);
    $("span[class$='ui-messages-info-summary']").shouldBe(appear, DEFAULT_TIMEOUT);
    $("button[id$=':task-documents:document-upload-close-command']").shouldBe(getClickableCondition()).click();
  }

  private void uploadDocumentByPath(String path) {
    $("input[id$='document-upload-panel_input']").shouldBe(Condition.exist, DEFAULT_TIMEOUT).sendKeys(path);
  }

  public SelenideElement getTaskHistories() {
    return $("[id$=':task-detail-note-container']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getTaskAttachment() {
    return $("[id$=':task-detail-document-container']").shouldBe(appear, DEFAULT_TIMEOUT);
  }


  private void openDocumentActionsMenu() {
    $("button[id$='document-actions-menu']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
  }

  public WebElement getDeleteDocumentConfirmDialog() {
    openDocumentActionsMenu();
    $("a[id$='delete-file']").shouldBe(getClickableCondition()).click();
    return $("div[id$='document-deletion-dialog_content']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public String openWorkflowEventDialog() {
    openActionPanel();
    clickOnShowWorkflowEventLink();
    return getDataOfWorkflowEventsTable();
  }

  private String getDataOfWorkflowEventsTable() {
    List<WebElement> cells =
        $("tbody[id$='events-table_data']").shouldBe(appear, DEFAULT_TIMEOUT).findElements(By.cssSelector("td"));
    return String.join(",", cells.stream().map(WebElement::getText).collect(Collectors.toList()));
  }

  public void clickOnShowWorkflowEventLink() {
    $("a[id$=':task-workflow-event-command']").shouldBe(getClickableCondition()).click();
    $("div[id$='events-table']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getWorkflowEventsTable() {
    $("th[id*='events-table:']").shouldBe(appear, DEFAULT_TIMEOUT);
    return $("div[id$='workflow-events-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public List<String> getWorkflowEventsReflowSortOptions() {
    return $$("select[id$='events-table_reflowDD'] option").shouldHave(CollectionCondition.sizeGreaterThan(0), DEFAULT_TIMEOUT)
        .asFixedIterable().stream().map(option -> option.getAttribute("textContent")).collect(Collectors.toList());
  }

  public List<String> getWorkflowEventsSortableHeaderAriaLabels() {
    return $$("div[id$='workflow-events-dialog'] th.ui-sortable-column:not([id$='_clone'])").shouldHave(CollectionCondition.sizeGreaterThan(0), DEFAULT_TIMEOUT)
        .asFixedIterable().stream().map(header -> header.getAttribute("aria-label")).collect(Collectors.toList());
  }

  public void closeWorkflowEventDialog() {
    $("div[id$='workflow-events-dialog'] .ui-dialog-titlebar-close").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("div[id$='workflow-events-dialog']").shouldBe(disappear, DEFAULT_TIMEOUT);
  }

  public void clickOnShowMoreHistories() {
    $("[id$=':task-notes:show-more-note-link']").shouldBe(getClickableCondition()).click();
  }

  public void waitForIFrameURLWidgetLoad() {
    SelenideElement iframe = $("iframe[name='custom-widget-iframe-url']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    iframe.shouldHave(Condition.attributeMatching("src", ".*lucide\\.dev.*"));
  }

  public void waitForIFrameWidgetLoad() {
    switchToIframeWithWebElement($("iframe[name$='custom-widget-iframe']"));
    $(".container.frame").shouldBe(Condition.visible, DEFAULT_TIMEOUT);
    switchBackToParent();
  }

  public String getTaskUuid() {
    String url = getWindowOpenUrl($("[id$='show-more-note-link']"));
    return url.split("uuid=")[1];
  }

  public List<String> getTaskNoteHasAuthors() {
    ScreenshotUtils.resizeBrowser(new Dimension(2560, 1600));
    $("th.task-document-author").shouldBe(appear);
    ElementsCollection noteAuthorElements =
        $$("td.task-document-author .name-after-avatar").shouldBe(CollectionCondition.sizeGreaterThanOrEqual(1));
    return noteAuthorElements.asFixedIterable().stream().map(w -> w.getText()).collect(Collectors.toList());
  }

  public List<String> getTaskNoteAuthors() {
    ElementsCollection noteAuthorElements = $$("td.task-document-author .name-after-avatar")
        .shouldBe(CollectionCondition.sizeGreaterThanOrEqual(0), DEFAULT_TIMEOUT);
    return noteAuthorElements.asFixedIterable().stream().map(w -> w.getText()).collect(Collectors.toList());
  }

  public void clickBackButton() {
    $("[id$=':task-detail-title-form:back-to-previous-page']").scrollIntoView(ScrollIntoViewOptions.instant().block(Block.center));
    waitForElementClickableThenClick($("[id$=':task-detail-title-form:back-to-previous-page']"));
  }

  public void switchToCaseInfoIframe() {
    switchToIframeWithId("i-frame-case-details");
  }

  public NewDashboardPage goBackToTaskListFromTaskDetails() {
    clickBackButton();
    return new NewDashboardPage();
  }

  public TaskIFrameTemplatePage clickStartTask() {
    WaitHelper.waitForNavigation(() -> {
      findElementByCssSelector("[id$=':task-detail-start-command']").click();
    });
    switchToIFrameOfTask();
    return new TaskIFrameTemplatePage();
  }

  public CaseDetailsPage clickStartTaskWithoutDialog() {
    $("[id$=':task-detail-start-command']").shouldBe(appear).click();
    return new CaseDetailsPage();
  }

  public void changePriorityOfTask(int priorityValue) {
    // task-detail-template:widgets:0:priority-form:edit-priority-inplace_display
    findElementByCssSelector("[id$=':priority-form:edit-priority-inplace_display']").click();
    waitForElementDisplayed(By.cssSelector("[id$=':priority-form:priority-select-menu_label']"),
        true);
    findElementByCssSelector("[id$=':priority-form:priority-select-menu_label']").click();
    $("[id$=':priority-form:priority-select-menu_panel']").shouldBe(appear, DEFAULT_TIMEOUT);
    SelenideElement prioritySelectElement = findElementByCssSelector(
        String.format("[id$=':priority-form:priority-select-menu_%d']", priorityValue));
    waitForElementDisplayed(prioritySelectElement, true);
    prioritySelectElement.click();
    waitForElementDisplayed(
        $("[id$=':priority-form:priority-select-menu_panel']"), false);
    clickByJavaScript($("[id$=':priority-form:edit-priority-inplace_editor'] .ui-inplace-save"));
    waitForElementDisplayed(
        By.cssSelector("[id$=':priority-form:edit-priority-inplace_editor'] .ui-inplace-save"),
        false);
  }

  public String getTaskNameInDialog() {
    String eyebrow = $(".task-detail-eyebrow").shouldBe(appear, DEFAULT_TIMEOUT).getText();
    String name = $(".task-detail-name").shouldBe(appear, DEFAULT_TIMEOUT).getText();
    return eyebrow + ": " + name;
  }

  public String getTaskName() {
    String[] breadcrumbTexts = getTextOfCurrentBreadcrumb().split(":");
    int item = breadcrumbTexts.length;
    if (item > 1) {
      return breadcrumbTexts[item - 1].trim();
    }
    return breadcrumbTexts[0].trim();
  }

  public CaseDetailsPage backToCaseDetails() {
    clickBackButton();
    return new CaseDetailsPage();
  }

  public void clickTaskListBreadCrumb() {
    waitForElementClickableThenClick(By.cssSelector(".portal-breadcrumb ol li:nth-of-type(2) .ui-menuitem-link"));
  }

  public SelenideElement getAllResponsible() {
    return $("[id$=':responsibles-more']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getUsersOfRoleButton() {
    return $(".task-general-info-responsibles a[id$=':role-users-activator']");
  }

  public SelenideElement getUsersOfRoleOverlay() {
    return $$("div[id$=':users-of-role-overlay']").findBy(Condition.visible);
  }

  public ElementsCollection getUsersOfRoleUsers() {
    return getUsersOfRoleOverlay().$$(".ui-datascroller-item .name-after-avatar");
  }

  public void filterUsersOfRole(String keyword) {
    getUsersOfRoleOverlay().$("input[id$=':ajax-keyword-filter']")
        .shouldBe(appear, DEFAULT_TIMEOUT).setValue(keyword);
  }

  public SelenideElement getAllExpiryResponsible() {
    return $("[id$=':all-expiry-responsibles'] a");
  }

  public SelenideElement getExpiryResponsibleDialog() {
    return $("[id$=':expiry-responsible-dialog']");
  }

  public void clickOnSystemNotesCheckbox(boolean checkboxShouldBeChecked) {
    waitForElementDisplayed(By.cssSelector("[id$=':task-history-content-container']"), true);
    var systemNotesCheckbox = findElementByCssSelector("[id$=':task-notes:show-system-notes-checkbox']");
    var checkbox = systemNotesCheckbox.findElement(By.cssSelector("div.ui-chkbox-box.ui-widget"));
    if ((checkboxShouldBeChecked && checkbox.getDomAttribute("class").contains("ui-state-active"))
        || (!checkboxShouldBeChecked && !checkbox.getDomAttribute("class").contains("ui-state-active"))) {
      return;
    } else {
      systemNotesCheckbox.findElement(By.cssSelector("span.ui-chkbox-label")).click();
      // Cannot identify when the ajax request of select checkbox is finished
      // So we need to wait for Ajax Indicator disappear
      clickOnSystemNotesCheckbox(checkboxShouldBeChecked);
    }
  }

  public void clickOnShowCustomFieldsDialog() {
    $("a[id$=':task-custom-fields-command']").shouldBe(getClickableCondition()).click();
    $("div[id$='task-custom-fields-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public SelenideElement getCustomFieldsDialog() {
    return $("div[id$='task-custom-fields-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public List<String> getCustomFieldNames() {
    return $$("span[id$='customFieldLabel']")
        .shouldBe(CollectionCondition.sizeGreaterThanOrEqual(0), DEFAULT_TIMEOUT)
        .asFixedIterable()
        .stream()
        .map(SelenideElement::getText)
        .collect(Collectors.toList());
  }

  public void openAfterEscalationDialog() {
    $(".task-expiry-activator-edit").shouldBe(getClickableCondition()).click();
  }

  public SelenideElement getAfterEscalationDialog() {
    return $(".task-escalation-activator-dialog").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public void closeAfterEscalationDialog() {
    $("div[id$='task-escalation-activator-dialog'] .ui-dialog-titlebar-close").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("div[id$='task-escalation-activator-dialog']").shouldBe(disappear, DEFAULT_TIMEOUT);
  }

  public SelenideElement openDestroyDialog() {
    openActionPanel();
    clickOnDestroyTaskLink();
    return $("div[id$='destroy-task-confirmation-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public void clickOnDestroyTaskLink() {
    $("a[id$=':task-destroy-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
  }

  public void closeDestroyDialog() {
    $("div[id$='destroy-task-confirmation-dialog'] .ui-dialog-titlebar-close").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
    $("div[id$='destroy-task-confirmation-dialog']").shouldBe(disappear, DEFAULT_TIMEOUT);
  }

  public SelenideElement openDelegateDialog() {
    openActionPanel();
    clickOnDelegateTaskLink();
    return $("div[id$='task-delegate-dialog']").shouldBe(appear, DEFAULT_TIMEOUT);
  }

  public void clickOnDelegateTaskLink() {
    $("a[id$=':task-delegate-command']").shouldBe(getClickableCondition(), DEFAULT_TIMEOUT).click();
  }

}
