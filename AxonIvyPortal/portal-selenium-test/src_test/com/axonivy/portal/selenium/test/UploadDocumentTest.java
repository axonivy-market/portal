package com.axonivy.portal.selenium.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.FileHelper;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.common.Variable;
import com.axonivy.portal.selenium.page.CaseDetailsPage;
import com.axonivy.portal.selenium.page.CaseWidgetNewDashBoardPage;
import com.axonivy.portal.selenium.page.MainMenuPage;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;


@IvyWebTest
public class UploadDocumentTest extends BaseTest {

  private NewDashboardPage newDashboardPage;
  private MainMenuPage menuPage;
  private CaseWidgetNewDashBoardPage casePage;
  private CaseDetailsPage caseDetailsPage;

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
    createTestingTasks();
  }

  @Test
  public void uploadNormalDocument() {
    updateGlobalVariable(Variable.ENABLE_DOCUMENT_PREVIEW.getKey(), "true");
    initNewDashboardPage(TestAccount.ADMIN_USER);
    casePage = menuPage.openCaseList();
    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    int initialCount = caseDetailsPage.documentNames().size();
    caseDetailsPage.uploadDocumentWithoutError(FileHelper.getAbsolutePathToTestFile("test-no-files-no-js.pdf"));
    caseDetailsPage.documentNames().shouldHave(CollectionCondition.size(initialCount + 1));
    assertTrue(caseDetailsPage.getFirstItemPreviewDocumentVisible());
  }

  @Test
  public void uploadScriptDocumentAndGetError() {
    enableScriptCheckingInPortalSetting();
    initNewDashboardPage(TestAccount.ADMIN_USER);
    casePage = menuPage.openCaseList();

    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    caseDetailsPage.openAddDocumentDialogAndUploadDocument(FileHelper.getAbsolutePathToTestFile("test-with-macro.doc"));
    caseDetailsPage
        .checkUploadDocumentErrorContent("This file is not allowed to upload because it contains some script!");
    caseDetailsPage.closeUploadDocumentDialog();

    caseDetailsPage.openAddDocumentDialogAndUploadDocument(FileHelper.getAbsolutePathToTestFile("test-with-macro.xls"));
    caseDetailsPage
        .checkUploadDocumentErrorContent("This file is not allowed to upload because it contains some script!");
    caseDetailsPage.closeUploadDocumentDialog();

    caseDetailsPage
        .openAddDocumentDialogAndUploadDocument(FileHelper.getAbsolutePathToTestFile("test-no-files-with-js.pdf"));
    caseDetailsPage
        .checkUploadDocumentErrorContent("This file is not allowed to upload because it contains some script!");
    caseDetailsPage.closeUploadDocumentDialog();
  }

  @Test
  public void uploadUnsupportedFileType() {
    enableScriptCheckingInPortalSetting();
    initNewDashboardPage(TestAccount.ADMIN_USER);
    casePage = menuPage.openCaseList();

    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    caseDetailsPage
        .openAddDocumentDialogAndUploadDocument(FileHelper.getAbsolutePathToTestFile("unsupportedExtension.abc"));
    caseDetailsPage.checkUploadDocumentErrorContent("This file type is not accepted!");

    disableScriptCheckingInPortalSetting();
  }

  @Test
  public void uploadDocumentAndCheckDocumentName() {
    updateGlobalVariable(Variable.ENABLE_DOCUMENT_PREVIEW.getKey(), "true");
    final String pdfFile = "test-no-files-no-js.pdf";
    final String wordFile = "test-ms-word-extension.doc";
    final String unsupportFile = "unsupportedExtension.abc";

    updateFileExtensionWhiteListInPortalSetting();
    initNewDashboardPage(TestAccount.ADMIN_USER);
    casePage = menuPage.openCaseList();
    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    caseDetailsPage.uploadDocumentWithoutError(FileHelper.getAbsolutePathToTestFile(pdfFile));
    isCorrectIconExtension(pdfFile, "ti-file-type-pdf");
    // can preview this document
    assertTrue(caseDetailsPage.getFirstItemPreviewDocumentVisible());

    casePage = menuPage.openCaseList();
    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    caseDetailsPage.uploadDocumentWithoutError(FileHelper.getAbsolutePathToTestFile(wordFile));
    isCorrectIconExtension(wordFile, "ti-file-type-doc");
    // can not preview
    assertFalse(caseDetailsPage.getFirstItemPreviewDocumentVisible());

    casePage = menuPage.openCaseList();
    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    caseDetailsPage.uploadDocumentWithoutError(FileHelper.getAbsolutePathToTestFile(unsupportFile));
    isCorrectIconExtension(unsupportFile, "ti-file");
    // can not preview
    assertFalse(caseDetailsPage.getFirstItemPreviewDocumentVisible());
  }

  private boolean isCorrectIconExtension(String fileName, String iconClass) {
    final String caseDetailDocumentClass = "case-details-document-download-icon";
    ElementsCollection documentItems = caseDetailsPage.findDocumentItemInCaseDetailsDocumentTable();

    documentItems.asFixedIterable().forEach(doc -> {
      String uploadedFileName = doc.$(".js-document-name").shouldBe(Condition.appear, DEFAULT_TIMEOUT).getText();
      if (uploadedFileName.equalsIgnoreCase(fileName)) {
        SelenideElement docSymbol = doc.$(By.cssSelector("." + caseDetailDocumentClass))
            .shouldBe(Condition.appear, DEFAULT_TIMEOUT);
        docSymbol.shouldHave(Condition.cssClass(iconClass), DEFAULT_TIMEOUT);
      }
    });
    return true;
  }

  @Test
  public void addUnspportedFileTypeToSettingAndUploadFile() {
    updateFileExtensionWhiteListInPortalSetting();
    initNewDashboardPage(TestAccount.ADMIN_USER);
    casePage = menuPage.openCaseList();

    caseDetailsPage = casePage.openDetailsCase("Leave Request");
    int initialCount = caseDetailsPage.documentNames().size();
    caseDetailsPage.uploadDocumentWithoutError(FileHelper.getAbsolutePathToTestFile("unsupportedExtension.abc"));
    caseDetailsPage.documentNames().shouldHave(CollectionCondition.size(initialCount + 1));
  }

  private void initNewDashboardPage(TestAccount account) {
    login(account);
    showNewDashboard();
    newDashboardPage = new NewDashboardPage();
    newDashboardPage.waitForCaseWidgetLoaded();
    menuPage = new MainMenuPage();
  }

  private void updateFileExtensionWhiteListInPortalSetting() {
    updatePortalSetting(Variable.UPLOAD_DOCUMENT_WHITELIST_EXTENSION.getKey(), ", abc, pdf, doc");
  }

  private void disableScriptCheckingInPortalSetting() {
    updatePortalSetting(Variable.ENABLE_SCRIPT_CHECKING_FOR_UPLOADED_DOCUMENT.getKey(), "false");
  }

  private void enableScriptCheckingInPortalSetting() {
    updatePortalSetting(Variable.ENABLE_SCRIPT_CHECKING_FOR_UPLOADED_DOCUMENT.getKey(), "true");
  }
}
