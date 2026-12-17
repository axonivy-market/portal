package ch.ivy.addon.portalkit.dto.dashboard;

import static ch.ivy.addon.portalkit.constant.DashboardConstants.REMOTE_COMMAND_PATTERN;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.primefaces.PrimeFaces;
import org.primefaces.model.SortMeta;

import com.axonivy.portal.dto.dashboard.WidgetInformationCategoryStatisticData;
import com.axonivy.portal.dto.dashboard.filter.DashboardFilter;
import com.axonivy.portal.enums.CaseQueryType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ch.ivy.addon.portalkit.datamodel.DashboardCaseLazyDataModel;
import ch.ivy.addon.portalkit.dto.dashboard.casecolumn.CaseColumnModel;
import ch.ivy.addon.portalkit.enums.DashboardWidgetType;
import ch.ivy.addon.portalkit.persistence.converter.JsonValueFilters.ExcludeBusinessCaseQueryType;
import ch.ivy.addon.portalkit.persistence.converter.JsonValueFilters.ExcludeTrue;
import ch.ivy.addon.portalkit.service.DashboardWidgetInformationService;
import ch.ivy.addon.portalkit.service.WidgetFilterService;
import ch.ivy.addon.portalkit.util.DashboardWidgetUtils;
import ch.ivy.addon.portalkit.util.SortFieldUtil;
import ch.ivyteam.ivy.workflow.caze.CaseBusinessState;
import io.github.axonivy.json.schema.annotations.Examples;

public class CaseDashboardWidget extends DashboardWidget {

  private static final long serialVersionUID = 3048837559125720787L;

