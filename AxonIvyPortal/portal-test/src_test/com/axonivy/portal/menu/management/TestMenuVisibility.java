package com.axonivy.portal.menu.management;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.axonivy.portal.bean.menu.MenuManagementBean;
import com.axonivy.portal.dto.menu.ExternalLinkMenuItemDefinition;
import com.axonivy.portal.dto.menu.MenuOrderEntry;
import com.axonivy.portal.dto.menu.PortalMenuItemDefinition;
import com.axonivy.portal.dto.menu.StandardMenuItemDefinition;
import com.axonivy.portal.dto.menu.StaticPageMenuItemDefinition;
import com.axonivy.portal.enums.StandardMenuItemDefinitionType;
import com.axonivy.portal.menu.management.enums.MenuSource;
import com.axonivy.portal.service.CustomSubMenuItemService;
import com.axonivy.portal.service.MenuOrderService;

import ch.ivy.addon.portalkit.enums.PortalVariable;
import ch.ivyteam.ivy.environment.AppFixture;
import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.environment.IvyTest;

@IvyTest
class TestMenuVisibility {

  @AfterEach
  void tearDown() {
    Ivy.var().set(PortalVariable.MENU_ORDER.key, "");
  }

  @Test
  void reorderHiddenMenu_savesNewOrderAndKeepsItHidden() {
    PortalMenuItemDefinition dashboard = standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD);
    dashboard.setVisible(false);
    TestMenuBean bean = new TestMenuBean();
    bean.setMenuDefinitions(List.of(
        standard(StandardMenuItemDefinitionType.PROCESS, MenuSource.STANDARD), dashboard));

    bean.onRowReorder(null);

