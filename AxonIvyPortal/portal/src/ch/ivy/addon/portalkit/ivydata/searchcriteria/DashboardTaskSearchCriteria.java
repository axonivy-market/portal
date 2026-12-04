package ch.ivy.addon.portalkit.ivydata.searchcriteria;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;

import com.axonivy.portal.dto.dashboard.filter.DashboardFilter;
import com.axonivy.portal.enums.dashboard.filter.FilterOperator;
import com.axonivy.portal.util.filter.field.FilterField;
import com.axonivy.portal.util.filter.field.FilterFieldFactory;
import com.axonivy.portal.util.filter.field.TaskFilterFieldFactory;

import ch.ivy.addon.portalkit.dto.dashboard.ColumnModel;
import ch.ivy.addon.portalkit.dto.dashboard.taskcolumn.TaskColumnModel;
import ch.ivy.addon.portalkit.enums.DashboardColumnFormat;
import ch.ivy.addon.portalkit.enums.DashboardColumnType;
import ch.ivy.addon.portalkit.enums.DashboardStandardTaskColumn;
import ch.ivy.addon.portalkit.util.PortalCustomFieldUtils;
import ch.ivy.addon.portalkit.util.TaskUtils;
import ch.ivyteam.ivy.workflow.TaskState;
import ch.ivyteam.ivy.workflow.query.CaseQuery;
import ch.ivyteam.ivy.workflow.query.TaskQuery;
import ch.ivyteam.ivy.workflow.query.TaskQuery.ICustomFieldOrderBy;
import ch.ivyteam.ivy.workflow.query.TaskQuery.OrderByColumnQuery;

public class DashboardTaskSearchCriteria {

  private boolean canWorkOn;
  private boolean filterTasksByCurrentCaseOwner;
  private List<TaskColumnModel> columns;
  private List<DashboardFilter> filters;
  private List<DashboardFilter> userFilters;
  private String sortField;
  private boolean sortDescending;
  private boolean isInConfiguration;
  private String quickSearchKeyword;
  private boolean showPinnedItem;
  private List<String> excludeTechnicalTaskStates;

  public TaskQuery buildQuery() {
    TaskQuery query = buildQueryWithoutOrderByClause();
    TaskSortingQueryAppender appender = new TaskSortingQueryAppender(query);
    query = appender.appendSorting(this).toQuery();
    appendQuickSearchQuery(query);
    return query;
  }

  public TaskQuery buildQueryWithoutOrderByClause() {
    TaskQuery query = TaskQuery.create();
    queryFilters(query);
    queryCanWorkOn(query);
    if (showPinnedItem) {
      queryPinnedTasks(query);
    }
    queryExcludeTechnicalStates(query);
    return query;
  }

  private void queryExcludeTechnicalStates(TaskQuery query) {
    if (CollectionUtils.isNotEmpty(excludeTechnicalTaskStates)) {
      List<TaskState> convertedTechnicalTaskStates = excludeTechnicalTaskStates.stream()
          .flatMap(state -> Arrays.stream(TaskState.values())
              .filter(taskState -> taskState.name().equalsIgnoreCase(state)))
          .collect(Collectors.toList());

      if (CollectionUtils.isNotEmpty(convertedTechnicalTaskStates)) {
        query.where().state().isNotIn(convertedTechnicalTaskStates);
      }
    }
  }

  private void queryCanWorkOn(TaskQuery query) {
    if (canWorkOn) {
      query.where().currentUserCanWorkOn();
    }
  }

  private void queryComplexFilter(TaskQuery query, List<DashboardFilter> filterList) {
    if (CollectionUtils.isEmpty(filterList)) {
      return;
    }

    for (DashboardFilter filter : filterList) {
      if (Optional.ofNullable(filter).map(DashboardFilter::getOperator).isEmpty()) {
        continue;
      }

      FilterField filterField = TaskFilterFieldFactory.findBy(filter.getField(), filter.getFilterType());
      if (filterField != null) {
        
        TaskQuery filterQuery = filterField.generateFilterTaskQuery(filter);
        if (filterQuery != null) {
          query.where().and(filterQuery);
        }
      }
    }
  }

