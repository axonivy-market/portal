package ch.ivy.addon.portalkit.util;

import java.io.IOException;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.primefaces.PrimeFaces;

import com.axonivy.portal.migration.dashboard.migrator.JsonDashboardMigrator;
import com.axonivy.portal.migration.dashboardtemplate.migrator.JsonDashboardTemplateMigrator;
import com.axonivy.portal.util.UploadDocumentUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.addon.portal.generic.menu.MenuView.PortalDashboardItemWrapper;
import ch.ivy.addon.portal.generic.navigation.PortalNavigator;
import ch.ivy.addon.portalkit.constant.IvyCacheIdentifier;
import ch.ivy.addon.portalkit.dto.dashboard.CaseDashboardWidget;
import ch.ivy.addon.portalkit.dto.dashboard.ColumnModel;
import ch.ivy.addon.portalkit.dto.dashboard.Dashboard;
import ch.ivy.addon.portalkit.dto.dashboard.DashboardOrder;
import ch.ivy.addon.portalkit.dto.dashboard.DashboardTemplate;
import ch.ivy.addon.portalkit.dto.dashboard.DashboardWidget;
import ch.ivy.addon.portalkit.dto.dashboard.TaskDashboardWidget;
import ch.ivy.addon.portalkit.dto.dashboard.WelcomeDashboardWidget;
import ch.ivy.addon.portalkit.enums.DashboardColumnType;
import ch.ivy.addon.portalkit.enums.PortalVariable;
import ch.ivy.addon.portalkit.enums.SessionAttribute;
import ch.ivy.addon.portalkit.persistence.converter.BusinessEntityConverter;
import ch.ivy.addon.portalkit.service.IvyCacheService;
import ch.ivy.addon.portalkit.service.exception.PortalException;
import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.security.ISecurityConstants;
import ch.ivyteam.ivy.security.IUser;

public class DashboardUtils {

  public final static String DASHBOARD_MENU_PREFIX = "_js__";
  public final static String PARENT_DASHBOARD_MENU_POSTFIX = "-parent-dashboard";
  public final static String MAIN_DASHBOARD_MENU_POSTFIX = "-main-dashboard";
  public final static String SUB_DASHBOARD_MENU_POSTFIX = "-sub-dashboard";
  public final static String PARENT_DASHBOARD_MENU_PATTERN = DASHBOARD_MENU_PREFIX + "%s" + PARENT_DASHBOARD_MENU_POSTFIX;
  public final static String MAIN_DASHBOARD_MENU_PATTERN = DASHBOARD_MENU_PREFIX + "%s" + MAIN_DASHBOARD_MENU_POSTFIX;
  public final static String SUB_DASHBOARD_MENU_PATTERN = DASHBOARD_MENU_PREFIX + "%s" + SUB_DASHBOARD_MENU_POSTFIX;
  public final static String DASHBOARD_PAGE_URL =
      "/ch.ivy.addon.portal.generic.dashboard.PortalDashboard/PortalDashboard.xhtml";
  public final static String DASHBOARD_MENU_JS_CLASS = "js-dashboard-group";
  public final static String HIGHLIGHT_DASHBOARD_ITEM_METHOD_PATTERN = "highlightDashboardItem('%s')";
  public final static String DEFAULT_TASK_LIST_DASHBOARD = "default-task-list-dashboard";
  public final static String DEFAULT_CASE_LIST_DASHBOARD = "default-case-list-dashboard";

  public static List<Dashboard> getVisibleDashboards(String dashboardJson) {
    List<Dashboard> dashboards = jsonToDashboards(dashboardJson);
    dashboards.removeIf(dashboard -> !isVisiblePublicDashboard(dashboard));
    return dashboards;
  }

  private static boolean isVisiblePublicDashboard(Dashboard dashboard) {
    if (isDefaultTaskListDashboard(dashboard) || isDefaultCaseListDashboard(dashboard)) {
      return canSessionUserAccessDashboard(dashboard);
    }
    List<String> permissions = dashboard.getPermissions();
    return permissions == null || permissions.stream().anyMatch(DashboardUtils::isSessionUserHasPermission);
  }

