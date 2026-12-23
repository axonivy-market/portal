package com.axonivy.portal.selenium.test;

import java.util.Arrays;
import java.util.stream.Collectors;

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
    uploadAndCheckPersistence("sample-file.txt", "test-no-files-no-js.pdf");
  }

  @Test
  public void testPreviewDocument() {
    var documents = uploadAndCheckPersistence("sample-file.txt");
    documents.clickPreviewButton();
    documents.waitForPreviewDialog();
    assertTrue(documents.isPreviewContentDisplayed());
  }

  private DocumentTableComponentPage uploadAndCheckPersistence(String... names) {
    var documents = new DocumentTableComponentPage();
    String paths = Arrays.stream(names).map(FileHelper::getAbsolutePathToTestFile).collect(Collectors.joining("\n"));
    documents.uploadSampleDocument(paths);
    documents.assertDocuments(names);
    refreshPage();
    documents.assertDocuments(names);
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