  private void appendQuickSearchTaskQueryByDashboardFilter(TaskQuery query, DashboardFilter filter) {
    FilterField filterField = TaskFilterFieldFactory.findBy(filter.getField(), filter.getFilterType());
    if (filterField != null) {
      TaskQuery filterQuery = filterField.generateFilterTaskQuery(filter);
      if (filterQuery != null) {
        query.where().or(filterQuery);
      }
    }
  }
  
  private void appendQuickSearchCaseQueryByDashboardFilter(TaskQuery query, DashboardFilter filter) {
    FilterField filterField = FilterFieldFactory.findBy(filter.getField());
    if (filterField != null) {
      CaseQuery filterQuery = filterField.generateFilterQuery(filter);
      if (filterQuery != null) {
        query.where().or().cases(filterQuery);
      }
    }
  }

  private void queryFilters(TaskQuery query) {
    List<DashboardFilter> allFilters = new ArrayList<>(CollectionUtils.union(filters, userFilters));
    if (CollectionUtils.isNotEmpty(allFilters)) {
      queryComplexFilter(query, allFilters);
    }
  }
  
  private void appendQuickSearchQuery(TaskQuery query) {
    if (StringUtils.isNotBlank(this.quickSearchKeyword)) {
      TaskQuery subQuery = TaskQuery.create();

      List<TaskColumnModel> quickSearchColumns = columns.stream()
          .filter(col -> Optional.ofNullable(col.getQuickSearch()).orElse(false)).collect(Collectors.toList());

      if (CollectionUtils.isNotEmpty(quickSearchColumns)) {
        for (ColumnModel column : quickSearchColumns) {
          DashboardStandardTaskColumn columnEnum = DashboardStandardTaskColumn.findBy(column.getField());
          if (columnEnum != null) {
            appendQuickSearchTaskQueryByDashboardFilter(subQuery, selectStandandFieldToQuickSearchQuery(columnEnum));
          } else {
            appendCustomFieldsForQuickSearchQuery(subQuery, column);
          }
        }
        query.where().and(subQuery);
      }
    }
  }

  private void appendCustomFieldsForQuickSearchQuery(TaskQuery subQuery, ColumnModel column) {
    switch (column.getType()) {
    case CUSTOM_BUSINESS_CASE -> appendQuickSearchCaseQueryByDashboardFilter(subQuery, selectCustomFieldToQuickSearchQuery(column, DashboardColumnType.CUSTOM_BUSINESS_CASE));
    case CUSTOM_CASE -> {
      appendQuickSearchCaseQueryByDashboardFilter(subQuery, selectCustomFieldToQuickSearchQuery(column, DashboardColumnType.CUSTOM_CASE));
      if (Boolean.TRUE.equals(column.getHasCmsValues())) {
        appendQuickSearchCaseQueryByDashboardFilter(subQuery, buildFilterForCustomFieldWithCmsValue(column.getField(), DashboardColumnType.CUSTOM_CASE));
      }
    }
    case CUSTOM -> {
      appendQuickSearchTaskQueryByDashboardFilter(subQuery, selectCustomFieldToQuickSearchQuery(column, DashboardColumnType.CUSTOM));
      if (Boolean.TRUE.equals(column.getHasCmsValues())) {
        appendQuickSearchTaskQueryByDashboardFilter(subQuery, buildFilterForCustomFieldWithCmsValue(column.getField(), DashboardColumnType.CUSTOM));
      }
    }
    default -> {}
    }
  }
  
  private DashboardFilter selectStandandFieldToQuickSearchQuery(DashboardStandardTaskColumn columnEnum) {
    return switch (columnEnum) {
      case APPLICATION -> buildQuickSearchToDashboardFilter(columnEnum.getField(), FilterOperator.IN, DashboardColumnType.STANDARD);
      default -> buildQuickSearchToDashboardFilter(columnEnum.getField(), FilterOperator.CONTAINS, DashboardColumnType.STANDARD);
    };
  }
  
  private DashboardFilter selectCustomFieldToQuickSearchQuery(ColumnModel column, DashboardColumnType type) {
    return buildQuickSearchToDashboardFilter(column.getField(), FilterOperator.CONTAINS, type);
  }
  
