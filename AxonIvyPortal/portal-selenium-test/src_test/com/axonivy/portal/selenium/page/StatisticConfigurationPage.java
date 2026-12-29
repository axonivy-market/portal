package com.axonivy.portal.selenium.page;

import static com.codeborne.selenide.Condition.appear;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

import org.openqa.selenium.WebElement;

import com.axonivy.portal.selenium.common.ComplexFilterHelper;
import com.axonivy.portal.selenium.common.FilterOperator;
import com.axonivy.portal.selenium.common.FilterValueType;
import com.axonivy.portal.selenium.common.SelectOneMenu;
import com.axonivy.portal.selenium.common.Sleeper;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

public class StatisticConfigurationPage extends TemplatePage {

  @Override
  protected String getLoadedLocator() {
    return ".statistic-configuration__preview";
  }

  public void setChartName(String name) {
    $("input[id$='config-form:name']").shouldBe(appear, DEFAULT_TIMEOUT).sendKeys(name);
  }

  private void selectAndWaitForChartColors(String field, String value) {
    var menu = $("div[id$='config-form:" + field + "']").shouldBe(appear);
    if (menu.$(".ui-selectonemenu-label").has(Condition.exactText(value))) {
      return;
    }
    var colors = $("[id$='config-form:chart-background-colors']");
    var oldColors = colors.should(Condition.exist).cached();
    SelectOneMenu.select(menu, value);
    oldColors.shouldNot(Condition.exist);
    colors.should(Condition.exist);
  }

  public void changeChartTarget(String chartTargetName) {
    selectAndWaitForChartColors("target", chartTargetName);
  }

  public void changeChartType(String chartTypeName) {
    selectAndWaitForChartColors("type", chartTypeName);
  }

  public void changeKPIField(String kpiFieldName) {
    SelectOneMenu.select($("div[id$='config-form:kpi-custom-fields']"), kpiFieldName);
  }

  public void changeAggregationMethod(String aggMethod) {
    SelectOneMenu.select($("div[id$='config-form:kpi-aggregation-method']"), text(aggMethod));
  }

  public void changeCustomFieldGroupBy(String customField) {
    selectAndWaitForChartColors("aggregates-custom-fields", customField);
  }

  public void changeGroupBy(String groupByName) {
    selectAndWaitForChartColors("aggregates", groupByName);
  }

