package com.axonivy.portal.bean.menu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.primefaces.PrimeFaces;
import org.primefaces.event.ReorderEvent;

import com.axonivy.portal.components.dto.SecurityMemberDTO;
import com.axonivy.portal.components.enums.MenuKind;
import com.axonivy.portal.components.util.FacesMessageUtils;
import com.axonivy.portal.dto.menu.CustomMenuItemDefinition;
import com.axonivy.portal.dto.menu.PortalMenuItemDefinition;
import com.axonivy.portal.enums.SidebarMode;
import com.axonivy.portal.menu.management.MenuLoader;
import com.axonivy.portal.menu.management.MenuRemovalHandler;
import com.axonivy.portal.menu.management.enums.MenuSource;

import ch.ivy.addon.portalkit.configuration.GlobalSetting;
import ch.ivy.addon.portalkit.enums.GlobalVariable;
import ch.ivy.addon.portalkit.service.GlobalSettingService;
import ch.ivy.addon.portalkit.service.GrowlMessageService;
import ch.ivy.addon.portalkit.service.exception.PortalException;
import ch.ivyteam.ivy.environment.Ivy;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named
@ViewScoped
public class MenuManagementBean extends AbstractMenuBean {

  private List<PortalMenuItemDefinition> menuDefinitions;
  private PortalMenuItemDefinition selectedMenuDefinition;
  private SidebarMode sidebarMode;
  private boolean sidebarSettingsSaved;
  private long visibleNonExternalMenuCount;

  @PostConstruct
  public void init() {
    String storedMode = GlobalSettingService.getInstance().findGlobalSettingValue(GlobalVariable.SIDEBAR_MODE);
    sidebarMode = parseSidebarMode(storedMode);
  }

  /**
   * Loads (or reloads) the menu items. Deferred from {@code @PostConstruct} so that merely
   * rendering the configuration page on another tab doesn't pay the full menu load; the
   * table getter lazy-loads on first access and tab entry triggers an explicit refresh.
   */
  public void loadMenus() {
    setMenuDefinitions(MenuLoader.loadMenuDefinitions());
    menuDefinitions.forEach(this::initDisplayPermissions);
  }

  private static SidebarMode parseSidebarMode(String storedMode) {
    if (StringUtils.isBlank(storedMode)) {
      return SidebarMode.HOVER;
    }
    try {
      return SidebarMode.valueOf(storedMode);
    } catch (IllegalArgumentException e) {
      return SidebarMode.HOVER;
    }
  }

  public void initDisplayPermissions(PortalMenuItemDefinition menu) {
    initMenuPermissionDtos(menu);

    if (CollectionUtils.isEmpty(menu.getPermissionDTOs())) {
      return;
    }

    List<SecurityMemberDTO> permissions = Optional.ofNullable(menu.getPermissionDTOs())
        .orElse(new ArrayList<>());
    String displayedPermission = StringUtils.EMPTY;

    if (CollectionUtils.isNotEmpty(permissions)) {
      Collection<SecurityMemberDTO> distinctPermissionDTOs = permissions.stream()
          .collect(Collectors.toMap(SecurityMemberDTO::getMemberName, p -> p, (a, _) -> a))
          .values();

      displayedPermission = distinctPermissionDTOs.stream().map(SecurityMemberDTO::getDisplayName)
          .collect(Collectors.joining(Ivy.cms().co("/Labels/Comma")));
    }

    menu.setDisplayedPermission(displayedPermission);
  }

  public void onRowReorder(ReorderEvent event) {
    // PrimeFaces dataTable auto-reorders the backing list before the listener fires when
    // the value is a plain List. We just need to refresh indices and persist — doing our
    // own remove/add here would double-shuffle and corrupt the order.
    if (menuDefinitions == null) {
      return;
    }
    verifySidebarManagementPermission();
    for (int i = 0; i < menuDefinitions.size(); i++) {
      menuDefinitions.get(i).setIndex(i);
    }
    MenuLoader.persistManifest(menuDefinitions);
  }