  private static boolean isSessionUserHasPermission(String permission) {
    return Strings.CS.startsWith(permission, "#") ? Strings.CS.equals(currentUser().getMemberName(), permission)
        : PermissionUtils.doesSessionUserHaveRole(permission);
  }

  /**
   * Determines whether the session user has access to the specified dashboard.
   * 
   * @param dashboard the {@link Dashboard} instance to check access for
   * @return {@code true} if the session user can access the dashboard.
   */
  public static boolean canSessionUserAccessDashboard(Dashboard dashboard) {
    if ((isDefaultTaskListDashboard(dashboard) && !PermissionUtils.checkAccessFullTaskListPermission())
        || (isDefaultCaseListDashboard(dashboard) && !PermissionUtils.checkAccessFullCaseListPermission())) {
      return false;
    }
    if (Optional.ofNullable(dashboard).map(Dashboard::getPermissions)
        .orElse(new ArrayList<>()).isEmpty()) {
      return false;
    }
    if (dashboard.getPermissions().contains(ISecurityConstants.TOP_LEVEL_ROLE_NAME)) {
      return true;
    }

    for (String permission : dashboard.getPermissions()) {
      if (isSessionUserHasPermission(permission)) {
        return true;
      }
    }
    return false;
  }

  public static List<Dashboard> jsonToDashboards(String dashboardJSON) {
    if (StringUtils.isBlank(dashboardJSON)) {
      return new ArrayList<>();
    }

    List<Dashboard> mappingDashboards = convertDashboardsToLatestVersion(dashboardJSON);
    mappingDashboards.forEach(dashboard -> initDefaultPermission());
    return mappingDashboards;
  }

  public static Dashboard jsonToDashboard(String dashboardJson) {
    if (StringUtils.isBlank(dashboardJson)) {
      return null;
    }

    ObjectMapper objectMapper = new ObjectMapper();
    Dashboard dashboard = null;

    try {
      dashboard = objectMapper.readValue(dashboardJson, Dashboard.class);
      initDefaultPermission();
    } catch (IOException e) {
      Ivy.log().error("Failed to read dashboard from JSON {0}", e, dashboardJson);
    }

    return dashboard;
  }

  private static Consumer<Dashboard> initDefaultPermission() {
    return dashboard -> {
      if (CollectionUtils.isEmpty(dashboard.getPermissions())) {
        ArrayList<String> defaultPermissions = new ArrayList<>();
        defaultPermissions.add(ISecurityConstants.TOP_LEVEL_ROLE_NAME);
        dashboard.setPermissions(defaultPermissions);
      }
    };
  }

  private static IUser currentUser() {
    return Ivy.session().getSessionUser();
  }

  public static List<Dashboard> getAllVisibleDashboardsOfSessionUser() {
    List<Dashboard> collectedDashboards = new ArrayList<>();
    String dashboardInUserProperty = readDashboardBySessionUser();
    try {
      // Supply built-in defaults before checking visibility, not to replace a restricted dashboard.
      collectedDashboards.addAll(getPublicDashboards().stream().filter(DashboardUtils::isVisiblePublicDashboard).toList());
      collectedDashboards.addAll(jsonToDashboards(dashboardInUserProperty));
    } catch (PortalException e) {
      // If errors like parsing JSON errors, ignore them
      Ivy.log().error(e);
    }
    return collectedDashboards;
  }

  public static List<Dashboard> getVisiblePublicDashboards() {
    String dashboardJson = Ivy.var().get(PortalVariable.DASHBOARD.key);
    List<Dashboard> visibleDashboards = getVisibleDashboards(dashboardJson);
    setDashboardAsPublic(visibleDashboards);
    return visibleDashboards;
  }

  public static List<Dashboard> getPublicDashboards() {
    String dashboardJson = Ivy.var().get(PortalVariable.DASHBOARD.key);
    List<Dashboard> visibleDashboards = jsonToDashboards(dashboardJson);
    addDefaultTaskCaseListDashboardsIfMissing(visibleDashboards);
    setDashboardAsPublic(visibleDashboards);
    return visibleDashboards;
  }

