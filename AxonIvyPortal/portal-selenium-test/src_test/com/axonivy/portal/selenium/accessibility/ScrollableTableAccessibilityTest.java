package com.axonivy.portal.selenium.accessibility;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.focused;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.actions;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

@IvyWebTest
public class ScrollableTableAccessibilityTest extends BaseTest {

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
    redirectToRelativeLink(createTestingTasksUrl);
    redirectToNewDashBoard();
    new NewDashboardPage().waitForCaseWidgetLoaded();
  }

  @Test
  public void scrollableTableClonedHeadersHiddenAndKeyboardSortWorks() {
    assertClonedHeadersSanitized();

    SelenideElement sortableHeader = $$("div[id$='dashboard-tasks'] .ui-datatable-scrollable-header th.ui-sortable-column:not([id$='_clone'])")
        .filter(visible)
        .first()
        .shouldBe(visible, DEFAULT_TIMEOUT)
        .shouldHave(attribute("tabindex", "0"), DEFAULT_TIMEOUT);

    String initialSort = sortableHeader.getAttribute("aria-sort");
    executeJavaScript("arguments[0].focus();", sortableHeader);
    sortableHeader.shouldBe(focused, DEFAULT_TIMEOUT);
    sortableHeader.shouldHave(cssClass("ui-state-focus"), DEFAULT_TIMEOUT);

    actions().sendKeys(Keys.ENTER).perform();
    sortableHeader.shouldNotHave(attribute("aria-sort", initialSort != null ? initialSort : ""), DEFAULT_TIMEOUT);

    // Trigger PrimeFaces resize handler (resetColumnsWidth -> cloneTableHeader) and verify cloned headers stay sanitized
    executeJavaScript("window.dispatchEvent(new Event('resize'));");
    assertClonedHeadersSanitized();
  }

  private void assertClonedHeadersSanitized() {
    ElementsCollection clonedTheads = $$("thead.ui-datatable-scrollable-theadclone")
        .shouldHave(CollectionCondition.sizeGreaterThan(0), DEFAULT_TIMEOUT);
    int theadCount = clonedTheads.size();
    for (int i = 0; i < theadCount; i++) {
      SelenideElement thead = $$("thead.ui-datatable-scrollable-theadclone").get(i);
      thead.shouldHave(attribute("aria-hidden", "true"), DEFAULT_TIMEOUT);
      thead.shouldHave(attribute("role", "presentation"), DEFAULT_TIMEOUT);
      int thCount = thead.$$("th").size();
      for (int j = 0; j < thCount; j++) {
        SelenideElement th = $$("thead.ui-datatable-scrollable-theadclone").get(i).$$("th").get(j);
        th.shouldHave(attribute("role", "presentation"), DEFAULT_TIMEOUT);
        th.shouldNotHave(Condition.attribute("tabindex"), DEFAULT_TIMEOUT);
        assertNull(th.getDomAttribute("scope"), "Cloned header th should not have scope attribute");
        th.shouldNotHave(Condition.attribute("aria-sort"), DEFAULT_TIMEOUT);
      }
    }
  }
}