  private DashboardFilter buildFilterForCustomFieldWithCmsValue(String columnField, DashboardColumnType type) {
    DashboardFilter filter = new DashboardFilter();
    filter.setField(columnField);
    filter.setFilterType(type);
    filter.setOperator(FilterOperator.IN);
    filter.setValues(PortalCustomFieldUtils.getCmsValuesMatchingWithKeywordList(columnField, type, List.of(this.quickSearchKeyword)));
    return filter; 
  }

  private DashboardFilter buildQuickSearchToDashboardFilter(String columnField, FilterOperator operator, DashboardColumnType type) {
    DashboardFilter filter = new DashboardFilter();
    filter.setField(columnField);
    filter.setFilterType(type);
    filter.setOperator(operator);
    filter.setValues(List.of(this.quickSearchKeyword));
    return filter;
  }
  
  public String getSortField() {
    return sortField;
  }

  public void setSortField(String sortField) {
    this.sortField = sortField;
  }

  public boolean isSortDescending() {
    return sortDescending;
  }

  public void setSortDescending(boolean sortDescending) {
    this.sortDescending = sortDescending;
  }
  
  public boolean isInConfiguration() {
    return isInConfiguration;
  }
  
  public void setInConfiguration(boolean isInConfiguration) {
    this.isInConfiguration = isInConfiguration;
  }

  private class TaskSortingQueryAppender {

    private TaskQuery query;
    private OrderByColumnQuery order;
    private boolean sortStandardColumn;

    public TaskSortingQueryAppender(TaskQuery query) {
      this.query = query;
    }

    public TaskQuery toQuery() {
      return query;
    }

    public TaskSortingQueryAppender appendSorting(DashboardTaskSearchCriteria criteria) {
      appendSortByNameIfSet(criteria);
      appendSortByIdIfSet(criteria);
      appendSortByCreatedDateIfSet(criteria);
      appendSortByCompletedDateIfSet(criteria);
      appendSortByExpiryDateIfSet(criteria);
      appendSortByStateIfSet(criteria);
      appendSortByPriorityIfSet(criteria);
      appendSortByBusinessCaseIdIfSet(criteria);
      appendSortByTechnicalCaseIdIfSet(criteria);
      appendSortByWorkerIfSet(criteria);
      appendSortByCustomFieldIfSet(criteria);
      if (order != null && isSortDescending()) {
        order.descending();
      }
      // Issue happens with Postgres DB, doesn't happen in designer and Mssql
      if (StringUtils.isNotBlank(criteria.getSortField())
          && !DashboardStandardTaskColumn.ID.getField().equalsIgnoreCase(criteria.getSortField())) {
        query.orderBy().taskId().descending();
      }
      return this;
    }

