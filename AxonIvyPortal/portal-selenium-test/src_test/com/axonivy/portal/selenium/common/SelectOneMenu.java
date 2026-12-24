package com.axonivy.portal.selenium.common;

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
    menu.shouldBe(visible).shouldNotHave(cssClass("ui-state-disabled"));
    var panel = $(By.id(menu.getDomAttribute("id") + "_panel"));
    menu.$(".ui-selectonemenu-trigger").shouldBe(clickable).click();
    // The panel is visible before PrimeFaces accepts a selection.
    menu.$("[role=combobox]").shouldHave(attribute("aria-expanded", "true"));
    return panel;
  }

  public static void select(SelenideElement menu, String label) {
    select(menu, exactText(label));
  }

  public static void select(SelenideElement menu, WebElementCondition match) {
    var panel = open(menu);
    var option = panel.$$("li.ui-selectonemenu-item").findBy(match).shouldBe(clickable);
    String label = option.getDomAttribute("data-label");
    option.click();
    panel.shouldBe(hidden);
    menu.$(".ui-selectonemenu-label").shouldHave(exactText(label));
  }
}