    List<MenuOrderEntry> saved = MenuOrderService.getInstance().findAll();
    assertThat(saved).extracting(MenuOrderEntry::getId).containsExactly("PROCESS", "DASHBOARD");
    assertThat(saved).extracting(MenuOrderEntry::isVisible).containsExactly(true, false);
  }

  @Test
  void persistManifest_newlyDiscoveredEntry_defaultsToVisible() {
    PortalMenuItemDefinition discovered = standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD);

    MenuLoader.persistManifest(List.of(discovered));

    assertThat(MenuOrderService.getInstance().findAll()).extracting(MenuOrderEntry::isVisible).containsExactly(true);
  }

  @Test
  void canToggleMenuVisibility_everyRowWithIdentity() {
    MenuManagementBean bean = new MenuManagementBean();

    assertThat(bean.canToggleMenuVisibility(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD)))
        .isTrue();
    assertThat(bean.canToggleMenuVisibility(standard(StandardMenuItemDefinitionType.PROCESS, MenuSource.STANDARD)))
        .isTrue();
    assertThat(bean.canToggleMenuVisibility(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.CALLABLE)))
        .isTrue();
    assertThat(bean.canToggleMenuVisibility(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.CUSTOM_MENU_CONFIGURATION)))
        .isTrue();
  }

  @Test
  void lastVisibleMenu_ignoresExternalLinksAndHiddenRows() {
    TestMenuBean bean = new TestMenuBean();
    PortalMenuItemDefinition dashboard = standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD);
    PortalMenuItemDefinition process = standard(StandardMenuItemDefinitionType.PROCESS, MenuSource.STANDARD);
    var link = new ExternalLinkMenuItemDefinition();
    bean.setMenuDefinitions(List.of(dashboard, process, link));
    assertThat(bean.isLastVisibleMenu(dashboard)).isFalse();

    process.setVisible(false);
    bean.setMenuDefinitions(List.of(dashboard, process, link));
    assertThat(bean.isLastVisibleMenu(dashboard)).isTrue();
    assertThat(bean.isLastVisibleMenu(process)).isFalse();
    assertThat(bean.isLastVisibleMenu(link)).isFalse();
  }

  @Test
  void hideLastVisibleNonExternalMenu_reloadsStateAndLeavesManifestUnchanged() {
    MenuOrderService.getInstance().save(List.of(
        new MenuOrderEntry("DASHBOARD", MenuSource.STANDARD, true),
        new MenuOrderEntry("PROCESS", MenuSource.STANDARD, false),
        new MenuOrderEntry("link", MenuSource.CUSTOM_MENU_CONFIGURATION)));
    TestMenuBean bean = new TestMenuBean();
    bean.setMenuDefinitions(List.of(
        standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD),
        standard(StandardMenuItemDefinitionType.PROCESS, MenuSource.STANDARD)));

    bean.disableMenu(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD));

    assertThat(bean.lastVisibleMenuWarningShown).isTrue();
    assertThat(bean.isSidebarSettingsSaved()).isFalse();
    assertThat(MenuOrderService.getInstance().findAll()).extracting(MenuOrderEntry::isVisible)
        .containsExactly(true, false, true);
  }

  @Test
  void deleteLastVisibleNonExternalMenu_isBlockedButExternalLinkCanBeDeleted(AppFixture fixture) {
    fixture.loginUser("demo");
    var page = new StaticPageMenuItemDefinition();
    page.setDisplayTitle("IvyTest-LastVisiblePage");
    page.setUrl("test-pages/last-visible");
    page.setSource(MenuSource.CUSTOM_MENU_CONFIGURATION);
    var link = new ExternalLinkMenuItemDefinition();
    link.setDisplayTitle("IvyTest-LastVisibleLink");
    link.setUrl("https://example.com");
    link.setSource(MenuSource.CUSTOM_MENU_CONFIGURATION);
    MenuCreationHandler.createMenu(page);
    try {
      MenuCreationHandler.createMenu(link);
      var menus = MenuLoader.loadMenuDefinitions();
      menus.forEach(menu -> menu.setVisible(page.getId().equals(menu.getId()) || link.getId().equals(menu.getId())));
      MenuLoader.persistManifest(menus);

      TestMenuBean bean = new TestMenuBean() {
        @Override
        public void loadMenus() {
          setMenuDefinitions(MenuLoader.loadMenuDefinitions());
        }
      };
      bean.setSelectedMenuDefinition(page);
      bean.removeMenu();

      assertThat(bean.lastVisibleMenuWarningShown).isTrue();
      assertThat(CustomSubMenuItemService.loadFromConfiguration())
          .anyMatch(item -> page.getId().equals(item.getId()));

      bean.setSelectedMenuDefinition(link);
      bean.removeMenu();

      assertThat(CustomSubMenuItemService.loadFromConfiguration())
          .noneMatch(item -> link.getId().equals(item.getId()));
      assertThat(MenuOrderService.getInstance().findAll()).extracting(MenuOrderEntry::getId)
          .contains(page.getId()).doesNotContain(link.getId());
    } finally {
      MenuRemovalHandler.removeMenu(page);
      MenuRemovalHandler.removeMenu(link);
    }
  }

  @Test
  void hideOnlyVisibleExternalLink_isAllowed() {
    var link = new ExternalLinkMenuItemDefinition();
    link.setId("link");
    link.setSource(MenuSource.CUSTOM_MENU_CONFIGURATION);
    MenuOrderService.getInstance().save(List.of(
        new MenuOrderEntry("DASHBOARD", MenuSource.STANDARD, false),
        new MenuOrderEntry(link.getId(), link.getSource())));

    TestMenuBean bean = new TestMenuBean();
    bean.disableMenu(link);

    assertThat(MenuOrderService.getInstance().findAll()).extracting(MenuOrderEntry::isVisible)
        .containsExactly(false, false);
  }

  @Test
  void showAnotherMenu_allowsHidingOriginal_andRepeatedHide() {
    MenuOrderService.getInstance().save(List.of(
        new MenuOrderEntry("DASHBOARD", MenuSource.STANDARD, true),
        new MenuOrderEntry("PROCESS", MenuSource.STANDARD, false)));
    TestMenuBean bean = new TestMenuBean();
    bean.enableMenu(standard(StandardMenuItemDefinitionType.PROCESS, MenuSource.STANDARD));
    bean.disableMenu(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD));
    bean.disableMenu(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD));

    assertThat(bean.lastVisibleMenuWarningShown).isFalse();
    List<MenuOrderEntry> saved = MenuOrderService.getInstance().findAll();
    assertThat(saved).extracting(MenuOrderEntry::getId).containsExactly("DASHBOARD", "PROCESS");
    assertThat(saved).extracting(MenuOrderEntry::isVisible).containsExactly(false, true);
  }

  @Test
  void allHiddenConfiguration_canShowMenu() {
    MenuOrderService.getInstance().save(List.of(
        new MenuOrderEntry("DASHBOARD", MenuSource.STANDARD, false),
        new MenuOrderEntry("PROCESS", MenuSource.STANDARD, false)));
    TestMenuBean bean = new TestMenuBean();

    bean.enableMenu(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.STANDARD));

    assertThat(bean.isSidebarSettingsSaved()).isTrue();
    assertThat(MenuOrderService.getInstance().findAll()).extracting(MenuOrderEntry::isVisible)
        .containsExactly(true, false);
  }

  @Test
  void hideMenu_matchesSourceWhenTwoRowsShareAnId() {
    MenuOrderService.getInstance().save(List.of(
        new MenuOrderEntry("DASHBOARD", MenuSource.STANDARD),
        new MenuOrderEntry("DASHBOARD", MenuSource.CALLABLE)));
    TestMenuBean bean = new TestMenuBean();

    bean.disableMenu(standard(StandardMenuItemDefinitionType.DASHBOARD, MenuSource.CALLABLE));

    List<MenuOrderEntry> saved = MenuOrderService.getInstance().findAll();
    assertThat(saved).extracting(MenuOrderEntry::getSource).containsExactly(MenuSource.STANDARD, MenuSource.CALLABLE);
    assertThat(saved).extracting(MenuOrderEntry::isVisible).containsExactly(true, false);
  }

  private static class TestMenuBean extends MenuManagementBean {
    private boolean lastVisibleMenuWarningShown;

    @Override
    protected void verifySidebarManagementPermission() {
      // Isolate the guard from permission setup; production handlers retain authorization.
    }

    @Override
    protected void showLastVisibleMenuWarning() {
      lastVisibleMenuWarningShown = true;
    }

    @Override
    public void loadMenus() {
      setMenuDefinitions(MenuOrderService.getInstance().findAll().stream().map(entry -> {
        PortalMenuItemDefinition menu;
        if (entry.getSource() == MenuSource.CUSTOM_MENU_CONFIGURATION) {
          menu = new ExternalLinkMenuItemDefinition();
          menu.setId(entry.getId());
          menu.setSource(entry.getSource());
        } else {
          menu = standard(StandardMenuItemDefinitionType.valueOf(entry.getId()), entry.getSource());
        }
        menu.setVisible(entry.isVisible());
        return menu;
      }).toList());
    }
  }

  private static StandardMenuItemDefinition standard(StandardMenuItemDefinitionType type, MenuSource source) {
    StandardMenuItemDefinition definition = new StandardMenuItemDefinition(type);
    definition.setId(type.name());
    definition.setSource(source);
    return definition;
  }
}
