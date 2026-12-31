package com.axonivy.portal.selenium.page.component;

import static com.codeborne.selenide.Selenide.$;

import com.axonivy.portal.selenium.page.TemplatePage;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;

public class DocumentTableComponentPage extends TemplatePage {

  @Override
  protected String getLoadedLocator() {
    return "div[id='form:document-table-component']";
  }

  public void uploadSampleDocument(String pathToFile) {
    selectDocuments(pathToFile);
    $("[id$=':document-upload-dialog'] span[class$='ui-messages-info-summary']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void uploadMultipleDocuments(String... paths) {
    selectDocuments(String.join("\n", paths));
    // The first response populates the empty table. Each pending upload still has a row in the dialog.
    getDocumentNames().first().shouldBe(Condition.visible);
    $("[id$=':document-upload-dialog']").$$(".ui-fileupload-row").shouldBe(CollectionCondition.empty);
  }

  private void selectDocuments(String paths) {
    $("[id$=':open-upload-dialog-button']").shouldBe(Condition.appear, DEFAULT_TIMEOUT).click();
    $("[id$=':document-upload-dialog']").shouldBe(Condition.visible, DEFAULT_TIMEOUT);
    $("[id$=':document-upload_input']").sendKeys(paths);
  }

  private ElementsCollection getDocumentNames() {
    return $("[id$=':document-table-component:document-table']").$$("td.document-name-column span[title]");
  }

  public void waitForDocumentTableComponentPageLoaded() {
    $("[id$=':document-table-component']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void assertDocuments(String... names) {
    var documentNames = getDocumentNames();
    documentNames.shouldHave(CollectionCondition.size(names.length));
    for (String name : names) {
      documentNames.findBy(Condition.attribute("title", name)).shouldBe(Condition.visible);
    }
  }

  public void clickPreviewButton() {
    $("[id$=':document-preview']").click();
  }

  public void waitForPreviewDialog() {
    $("[id$=':preview-document-dialog']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public boolean isPreviewContentDisplayed() {
    return $("object[type='application/pdf']").shouldBe(Condition.appear, DEFAULT_TIMEOUT).isDisplayed();
  }

  public boolean isEmptyTable() {
    return $("[id$=':document-table-component:document-table']").find("table tbody").$$("tr.ui-datatable-empty-message").size() == 1;
  }
}
