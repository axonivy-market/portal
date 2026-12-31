package com.axonivy.portal.selenium.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.FileHelper;
import com.axonivy.portal.selenium.page.component.DocumentTableComponentPage;

@IvyWebTest
public class DocumentTableComponentTest extends BaseTest {

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
    redirectToRelativeLink(documentTableComponentUrl);
  }

  @Test
  public void testUploadDocument() {
    uploadAndCheckPersistence("sample-file.txt");
  }

  @Test
  public void testUploadMultipleDocuments() {
    var documents = new DocumentTableComponentPage();
    String textFile = "sample-file.txt";
    String pdfFile = "test-no-files-no-js.pdf";
    documents.uploadMultipleDocuments(FileHelper.getAbsolutePathToTestFile(textFile), FileHelper.getAbsolutePathToTestFile(pdfFile));
    // Parallel responses can repaint the table out of order. Verify the persisted files on a fresh page.
    refreshPage();
    documents.assertDocuments(textFile, pdfFile);
  }

  @Test
  public void testPreviewDocument() {
    var documents = uploadAndCheckPersistence("sample-file.txt");
    documents.clickPreviewButton();
    documents.waitForPreviewDialog();
    assertTrue(documents.isPreviewContentDisplayed());
  }

  private DocumentTableComponentPage uploadAndCheckPersistence(String name) {
    var documents = new DocumentTableComponentPage();
    documents.uploadSampleDocument(FileHelper.getAbsolutePathToTestFile(name));
    documents.assertDocuments(name);
    refreshPage();
    documents.assertDocuments(name);
    return documents;
  }

  @Test
  public void testUploadDocumentToCustomFolder() {
    String documentTableCustomUploadFolderUrl = documentTableComponentUrl.replace("showCustomizedDocumentTableExample.ivp", "showDocumentTableWithUploadSubfolder.ivp");
    redirectToRelativeLink(documentTableCustomUploadFolderUrl);
    DocumentTableComponentPage documentTableComponentPage = new DocumentTableComponentPage();
    documentTableComponentPage.uploadSampleDocument(FileHelper.getAbsolutePathToTestFile("sample-file.txt"));
    refreshPage();
    documentTableComponentPage.waitForDocumentTableComponentPageLoaded();
    // expect empty table because upload folder is different to display folder
    assertTrue(documentTableComponentPage.isEmptyTable());
  }
}