  public boolean hasAction(PortalMenuItemDefinition menuDefinition) {
    // Callable-sourced items are defined by their process and can be neither edited nor deleted.
    return !MenuKind.STANDARD.equals(menuDefinition.getType())
        && !MenuSource.CALLABLE.equals(menuDefinition.getSource());
  }

  public boolean canToggleMenuVisibility(PortalMenuItemDefinition menuDefinition) {
    return menuDefinition.getSource() != null && StringUtils.isNotBlank(menuDefinition.getId());
  }

  public boolean isLastVisibleMenu(PortalMenuItemDefinition menuDefinition) {
    getMenuDefinitions();
    return menuDefinition != null && isVisibleNonExternalMenu(menuDefinition) && visibleNonExternalMenuCount == 1;
  }

  private static boolean isVisibleNonExternalMenu(PortalMenuItemDefinition menu) {
    return menu.isVisible() && menu.getType() != MenuKind.EXTERNAL_LINK;
  }

  private PortalMenuItemDefinition findMenu(PortalMenuItemDefinition target) {
    return getMenuDefinitions().stream()
        .filter(menu -> menu.getSource() == target.getSource() && Strings.CS.equals(menu.getId(), target.getId()))
        .findFirst()
        .orElseThrow(() -> new PortalException("Menu entry is not in the Sidebar configuration"));
  }

  private boolean canRemoveVisibleMenu(PortalMenuItemDefinition menu) {
    if (isLastVisibleMenu(menu)) {
      showLastVisibleMenuWarning();
      return false;
    }
    return true;
  }

  public void disableMenu(PortalMenuItemDefinition menuDefinition) {
    setMenuVisibility(menuDefinition, false);
  }

  public void enableMenu(PortalMenuItemDefinition menuDefinition) {
    setMenuVisibility(menuDefinition, true);
  }

  private void setMenuVisibility(PortalMenuItemDefinition menuDefinition, boolean visible) {
    verifySidebarManagementPermission();
    if (!canToggleMenuVisibility(menuDefinition)) {
      throw new PortalException("Menu entry has no source or ID, so its sidebar visibility cannot be changed");
    }
    if (!visible) {
      loadMenus();
    }
    PortalMenuItemDefinition menu = findMenu(menuDefinition);
    if (!visible && !canRemoveVisibleMenu(menu)) {
      return;
    }
    boolean previousVisibility = menu.isVisible();
    menu.setVisible(visible);
    try {
      MenuLoader.persistManifest(menuDefinitions);
    } catch (RuntimeException e) {
      menu.setVisible(previousVisibility);
      throw e;
    }
    setMenuDefinitions(menuDefinitions);
    sidebarSettingsSaved = true;
  }

  protected void showLastVisibleMenuWarning() {
    FacesContext.getCurrentInstance().addMessage(GrowlMessageService.PORTAL_GLOBAL_GROWL_MESSAGE,
        FacesMessageUtils.sanitizedMessage(FacesMessage.SEVERITY_WARN,
            Ivy.cms().co("/Dialogs/com/axonivy/portal/page/MenuManagement/AtLeastOneMenuVisible"), null));
    PrimeFaces.current().ajax().update(GrowlMessageService.PORTAL_GLOBAL_GROWL);
  }

  public int getLastIndex() {
    List<PortalMenuItemDefinition> menus = getMenuDefinitions();
    return menus.isEmpty() ? 0 : menus.size() - 1;
  }

  public void removeMenu() {
    verifySidebarManagementPermission();
    loadMenus();
    PortalMenuItemDefinition menu = findMenu(getSelectedMenuDefinition());
    if (!canRemoveVisibleMenu(menu)) {
      return;
    }
    MenuRemovalHandler.removeMenu(menu);
    // The loader prunes the stale manifest entry in memory only, so re-persist here —
    // an explicit admin action — to keep the stored order converged.
    loadMenus();
    MenuLoader.persistManifest(menuDefinitions);
  }

  public List<PortalMenuItemDefinition> getMenuDefinitions() {
    if (menuDefinitions == null) {
      loadMenus();
    }
    return menuDefinitions;
  }