  public static void addDefaultTaskCaseListDashboardsIfMissing(List<Dashboard> dashboards) {
    if (!hasDashboardWithId(dashboards, DEFAULT_CASE_LIST_DASHBOARD)) {
      dashboards.add(0, DefaultDashboardUtils.getDefaultCaseListDashboard());
    }
    if (!hasDashboardWithId(dashboards, DEFAULT_TASK_LIST_DASHBOARD)) {
      dashboards.add(0, DefaultDashboardUtils.getDefaultTaskListDashboard());
    }
  }

  private static boolean hasDashboardWithId(List<Dashboard> dashboards, String id) {
    return dashboards.stream().map(Dashboard::getId).anyMatch(dashboardId -> id.equals(dashboardId));
  }

  public static List<DashboardTemplate> getDashboardTemplates() {
    String dashboardTemplatesJson = Ivy.var().get(PortalVariable.DASHBOARD_TEMPLATES.key);
    return convertDashboardTemplatesToLatestVersion(dashboardTemplatesJson);
  }

  public static void setDashboardAsPublic(List<Dashboard> visibleDashboards) {
    visibleDashboards.forEach(dashboard -> dashboard.setIsPublic(true));
  }

  public static List<DashboardOrder> getDashboardOrdersOfSessionUser() {
    var dashboardOrderJson = currentUser().getProperty(PortalVariable.DASHBOARD_ORDER.key);
    return BusinessEntityConverter.jsonValueToEntities(dashboardOrderJson, DashboardOrder.class);
  }

  public static Map<String, Dashboard> createMapIdToDashboard(List<Dashboard> dashboards) {
    Map<String, Dashboard> idToDashboard = new LinkedHashMap<>();
    dashboards.forEach(dashboard -> idToDashboard.put(dashboard.getId(), dashboard));
    return idToDashboard;
  }

  public static String generateId() {
    return UUID.randomUUID().toString().replace("-", "");
  }

  private static String readDashboardBySessionUser() {
    if (Ivy.session().isSessionUserUnknown()) {
      return "";
    }
    return currentUser().getProperty(PortalVariable.DASHBOARD.key);
  }

  public static List<Dashboard> collectDashboards() {
    List<Dashboard> visibleDashboards = getAllVisibleDashboardsOfSessionUser();
    List<DashboardOrder> dashboardOrders = getDashboardOrdersOfSessionUser();
    Map<String, Dashboard> idToDashboard = createMapIdToDashboard(visibleDashboards);
    List<Dashboard> collectedDashboards = new ArrayList<>();
    for (DashboardOrder dashboardOrder : dashboardOrders) {
      if (dashboardOrder.getDashboardId() == null) {
        continue;
      }
      Dashboard currentDashboard = idToDashboard.remove(dashboardOrder.getDashboardId());
      if (dashboardOrder.isVisible() && currentDashboard != null) {
        collectedDashboards.add(currentDashboard);
      }
    }
    collectedDashboards.addAll(idToDashboard.values());
    return collectedDashboards;
  }

  public static List<Dashboard> collectMainDashboards() {
    List<Dashboard> collectedDashboards =
        new ArrayList<>(getPublicDashboards().stream().filter(dashboard -> dashboard.getIsTopMenu()).toList());
    return collectedDashboards;
  }


  public static void highlightDashboardMenuItem(String selectedDashboardId) {
    PrimeFaces.current().executeScript(String.format(HIGHLIGHT_DASHBOARD_ITEM_METHOD_PATTERN, selectedDashboardId));
  }

  public static void updateSelectedDashboardToSession(String selectedMenuItemId) {
    if (selectedMenuItemId != null && (selectedMenuItemId.contains(PARENT_DASHBOARD_MENU_POSTFIX)
        || selectedMenuItemId.contains(SUB_DASHBOARD_MENU_POSTFIX)
        || selectedMenuItemId.contains(MAIN_DASHBOARD_MENU_POSTFIX))) {

      String[] menuIds = selectedMenuItemId.split(":");

      String[] dashboardIds = menuIds[menuIds.length - 1].split(DASHBOARD_MENU_PREFIX);

      String dashboardId = dashboardIds[dashboardIds.length - 1].replace(PARENT_DASHBOARD_MENU_POSTFIX, "")
          .replace(SUB_DASHBOARD_MENU_POSTFIX, "").replace(MAIN_DASHBOARD_MENU_POSTFIX, "");

      DashboardUtils.storeDashboardInSession(dashboardId);
    }
  }