    private void appendSortByNameIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.NAME.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().name();
        sortStandardColumn = true;
      }
    }
    
    private void appendSortByIdIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.ID.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().taskId();
        sortStandardColumn = true;
      }
    }
    
    private void appendSortByStateIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.STATE.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().state();
        sortStandardColumn = true;
      }
    }

    private void appendSortByExpiryDateIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.EXPIRY.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().expiryTimestamp();
        sortStandardColumn = true;
      }
    }

    private void appendSortByPriorityIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.PRIORITY.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().priority();
        sortStandardColumn = true;
      }
    }

    private void appendSortByCreatedDateIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.CREATED.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().startTimestamp();
        sortStandardColumn = true;
      }
    }

    private void appendSortByCompletedDateIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.COMPLETED.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().endTimestamp();
        sortStandardColumn = true;
      }
    }
    
    private void appendSortByWorkerIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.WORKER.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().workerUserDisplayName();
        sortStandardColumn = true;
      }
    }

    private void appendSortByBusinessCaseIdIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.BUSINESS_CASE_ID.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().businessCaseId();
        sortStandardColumn = true;
      }
    }

    private void appendSortByTechnicalCaseIdIfSet(DashboardTaskSearchCriteria criteria) {
      if (DashboardStandardTaskColumn.TECHNICAL_CASE_ID.getField().equalsIgnoreCase(criteria.getSortField())) {
        order = query.orderBy().caseId();
        sortStandardColumn = true;
      }
    }

    private void appendSortByCustomFieldIfSet(DashboardTaskSearchCriteria criteria) {
      String sortField = criteria.getSortField();
      if (sortStandardColumn || StringUtils.isBlank(sortField)) {
        return;
      }
      
      TaskColumnModel sortColumn = columns.stream().filter(c -> Strings.CI.equals(sortField, c.getField()))
          .findFirst().orElse(null);
      DashboardColumnFormat format = sortColumn == null || sortColumn.getFormat() == null
          ? DashboardColumnFormat.STRING : sortColumn.getFormat();
      if (sortColumn != null && sortColumn.getType() == DashboardColumnType.CUSTOM
          && hasEmptyCustomFieldFilter(criteria, sortField, format)) {
        return;
      }
      final ICustomFieldOrderBy customField = query.orderBy().customField();

      switch (format) {
        case NUMBER:
          order = customField.numberField(sortField);
          break;
        case TIMESTAMP:
          order = customField.timestampField(sortField);
          break;
        default:
          if (PortalCustomFieldUtils.isSupportMultiLanguageTaskField(sortField)) {
            order = customField.stringField(sortField).values(PortalCustomFieldUtils.getAllLocalizedValueOnTaskField(sortField));
          } else {
            order = customField.stringField(sortField);
          }
      }
    }

    private boolean hasEmptyCustomFieldFilter(DashboardTaskSearchCriteria criteria, String sortField,
        DashboardColumnFormat format) {
      if (format != DashboardColumnFormat.NUMBER && format != DashboardColumnFormat.TIMESTAMP) {
        return false;
      }
      return containsEmptyCustomFieldFilter(criteria.filters, sortField)
          || containsEmptyCustomFieldFilter(criteria.userFilters, sortField);
    }

    private boolean containsEmptyCustomFieldFilter(List<DashboardFilter> filterList, String sortField) {
      if (CollectionUtils.isEmpty(filterList)) {
        return false;
      }
      for (DashboardFilter filter : filterList) {
        if (filter != null && filter.getFilterType() == DashboardColumnType.CUSTOM
            && filter.getOperator() == FilterOperator.EMPTY && Strings.CI.equals(sortField, filter.getField())) {
          return true;
        }
      }
      return false;
    }
  }

  public boolean getCanWorkOn() {
    return canWorkOn;
  }

  public void setCanWorkOn(boolean canWorkOn) {
    this.canWorkOn = canWorkOn;
  }

  public boolean isFilterTasksByCurrentCaseOwner() {
    return filterTasksByCurrentCaseOwner;
  }

  public void setFilterTasksByCurrentCaseOwner(boolean filterTasksByCurrentCaseOwner) {
    this.filterTasksByCurrentCaseOwner = filterTasksByCurrentCaseOwner;
  }

  public List<TaskColumnModel> getColumns() {
    return columns;
  }
  
  public void setColumns(List<TaskColumnModel> columns) {
    this.columns = columns;
  }
  
  public List<DashboardFilter> getFilters() {
    return filters;
  }

  public void setFilters(List<DashboardFilter> filters) {
    this.filters = filters;
  }

  public List<DashboardFilter> getUserFilters() {
    return userFilters;
  }

  public void setUserFilters(List<DashboardFilter> userFilters) {
    this.userFilters = userFilters;
  }

  public String getQuickSearchKeyword() {
    return quickSearchKeyword;
  }

  public void setQuickSearchKeyword(String quickSearchKeyword) {
    this.quickSearchKeyword = quickSearchKeyword;
  }

  public boolean showPinnedItem() {
    return showPinnedItem;
  }

  public void setShowPinnedItem(boolean showPinnedItem) {
    this.showPinnedItem = showPinnedItem;
  }

  public List<String> getExcludeTechnicalTaskStates() {
    return excludeTechnicalTaskStates;
  }

  public void setExcludeTechnicalTaskStates(List<String> excludeTechnicalTaskStates) {
    this.excludeTechnicalTaskStates = excludeTechnicalTaskStates;
  }

  private void queryPinnedTasks(TaskQuery query) {
    Set<String> pinnedTaskUuids = Optional.ofNullable(TaskUtils.getPinnedTaskUuids())
        .orElse(Collections.emptySet());

    if (pinnedTaskUuids.isEmpty()) {
      query.where().uuid().isEqual(StringUtils.EMPTY); // value that can never match
    } else {
      String[] uuidArray = pinnedTaskUuids.toArray(new String[0]);
      query.where().uuid().isIn(uuidArray);
    }
  }

}