  public void setMenuDefinitions(List<PortalMenuItemDefinition> menuDefinitions) {
    this.menuDefinitions = menuDefinitions;
    visibleNonExternalMenuCount = menuDefinitions == null ? 0
        : menuDefinitions.stream().filter(MenuManagementBean::isVisibleNonExternalMenu).count();
  }

  public PortalMenuItemDefinition getSelectedMenuDefinition() {
    return selectedMenuDefinition;
  }

  public void setSelectedMenuDefinition(PortalMenuItemDefinition selectedMenuDefinition) {
    this.selectedMenuDefinition = selectedMenuDefinition;
  }

  public String getMenuLinksTo(PortalMenuItemDefinition menu) {
    if (menu == null) {
      return "-";
    }
    if (StringUtils.isNotBlank(menu.getUrl()) && !"#".equals(menu.getUrl())) {
      return menu.getUrl();
    }
    if (menu instanceof CustomMenuItemDefinition custom
        && StringUtils.isNotBlank(custom.getProcessStartPath())) {
      return custom.getProcessStartPath();
    }
    return "-";
  }

  public String getMenuSourceLabel(PortalMenuItemDefinition menu) {
    MenuSource source = Optional.ofNullable(menu).map(PortalMenuItemDefinition::getSource).orElse(null);
    if (source == null) {
      return "-";
    }
    return Ivy.cms().co("/Labels/Enums/MenuSource/" + source.name());
  }

  public MenuKind resolveMenuKind(PortalMenuItemDefinition menu) {
    if (menu == null) {
      return MenuKind.STANDARD;
    }
    if (MenuSource.THIRD_PARTY_APP_CONFIGURATION.equals(menu.getSource())) {
      return MenuKind.THIRD_PARTY;
    }
    return menu.getType();
  }

  public String getMenuTypeClass(PortalMenuItemDefinition menu) {
    return getMenuTypeClassByKind(resolveMenuKind(menu));
  }

  private String getMenuTypeClassByKind(MenuKind type) {
    if (type == null) {
      return "menu-type-standard";
    }
    return switch (type) {
      case STANDARD -> "menu-type-standard";
      case DASHBOARD -> "menu-type-dashboard";
      case MAIN_DASHBOARD -> "menu-type-main-dashboard";
      case PROCESS_LIST -> "menu-type-process";
      case PROCESS -> "menu-type-custom";
      case EXTERNAL_LINK -> "menu-type-external";
      case THIRD_PARTY -> "menu-type-third-party";
      case STATIC_PAGE -> "menu-type-static";
    };
  }

  public boolean isSidebarDisabled() {
    return SidebarMode.HIDDEN.equals(sidebarMode);
  }

  public void setSidebarDisabled(boolean disabled) {
    if (disabled) {
      sidebarMode = SidebarMode.HIDDEN;
    } else if (SidebarMode.HIDDEN.equals(sidebarMode)) {
      sidebarMode = SidebarMode.HOVER;
    }
  }

  public SidebarMode getSidebarMode() {
    return sidebarMode;
  }

  public void setSidebarMode(SidebarMode sidebarMode) {
    this.sidebarMode = sidebarMode;
  }

  public SidebarMode[] getSidebarBehaviourModes() {
    return new SidebarMode[] { SidebarMode.HOVER, SidebarMode.CLICK, SidebarMode.STICK };
  }

  public void saveSidebarMode() {
    verifySidebarManagementPermission();
    GlobalSetting setting = GlobalSettingService.getInstance()
        .findGlobalSettingByGlobalVariable(GlobalVariable.SIDEBAR_MODE);
    setting.setValue(sidebarMode != null ? sidebarMode.name() : SidebarMode.HOVER.name());
    GlobalSettingService.getInstance().save(setting);
    sidebarSettingsSaved = true;
  }

  public boolean isSidebarSettingsSaved() {
    return sidebarSettingsSaved;
  }

  public void setSidebarSettingsSaved(boolean sidebarSettingsSaved) {
    this.sidebarSettingsSaved = sidebarSettingsSaved;
  }
}