  public ElementsCollection getPermissions() {
    $("div[id='config-form:permissions']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    return $$("div[id='config-form:permissions'] ul li");
  }

  public ElementsCollection getAggregationItems() {
    return $$("select[id$='config-form:aggregates_input'] option");
  }

  public ElementsCollection getTimeIntervalItems() {
    $("div[id='config-form:aggregates-custom-fields-intervals']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    return $$("select[id$='config-form:aggregates-custom-fields-intervals_input'] option");
  }

  public ElementsCollection getCaseCustomFieldItems() {
    $("div[id='config-form:aggregates-custom-fields']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    return $$("select[id$='config-form:aggregates-custom-fields_input'] option");
  }

  public ElementsCollection getKpiFieldsItems() {
    $("div[id='config-form:kpi-custom-fields']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    return $$("select[id$='config-form:kpi-custom-fields_input'] option");
  }

  public ElementsCollection getAggregationMethodItems() {
    $("div[id='config-form:kpi-aggregation-method']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    return $$("select[id$='config-form:kpi-aggregation-method_input'] option");
  }

  public String getPreviewChartNumberLabel() {
    return $("div[id$='config-form:stat-chart-widget__content']").shouldBe(Condition.appear, DEFAULT_TIMEOUT).$$("div.chart-content-card > div.chart-label-container").first().text();
  }

  public double getPreviewChartNumberValue() {
    String numberStr = $("div[id$='config-form:stat-chart-widget__content']").shouldBe(Condition.appear, DEFAULT_TIMEOUT).$$("div.chart-content-card > div.chart-number-container").first().text();
    return Double.parseDouble(numberStr);
  }

  public void backgroundColorVisible() {
    $("div[id$='config-form:background-colors-container']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void axisXYVisible() {
    $("div[id$='config-form:x-axis-title-container']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
    $("div[id$='config-form:y-axis-title-container']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void autoRefeshToggleVisible() {
    $("div[id$='config-form:refresh-interval-enabled']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }
  
  public void toggleAutoRefresh() {
    $("div[id$='config-form:refresh-interval-enabled']").shouldBe(Condition.appear, DEFAULT_TIMEOUT).click();
  }

  public void hideLabelVisible() {
    $("div[id$='config-form:hide-label']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void chartCanvasVisible() {
    $("canvas[id$='preview-statistic-chart']").shouldBe(Condition.appear, DEFAULT_TIMEOUT);
  }

  public void clickGeneratePreviewChart() {
    $("button[id$='config-form:generate-statistic-chart'").shouldBe(Condition.appear, DEFAULT_TIMEOUT).click();
    waitForElementClickable($("button[id$='config-form:generate-statistic-chart'"));
  }

  public void clickCreateStatisticChart() {
    $("button[id$='config-form:create-statistic-chart'").shouldBe(Condition.appear, DEFAULT_TIMEOUT).click();
  }

  public void addFilter(String columnName, FilterOperator operator) {
    ComplexFilterHelper.addFilter(columnName, operator);
  }

  public void inputValueOnLatestFilter(FilterValueType type, Object... values) {
    ComplexFilterHelper.inputValueOnLatestFilter(type, values);
  }

  public void changeOperator(String filterLabel, FilterOperator operator, String type) {
    ComplexFilterHelper.changeOperator(filterLabel, operator, type);
  }
  
  public void toggleConditionBasedColoring() {
    var thresholds = $("div[id$='config-form:condition-background-colors-container']");
    boolean enabled = thresholds.isDisplayed();
    waitForElementClickableThenClick("div[id$='config-form:condition-based-coloring-enabled-toggle']");
    thresholds.shouldBe(enabled ? Condition.hidden : appear);
  }

  private SelenideElement getUserThreshold() {
    return getConditionBackgroundColorsContainer().shouldBe(appear, DEFAULT_TIMEOUT).$("span[id$='config-form:user-threshold']");
  }
  
  public void addNewCondition() {
    getUserThreshold().shouldBe(appear, DEFAULT_TIMEOUT).$("button[id$='config-form:add-threshold']").shouldBe(clickable()).click();
  }
  
  private SelenideElement getChartBackgroundColor() {
    return $("span[id$='config-form:chart-background-colors']");
  }
  
  private SelenideElement getConditionBackgroundColorsContainer() {
    return getChartBackgroundColor().shouldBe(appear, DEFAULT_TIMEOUT).shouldBe(appear, DEFAULT_TIMEOUT).$("div[id$='config-form:condition-background-colors-container']");
  }
  
  public void verifyColoringScopeVisible() {
    $("div[id$='config-form:condition-based-coloring-scope']").shouldBe(appear, DEFAULT_TIMEOUT);
  }
  
  public void selectColoringScope(String scope) {
    selectAndWaitForChartColors("coloring-option", scope);
  }
  
  public WebElement getColoringScope() {
    $("div[id$='config-form:coloring-option'] div.ui-selectonemenu-trigger").shouldBe(getClickableCondition()).click();
    Sleeper.sleep(500); // Explicitly wait for better screenshots
    return $("div[id$='config-form:coloring-option_panel']").shouldBe(appear, DEFAULT_TIMEOUT);
  }
  
  private SelenideElement threshold(int index) {
    return $(String.format("div[id$='config-form:condition-background-color-list:%d:threshold-component:threshold-panel']", index))
        .shouldBe(appear);
  }

  public void configureThreshold(int index, String operator, String value, String color) {
    var row = threshold(index);
    SelectOneMenu.select(row.$(".threshold-operator-value").scrollIntoCenter(), operator);
    row.$(".threshold-input-value input").shouldBe(Condition.editable).setValue(value);
    row.$("input.threshold-color-value").shouldBe(Condition.editable).setValue(color);
  }

  public void configureThresholdWithCategory(int index, String operator, String value, String color, String category) {
    SelectOneMenu.select(threshold(index).$(".threshold-category-data").scrollIntoCenter(), category);
    configureThreshold(index, operator, value, color);
  }

  public void clearAllConditions() {
    ElementsCollection deleteButtons = $$("button[id$=':remove-threshold']");
    while (deleteButtons.size() > 0) {
      deleteButtons.first().shouldBe(getClickableCondition()).click();
      deleteButtons = $$("button[id$=':remove-threshold']");
    }
  }
  
  public void verifyDefaultColorPickerVisible() {
    $("div[id$='config-form:statistic_defaultBackgroundColor']").shouldBe(appear, DEFAULT_TIMEOUT);
  }
  
  public void verifyConditionBasedColoringNotVisible() {
    $("div[id$='config-form:condition-based-coloring-enabled-toggle']").shouldNot(appear);
  }
  
  public void selectCustomField(String customFieldName) {
    changeCustomFieldGroupBy(customFieldName);
  }
  
  public void verifyCustomFieldSelectionVisible() {
    $("div[id$='config-form:aggregates-custom-fields']").shouldBe(appear, DEFAULT_TIMEOUT);
  }
  
  public void verifyNoDataAvailableMessage() {
    $("div[id$='config-form:condition-background-colors-container'] div.col-12")
      .shouldBe(appear, DEFAULT_TIMEOUT);
  }
  
  public void enableDrillDownFeature() {
    SelenideElement drillDownToggle = getDrillDownToggle();
    drillDownToggle.shouldBe(appear, DEFAULT_TIMEOUT);
    
    if (!drillDownToggle.$("input[type='checkbox']").isSelected()) {
      drillDownToggle.shouldBe(getClickableCondition()).click();
    }
  }

  public boolean isDrillDownFeatureEnabled() {
    SelenideElement drillDownToggle = getDrillDownToggle();
    drillDownToggle.shouldBe(appear, DEFAULT_TIMEOUT);
    return drillDownToggle.$("input[type='checkbox']").isSelected();
  }
  
  public void saveStatisticConfiguration() {
    SelenideElement saveButton = $("button[id$='config-form:create-statistic-chart']");
    saveButton.shouldBe(appear, DEFAULT_TIMEOUT);
    saveButton.shouldBe(getClickableCondition()).click();
  }

  private SelenideElement getDrillDownToggle() {
    return $("div[id$='config-form:chart-drill-down-toggle']");
  }
}
