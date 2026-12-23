package com.axonivy.portal.selenium.common;

import static com.axonivy.portal.selenium.common.WaitHelper.DEFAULT_TIMEOUT;
import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.cssClass;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.hidden;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

import org.openqa.selenium.By;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;

/** PrimeFaces renders each selectOneMenu's options outside the menu, under its client ID. */
public final class SelectOneMenu {
  private SelectOneMenu() {}

  public static SelenideElement open(SelenideElement menu) {
    menu.shouldBe(visible, DEFAULT_TIMEOUT).shouldNotHave(cssClass("ui-state-disabled"), DEFAULT_TIMEOUT);
    var panel = $(By.id(menu.getDomAttribute("id") + "_panel"));
    menu.$(".ui-selectonemenu-trigger").shouldBe(clickable, DEFAULT_TIMEOUT).click();
    // The panel is visible before PrimeFaces accepts a selection.
    menu.$("[role=combobox]").shouldHave(attribute("aria-expanded", "true"), DEFAULT_TIMEOUT);
    return panel;
  }

  public static void select(SelenideElement menu, String label) {
    select(menu, exactText(label));
  }

  public static void select(SelenideElement menu, WebElementCondition match) {
    var panel = open(menu);
    var option = panel.$$("li.ui-selectonemenu-item").findBy(match).shouldBe(clickable, DEFAULT_TIMEOUT);
    String label = option.getDomAttribute("data-label");
    option.click();
    panel.shouldBe(hidden, DEFAULT_TIMEOUT);
    menu.$(".ui-selectonemenu-label").shouldHave(exactText(label), DEFAULT_TIMEOUT);
  }
}