  @JsonIgnore
  private DashboardCaseLazyDataModel dataModel;
  @JsonIgnore
  private Map<CaseBusinessState, Long> caseByStateStatistic;
  @JsonIgnore
  private List<WidgetInformationCategoryStatisticData> caseByCategoryStatistic;
  @JsonIgnore
  private List<ColumnModel> filterableColumns;
  @JsonInclude(JsonInclude.Include.NON_DEFAULT)
  private boolean enableQuickSearch;
  @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = ExcludeTrue.class)
  private boolean showWidgetInfo;
  @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = ExcludeTrue.class)
  private boolean showFullscreenMode;
  @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = ExcludeTrue.class)
  private boolean showPinnedToggle;
  @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = ExcludeBusinessCaseQueryType.class)
  private CaseQueryType caseQueryType;
  
  public CaseDashboardWidget() {
    dataModel = new DashboardCaseLazyDataModel();
    setColumns(new ArrayList<>());
    setFilters(new ArrayList<>());
    setUserFilters(new ArrayList<>());
    setShowWidgetInfo(true);
    setShowFullscreenMode(true);
    setShowPinnedToggle(true);
    setCaseQueryType(CaseQueryType.BUSINESS_CASE);
  }

  @JsonIgnore
  @Override
  public void buildStatisticInfos() {
    String combinedAjaxCommand = String.format(REMOTE_COMMAND_PATTERN, "buildStatisticCaseStates", getSafeId())
        .concat(String.format(REMOTE_COMMAND_PATTERN, "buildStatisticCaseCategory", getSafeId()));
    PrimeFaces.current().executeScript(combinedAjaxCommand);
  }

  @JsonIgnore
  public void buildCaseByStateStatistic() {
    caseByStateStatistic = DashboardWidgetInformationService.getInstance().buildStatisticOfCaseByState(dataModel);
  }

  @JsonIgnore
  public void buildCaseByCategoryStatistic() {
    caseByCategoryStatistic = DashboardWidgetInformationService.getInstance().buildStatisticOfCaseByCategory(dataModel);
  }

  @JsonIgnore
  public List<ColumnModel> getFilterableColumns() {
    return filterableColumns;
  }

  @JsonIgnore
  public void buildFilterableColumns(List<CaseColumnModel> caseColumns) {
    filterableColumns = DashboardWidgetUtils.buildCaseFilterableColumns(caseColumns);
  }

  @JsonIgnore
  public SortMeta getSortBy() {
    List<CaseColumnModel> columnModels = getColumns();
    if (CollectionUtils.isNotEmpty(columnModels)) {
      String sortField = getSortField();
      for (CaseColumnModel caseColumnModel : columnModels) {
        if (caseColumnModel.getField().equalsIgnoreCase(sortField)) {
          return SortFieldUtil.buildSortMeta(caseColumnModel.getField(), isSortDescending());
        }
      }
    }
    return null;
  }

  public String getSortField() {
    return this.dataModel.getCriteria().getSortField();
  }

  public void setSortField(String sortField) {
    this.dataModel.getCriteria().setSortField(sortField);
  }

  @JsonInclude(JsonInclude.Include.NON_DEFAULT)
  public boolean isSortDescending() {
    return this.dataModel.getCriteria().isSortDescending();
  }

  public void setSortDescending(boolean sortDescending) {
    this.dataModel.getCriteria().setSortDescending(sortDescending);
  }

  public DashboardCaseLazyDataModel getDataModel() {
    return dataModel;
  }

  public void setDataModel(DashboardCaseLazyDataModel dataModel) {
    this.dataModel = dataModel;
  }

  @JsonPropertyDescription("An array of predefined column configurations rendered in the case widget, requiring at least one item. Each column object must define a field and a type.")
  @JsonProperty(required = true)
  @Examples({"name", "description"})
  public List<CaseColumnModel> getColumns() {
    return this.dataModel.getCriteria().getColumns();
  }

  public void setColumns(List<CaseColumnModel> columns) {
    this.dataModel.getCriteria().setColumns(columns);
    buildFilterableColumns(columns);
  }

  @JsonIgnore
  public int getCaseCount() {
    return getDataModel().getRowCount();
  }

  @JsonIgnore
  public boolean isInConfiguration() {
    return this.dataModel.getCriteria().isInConfiguration();
  }

  @JsonIgnore
  public void setInConfiguration(boolean isInConfiguration) {
    this.dataModel.getCriteria().setInConfiguration(isInConfiguration);
  }

  @JsonIgnore
  public Map<CaseBusinessState, Long> getCaseByStateStatistic() {
    return caseByStateStatistic;
  }

  @JsonIgnore
  public List<WidgetInformationCategoryStatisticData> getCaseByCategoryStatistic() {
    return caseByCategoryStatistic;
  }

  public boolean isEnableQuickSearch() {
    return enableQuickSearch;
  }

  public void setEnableQuickSearch(boolean enableQuickSearch) {
    this.enableQuickSearch = enableQuickSearch;
  }

  @Override
  @JsonIgnore
  public void resetWidgetFilters() {
    setUserFilters(new ArrayList<>());
  }

  @JsonIgnore
  @Override
  public void onApplyUserFilters() {
    setUserFilters(this.getUserFilters().stream()
      .filter(Objects::nonNull)
        .filter(filter -> StringUtils.isNotBlank(filter.getField()))
      .collect(Collectors.toList()));

    getUserFilters().forEach(filter -> filter.setTemp(false));

    var filterService = WidgetFilterService.getInstance();
    userFilterCollection.updateUserFilterOptionValue(this);    
    filterService.storeUserSelectedFiltersToSession(id, getType(), userFilterCollection);
    userDefinedFiltersCount = DashboardWidgetUtils.countDefinedUserFilter(this);
  }

  @Override
  public void cancelUserFilter() {
    setUserFilters(getUserFilters().stream().filter(filter -> !filter.isTemp()).collect(Collectors.toList()));
  }

  @Override
  public DashboardWidgetType getType() {
    return DashboardWidgetType.CASE;
  }

  public List<DashboardFilter> getFilters() {
    return this.dataModel.getCriteria().getFilters();
  }

  public void setFilters(List<DashboardFilter> filters) {
    this.dataModel.getCriteria().setFilters(filters);
  }
  
  public void setShowWidgetInfo(boolean showWidgetInfo) {
    this.showWidgetInfo = showWidgetInfo;
  }
  
  public boolean isShowWidgetInfo() {
    return showWidgetInfo;
  }
  
  public void setShowFullscreenMode(boolean showFullscreenMode) {
    this.showFullscreenMode = showFullscreenMode;
  }
  
  public boolean isShowFullscreenMode() {
    return showFullscreenMode;
  }

  @JsonIgnore
  public List<DashboardFilter> getUserFilters() {
    return this.dataModel.getCriteria().getUserFilters();
  }

  @JsonIgnore
  public void setUserFilters(List<DashboardFilter> userFilters) {
    this.dataModel.getCriteria().setUserFilters(userFilters);
  }

  @Override
  @JsonIgnore
  public void loadUserFilter() {
    updateSavedFiltersSelection();

    // Don't load user filters when already loaded from session
    List<DashboardFilter> userFilters = getUserFilters();
    if (CollectionUtils.isNotEmpty(userFilters)) {
      // Clear temporary filters
      setUserFilters(userFilters.stream().filter(filter -> !filter.isTemp())
          .collect(Collectors.toList()));
      return;
    }

    var latestUserFilterOptions = getUserFilterCollection().getLatestFilterOption();
    WidgetFilterService.getInstance().updateFilterOptionsData(this, latestUserFilterOptions);
  }

  @Override
  public void setQuickSearchKeyword() {
    if (BooleanUtils.isTrue(enableQuickSearch)) {
      this.dataModel.getCriteria().setQuickSearchKeyword(this.getQuickSearchKeyword());
    } 
    else {
      this.setQuickSearchKeyword(StringUtils.EMPTY);
    }
  }

  @Override
  public void toggleShowPinned() {
    this.dataModel.setShowPinnedItem(showPinnedItem);
  }

  public boolean isShowPinnedToggle() {
    return showPinnedToggle;
  }

  public void setShowPinnedToggle(boolean showPinnedToggle) {
    this.showPinnedToggle = showPinnedToggle;
  }

  public CaseQueryType getCaseQueryType() {
    return caseQueryType;
  }

  public void setCaseQueryType(CaseQueryType caseQueryType) {
    this.caseQueryType = caseQueryType;
    if (this.dataModel != null && this.dataModel.getCriteria() != null) {
      this.dataModel.getCriteria().setCaseQueryType(caseQueryType);
    }
  }

}
