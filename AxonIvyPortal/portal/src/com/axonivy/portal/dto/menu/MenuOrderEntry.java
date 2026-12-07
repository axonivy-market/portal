package com.axonivy.portal.dto.menu;

import java.io.Serializable;

import com.axonivy.portal.menu.management.enums.MenuSource;

/**
 * A single entry in the {@code Portal.Menu.Order} manifest: which item, from which source,
 * and whether it is shown in the sidebar. Ordering is positional (the index within
 * {@link MenuOrder#getMenus()}); the version lives on the {@link MenuOrder} wrapper.
 *
 * <p>Entries are visible by default. Hidden entries keep their position.
 */
public class MenuOrderEntry implements Serializable {

  private static final long serialVersionUID = 1L;

  private String id;
  private MenuSource source;
  private boolean visible = true;

  public MenuOrderEntry() {}

  public MenuOrderEntry(String id, MenuSource source) {
    this(id, source, true);
  }

  public MenuOrderEntry(String id, MenuSource source, boolean visible) {
    this.id = id;
    this.source = source;
    this.visible = visible;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public MenuSource getSource() {
    return source;
  }

  public void setSource(MenuSource source) {
    this.source = source;
  }

  public boolean isVisible() {
    return visible;
  }

  public void setVisible(boolean visible) {
    this.visible = visible;
  }
}