  public static List<Dashboard> convertDashboardsToLatestVersion(String json) {
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonDashboardMigrator migrator = new JsonDashboardMigrator(mapper.readTree(json));
      return BusinessEntityConverter.convertJsonNodeToList(migrator.migrate(), Dashboard.class);
    } catch (JsonProcessingException ex) {
      Ivy.log().error("Failed to read dashboard from JSON {0}", ex, json);
    }
    return null;
  }

  public static List<Dashboard> convertDashboardsFromUploadFileToLatestVersion(InputStream inputStream)
      throws IOException {
    try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
      ObjectMapper mapper = new ObjectMapper();
      JsonDashboardMigrator migrator = new JsonDashboardMigrator(mapper.readTree(reader));
      return BusinessEntityConverter.convertJsonNodeToList(migrator.migrate(), Dashboard.class);
    } catch (JsonProcessingException e) {
      Ivy.log().error("Failed to read dashboard from JSON {0}", e);
    }
    return null;
  }

  public static Dashboard convertDashboardToLatestVersion(InputStream inputStream) throws IOException {
    try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
      ObjectMapper mapper = new ObjectMapper();
      JsonDashboardMigrator migrator = new JsonDashboardMigrator(mapper.readTree(reader));
      return BusinessEntityConverter.convertJsonNodeToEntity(migrator.migrate(), Dashboard.class);
    } catch (JsonProcessingException ex) {
      Ivy.log().error("Failed to read dashboard from JSON {0}", ex);
    }
    return null;
  }

  public static boolean hasOversizedWidgetImage(Dashboard dashboard) {
    if (dashboard == null || CollectionUtils.isEmpty(dashboard.getWidgets())) {
      return false;
    }
    for (DashboardWidget widget : dashboard.getWidgets()) {
      if (widget instanceof WelcomeDashboardWidget welcomeWidget) {
        if (UploadDocumentUtils.isBase64ImageSizeExceeded(welcomeWidget.getImageContent())
            || UploadDocumentUtils.isBase64ImageSizeExceeded(welcomeWidget.getImageContentDarkMode())) {
          return true;
        }
      }
    }
    return false;
  }

  private static List<DashboardTemplate> convertDashboardTemplatesToLatestVersion(String json) {
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonDashboardTemplateMigrator migrator = new JsonDashboardTemplateMigrator(mapper.readTree(json));
      return BusinessEntityConverter.convertJsonNodeToList(migrator.migrate(), DashboardTemplate.class);
    } catch (JsonProcessingException ex) {
      Ivy.log().error("Failed to read dashboard template from JSON {0}", ex, json);
    }
    return null;
  }

  public static void storeDashboardInSession(String id) {
    storeDashboardInSession(id, isMainDashboard(id, true));
  }

  public static void storeDashboardInSession(String id, boolean isMainDashboard) {
    Ivy.session().setAttribute(SessionAttribute.SELECTED_DASHBOARD_ID.toString(), id);
    if (!isMainDashboard) {
      Ivy.session().setAttribute(SessionAttribute.SELECTED_SUB_DASHBOARD_ID.toString(), id);
    }
  }

  public static List<Dashboard> getDashboardsWithoutMenuItem() {
    var dashboards = collectDashboards();
    return dashboards.stream().filter(dashboard -> !dashboard.getIsTopMenu()).toList();
  }

  public static String getSelectedMainDashboardIdFromSession() {
    return (String) Ivy.session().getAttribute(SessionAttribute.SELECTED_DASHBOARD_ID.toString());
  }

  private static PortalDashboardItemWrapper getPortalDashboardItemWrapper() {
    String sessionUserId = UserUtils.getSessionIdentifierAttribteWithInitIfEmpty();
    return (PortalDashboardItemWrapper) IvyCacheService.getInstance()
        .getSessionCacheValue(IvyCacheIdentifier.PORTAL_DASHBOARDS, sessionUserId).orElse(null);
  }

  public static List<Dashboard> getSessionDashboards() {
    List<Dashboard> cached = Optional.ofNullable(getPortalDashboardItemWrapper())
        .map(PortalDashboardItemWrapper::dashboards).orElse(null);
    return CollectionUtils.isNotEmpty(cached) ? cached : collectDashboards();
  }

  public static boolean isMainDashboard(String dashboardId, boolean defaultValue) {
    if (StringUtils.isEmpty(dashboardId)) {
      return false;
    }
    boolean isMainDashboard = Optional.ofNullable(getPortalDashboardItemWrapper())
        .map(wrapper -> wrapper.dashboards()).orElse(new ArrayList<>()).stream()
        .filter(dashboard -> dashboardId.equals(dashboard.getId())).map(dashboard -> dashboard.getIsTopMenu())
        .findFirst().orElse(defaultValue);
    return isMainDashboard;
  }


  /**
   * Uses this method before saving a dashboard to simplify generated json from the dashboard
   * @param dashboards 
   */
  public static void updatePropertiesToNullIfCurrentValueIsDefaultValue(List<Dashboard> dashboards) {
    if (CollectionUtils.isEmpty(dashboards)) {
      return;
    }
    
    dashboards.parallelStream()
        .filter(Objects::nonNull)
        .forEach(dashboard -> {
          if (Boolean.FALSE.equals(dashboard.getIsTopMenu())) {
            dashboard.setIsTopMenu(null);
          }
          
          if (CollectionUtils.isNotEmpty(dashboard.getWidgets())) {
            updatePropertiesForWidgets(dashboard.getWidgets());
          }
        });
  }
  
  private static void updatePropertiesForWidgets(List<DashboardWidget> widgetList) {
    widgetList.stream()
        .map(DashboardUtils::getColumnsFromWidget)
        .filter(CollectionUtils::isNotEmpty)
        .flatMap(List::stream)
        .forEach(column -> column.setHeaders(new ArrayList<>()));
  }
  
  private static List<ColumnModel> getColumnsFromWidget(DashboardWidget widget) {
    if (widget == null || widget.getType() == null) {
      return List.of();
    }
    
    return switch (widget.getType()) {
      case TASK -> {
        TaskDashboardWidget taskWidget = (TaskDashboardWidget) widget;
        yield taskWidget.getColumns().stream()
            .filter(Objects::nonNull)
            .filter(item -> isCustomField(item.getType()))
            .map(ColumnModel.class::cast)
            .toList();
      }
      case CASE -> {
        CaseDashboardWidget caseWidget = (CaseDashboardWidget) widget;
        yield caseWidget.getColumns().stream()
            .filter(Objects::nonNull)
            .filter(item -> isCustomField(item.getType()))
            .map(ColumnModel.class::cast)
            .toList();
      }
      default -> List.of();
    };
  }
  
  private static boolean isCustomField(DashboardColumnType type) {
    if (type == null) {
      return false;
    }
    return switch (type) {
      case CUSTOM, CUSTOM_CASE, CUSTOM_BUSINESS_CASE -> true;
      default -> false;
    };
  }

  public static boolean isDefaultTaskListDashboard(Dashboard dashboard) {
    return Optional.ofNullable(dashboard).map(Dashboard::getId)
        .orElseGet(() -> "").contentEquals(DEFAULT_TASK_LIST_DASHBOARD);
  }

  public static boolean isDefaultCaseListDashboard(Dashboard dashboard) {
    return Optional.ofNullable(dashboard).map(Dashboard::getId)
        .orElseGet(() -> "").contentEquals(DEFAULT_CASE_LIST_DASHBOARD);
  }

  public static String buildDashboardLink(Dashboard dashboard) {
    return UrlUtils.getServerUrl() + PortalNavigator.getDashboardPageUrl(dashboard.getId());
  }
}
