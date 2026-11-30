.. _portal-configuration:

Portal Configuration
********************

.. important::
   **Access Requirements**: The :guilabel:`Portal Configuration` sidebar entry is visible to users with at least one of the following permissions: :ref:`🔑DashboardWriteOwn <DashboardWriteOwn>`, :ref:`🔑DashboardWritePublic <DashboardWritePublic>`, :ref:`🔑PortalSidebarConfiguration <PortalSidebarConfiguration>`, or :ref:`🔑PortalPackageManagement <PortalPackageManagement>`. Each tab within the page is independently gated by its own permission — see the table below.

Portal Configuration provides centralized management of your personal and organization-wide dashboards, as well as the sidebar navigation menu.
Access it through the :guilabel:`Portal Configuration` entry pinned to the bottom of the left sidebar navigation (see :ref:`axon-ivy-portal`).

|portal-configuration|

Overview
========

The Portal Configuration page has four tabs:

.. table::
   :widths: 20 40 40

   +-------------------------+---------------------------------------------------+--------------------------------------------+
   | Tab                     | Required Permission                               | Purpose                                    |
   +=========================+===================================================+============================================+
   | **Private Dashboards**  | :ref:`🔑DashboardWriteOwn                         | Manage your personal dashboards            |
   |                         | <DashboardWriteOwn>`                              | visible only to you                        |
   +-------------------------+---------------------------------------------------+--------------------------------------------+
   | **Public Dashboards**   | :ref:`🔑DashboardWritePublic                      | Manage shared dashboards visible           |
   |                         | <DashboardWritePublic>`                           | to users with specific permissions         |
   +-------------------------+---------------------------------------------------+--------------------------------------------+
   | **Sidebar**             | :ref:`🔑PortalSidebarConfiguration                | Configure sidebar menu items and           |
   |                         | <PortalSidebarConfiguration>`                     | sidebar behaviour                          |
   +-------------------------+---------------------------------------------------+--------------------------------------------+
   | **Package Management**  | :ref:`🔑PortalPackageManagement                   | Export or import Portal configuration      |
   |                         | <PortalPackageManagement>`                        | as a JSON package                          |
   +-------------------------+---------------------------------------------------+--------------------------------------------+

.. _dashboard-configuration:

Private dashboards configuration
================================

|private-dashboard-configuration|

The :guilabel:`Private dashboards` section shows your private dashboards in a table with the following columns:

- **Dashboard title**: The name of the dashboard
- **Description**: Optional description text
- **Actions**: Available operations for each dashboard
- **Reorder**: Reorder dashboards

**Available Actions:**

Click on |actions-menu-icon| to open the :guilabel:`Actions` menu with these options:

|private-dashboard-actions-menu|

- |settings-icon| **Settings**: Modify dashboard name and description
- |edit-icon| **Edit layout**: Configure dashboard widgets (see: :ref:`Dashboards <new-dashboard>`)
- |download-icon| **Export dashboard**: Download dashboard as JSON file (requires :ref:`🔑DashboardExportOwn <DashboardExportOwn>` permission)
- |trash-icon| **Delete**: Remove the private dashboard

.. _howto-add-private-dashboard:

HowTo: add private dashboard
----------------------------

#. Select :guilabel:`New private Dashboard` button

#. Select one of the available templates to add  (see :ref:`Available dashboard templates <private-available-dashboard-template>`).

#. The :guilabel:`Create new private dashboard` dialog is opened.

#. Enter the mandatory title and the optional description for the private dashboard.

#. Create your private dashboard by selecting :guilabel:`Create dashboard`.

#. Configure your private dashboard (see: :ref:`Dashboard <new-dashboard>`).

#. Back on the dashboards list, you see that a new private dashboard has been added.

|create-private-dashboard-dialog|

To set multi languages for the dashboard title, see at :ref:`portal-multi-language`:

.. _private-available-dashboard-template:

Available dashboard templates
-----------------------------

:guilabel:`Default Template`, :guilabel:`Two Task list dashboard` template, :guilabel:`Accessibility dashboard` template, :guilabel:`Full Task list dashboard` template and :guilabel:`Full Case list dashboard` template. Please see the image below for more details.

|dashboard-templates|

.. hint::
   The list of private dashboards shows only the private dashboards that have been created by you.

HowTo: import private dashboards
--------------------------------

.. note::
   Requires :ref:`🔑DashboardImportOwn <DashboardImportOwn>` permission.

#. Select :guilabel:`Add new Dashboard` button.

#. Select |import-icon| Import.

#. The :guilabel:`Import Private Dashboard` dialog is opened.

#. Drag and drop, or click on the :guilabel:`Upload one here` link to select the JSON file containing the dashboard you want to import.

#. Edit the mandatory title and the optional description for the private dashboard.

#. Import the dashboard by selecting :guilabel:`Create Dashboard` button.

#. Configuration your private dashboard (see: :ref:`Dashboard <new-dashboard>`).

#. Back on the dashboard list, you see that a new private dashboard has been added.

|import-private-dashboard-dialog|


HowTo: edit private dashboards
------------------------------

Select :guilabel:`Settings` in the :guilabel:`Actions` menu to open the :guilabel:`Edit dashboard` dialog:

- **Dashboard icon**: Select an icon to represent the dashboard
- **Dashboard title**: Enter the mandatory title. To provide translations, use the multi-language input (see :ref:`portal-multi-language`)
- **Description**: Enter an optional description

Click :guilabel:`Save` to apply your changes.

|edit-private-dashboards|

.. _howto-reorder-your-dashboards:

HowTo: reorder private dashboards
---------------------------------

You can rearrange dashboards by dragging and dropping |reorder-dashboard-icon| icon.

|reorder-your-dashboards|

.. note::
   - Once created, your personal sort order is retained.
   - Once you have created a personal sort order, you can rearrange the order, but you cannot delete your personal sort order.

.. hint::
   If you create new dashboards, they are automatically added to the end of your personal sort order.

.. _public-dashboard-configuration:

Public dashboards configuration
================================

The tab :guilabel:`Public dashboards` allows you to add, edit, and reorder public dashboards.
Public dashboards are organized into three sections based on their **Display Type** setting:

- **Sidebar** — dashboards appear as top-level items in the sidebar
- **Submenu** — dashboards are grouped under the Dashboard icon in the sidebar
- **Hidden** — dashboards are not shown in the sidebar

Each section displays a table with the following columns:

- **Dashboard title**: The name of the dashboard
- **Dashboard permissions**: Roles/permissions that can access the dashboard
- **Dashboard description**: Optional description text
- **Actions**:

      Click on |actions-menu-icon| button to open the :guilabel:`Actions` menu with these options:

      |public-dashboard-actions-menu|

      - |settings-icon| **Settings**: Modify dashboard name, permissions, description, and Display Type
      - |edit-icon| **Edit layout**: Configure dashboard widgets (see: :ref:`Dashboards <new-dashboard>`)
      - |download-icon| **Export dashboard**: Download dashboard as JSON file (requires :ref:`🔑DashboardExportPublic <DashboardExportPublic>` permission)
      - |share-icon| **Share**: Generate a shareable link to the dashboard (requires :ref:`🔑ShareDashboardLink <ShareDashboardLink>` permission)
      - |trash-icon| **Delete**: Remove the public dashboard

- **Reorder**: Drag handle |reorder-dashboard-icon| to reorder dashboards within the **Submenu** section

|public-dashboard-configuration|

.. _howto-add-public-dashboard:

HowTo: add public dashboard
---------------------------

#. Select :guilabel:`New dashboard` button.

#. Select one of the available templates to add  (see :ref:`Available dashboard templates <public-available-dashboard-template>`).

#. The :guilabel:`Create new public dashboard` dialog is opened.

#. Enter the mandatory title, permissions to see the public dashboard and the optional description for the public dashboard.
   Select a **Display Type** to control where the dashboard appears in the sidebar:

   - **Sidebar** — the dashboard appears as a top-level item in the sidebar
   - **Submenu** — the dashboard is grouped under the Dashboard icon in the sidebar
   - **Hidden** — the dashboard is not shown in the sidebar

#. Create the public dashboard by selecting Create dashboard.

#. Configuration public dashboard (see: :ref:`Dashboard <new-dashboard>`).

#. Go back to the dashboards list to see that a new public dashboard has been added.

|create-public-dashboard-dialog|

To set multi languages for the dashboard title, see at :ref:`portal-multi-language`:

.. _public-available-dashboard-template:

Available dashboard templates 
-----------------------------

:guilabel:`Default Template`, :guilabel:`Two Task list dashboard` template, :guilabel:`Accessibility dashboard` template, :guilabel:`Full Task list dashboard` template and :guilabel:`Full Case list dashboard` template. Please see the image below for more details.

|dashboard-templates|

.. hint::
   Depending on dashboard roles, you might see other public dashboards in the dashboards list.
    
.. _howto-import-your-public-dashboards:

HowTo: import public dashboard
------------------------------

.. note::
   Requires :ref:`🔑DashboardImportPublic <DashboardImportPublic>` permission.

#. Select :guilabel:`New dashboard` button.

#. Select |import-icon| Import.

#. The :guilabel:`Import Public Dashboard` dialog is opened.

#. Drag and drop, or click on the :guilabel:`Upload one here` link to select the JSON file containing the dashboard you want to import.

#. Edit the mandatory title, permissions to see the public dashboard and the optional description for the public dashboard.
   Select a **Display Type** to control where the dashboard appears in the sidebar:

   - **Submenu** — the dashboard is grouped under the Dashboard icon in the sidebar
   - **Sidebar** — the dashboard appears as a top-level item in the sidebar navigation
   - **Hidden** — the dashboard is not shown in the sidebar

#. Import the dashboard by selecting :guilabel:`Create Dashboard` button.

#. Configuration public dashboard (see: :ref:`Dashboard <new-dashboard>`).

#. Go back to the dashboard list to see that a new public dashboard has been added.

|import-public-dashboard-dialog|

HowTo: edit public dashboards
-----------------------------

|edit-public-dashboards|

Select :guilabel:`Settings` in the :guilabel:`Actions` menu to open an edit dashboard dialog, modify the dashboard icon, title, permissions, description, and display type.

.. note::
   To move a dashboard between sections, open the Edit dialog and change the **Display Type** field.

.. hint::
   When exporting a dashboard that references other dashboards, you will be prompted to include the referenced dashboards in the export.

HowTo: share public dashboards
--------------------------------

.. note::
   Requires :ref:`🔑ShareDashboardLink <ShareDashboardLink>` permission.

To generate a public dashboard link, simply click on the |share-icon| Share in the :guilabel:`Actions` menu of the dashboard.

|share-public-dashboards|

.. tip::
   To share the dashboard without the menu frame, add the parameter ``openWithoutMenu=true`` to the URL. However, please be aware that this option is only for embedding purposes.

HowTo: reorder public dashboards
--------------------------------

You can rearrange dashboards within the **Submenu** section by dragging and dropping |reorder-dashboard-icon| icon.

.. note::
   Drag-and-drop reordering is only available within the **Submenu** section.

Sidebar configuration
=====================

.. important::
   **Access Requirements**: The :guilabel:`Sidebar` tab is only accessible to users with the :ref:`🔑PortalSidebarConfiguration <PortalSidebarConfiguration>` permission.

The tab :guilabel:`Sidebar` allows portal administrators to manage the sidebar menu items and configure sidebar behaviour for all users.

|sidebar-navigation-configuration|

Sidebar Settings
----------------

The **Sidebar Settings** card provides controls that affect the sidebar behaviour for all users.

|sidebar-settings-panel|

.. table::
   :widths: 25 75

   +---------------------------+--------------------------------------------------------------+
   | Setting                   | Description                                                  |
   +===========================+==============================================================+
   | **Disable Sidebar**       | When enabled, hides the entire sidebar for all users.        |
   +---------------------------+--------------------------------------------------------------+
   | **Sidebar Behaviour**     | Controls how the sidebar opens. Only visible when the        |
   |                           | sidebar is not disabled. Options:                            |
   |                           |                                                              |
   |                           | - **Hover** — sidebar opens on mouse-over                    |
   |                           | - **Click** — sidebar requires a click to open               |
   |                           | - **Stick** — sidebar is always visible (pinned)             |
   +---------------------------+--------------------------------------------------------------+

.. note::
   When either Sidebar Setting is changed, the page automatically reloads to apply the change.

Menu Items
----------

The menu items table displays all sidebar navigation entries with the following columns:

- **Label**: The display title of the menu item
- **Links To**: The URL or dashboard the item links to
- **Permissions**: The permissions set for each item. Not all item types have permissions. This depends on the item's **Type**, items without permissions show ``-``
- **Type**: The kind of item (Standard, External Link, Main Dashboard, Static Page, etc.)
- **Source**: Where the item was created (Built-in, Dashboard configuration, Callable process, Configuration, etc.)
- **Status**: Shows **Visible** or **Hidden** for every row, based on the entry's sidebar visibility
- **Actions**: Every row offers **Hide** (when visible) or **Show** (when hidden). Edit and Delete are available for custom rows only
- **Reorder**: Drag handle (|reorder-dashboard-icon|) to reorder items

.. note::
   Built-in items such as **Dashboard** and **Processes** are Standard items and cannot be edited or deleted. Hiding a built-in item removes it from the sidebar but keeps its row and position in the table.

.. note::
   Hide and Show change sidebar visibility for all users of the application. They do not grant or revoke permissions. Hidden entries, external links, and entries supplied by callable processes are not offered as homepages. If no homepage is available, Portal displays the existing dashboard access message without opening a dashboard.

.. note::
   Hidden entries remain reachable through a directly opened URL if the user is already authorized for that page. Direct URL access is still governed by the existing page, process, and dashboard permissions.

.. note::

   The Sidebar screen disables **Hide** and, where available, **Delete** for the last visible menu item:
   "At least one menu item must remain visible." The server rechecks this rule before changing visibility
   or deleting source data. **Show** remains available, including for an imported all-hidden configuration.
   This guard applies only to Sidebar actions, not imports, direct variable edits, or source changes elsewhere.
   A visible item does not guarantee that every user has access to it or an available homepage.

HowTo: show or hide a built-in menu item
----------------------------------------

#. In the menu items table, click |actions-menu-icon| next to the row you want to change.

#. Select **Hide** to hide the entry from the sidebar, or **Show** to show it again.

#. Use **Reload** in the Sidebar Settings notice to apply the change to the current page. The entry keeps its position in the table.

HowTo: add a sidebar menu item
-------------------------------

#. Click :guilabel:`Add Item` to open the :guilabel:`Add Menu Item` dialog.

   |add-menu-item-dialog|

#. Select the menu type:

   - **Process** — links to an Ivy process
   - **Main Dashboard** — links to a portal dashboard
   - **External Link** — links to any URL; can be configured to open in a new tab
   - **Static Page** — links to a static portal page

   .. note::
      The item type cannot be changed after the menu item has been created.

#. Depending on the selected menu type, select the corresponding value (e.g. the process, dashboard, URL, or static page to link to).

   For a static page, enter its link, e.g. ``Portal/faces/view/my-project/help.xhtml``.
   The link differs between Engine and Designer, see :ref:`static-page-link-format`.

#. Enter a title for the item. To provide translations, use the multi-language input (see :ref:`portal-multi-language`).

#. Select an icon to represent the item in the sidebar.

#. Click :guilabel:`Save` to add the item to the sidebar.

HowTo: edit a sidebar menu item
--------------------------------

#. In the menu items table, click |actions-menu-icon| next to the item you want to edit.

#. Select |edit-icon| **Edit**.

#. Update the title, icon, link target, or permissions as needed.

#. Click :guilabel:`Save` to apply the changes.

HowTo: delete a sidebar menu item
----------------------------------

#. In the menu items table, click |actions-menu-icon| next to the item you want to remove.

#. Select |trash-icon| **Delete**.

#. Confirm the deletion in the confirmation dialog.

.. note::
   Deletion is permanent. Standard (built-in) items cannot be deleted.

HowTo: reorder sidebar menu items
-----------------------------------

You can rearrange sidebar menu items by dragging and dropping |reorder-dashboard-icon| icon to the desired position.

Package Management configuration
==================================

.. important::
   **Access Requirements**: The :guilabel:`Package Management` tab is only accessible to users with the :ref:`🔑PortalPackageManagement <PortalPackageManagement>` permission.

The tab :guilabel:`Package Management` allows you to export the current Portal configuration into a single zip package, or import a zip package to apply its configuration.

|package-management-configuration|

.. _exportable-configuration-files:

Exportable configuration files
-------------------------------

A package contains the following JSON files. Only files with existing data are included in an export.

.. table::
   :widths: 30 70

   +----------------------------------------+------------------------------------------------------------------------------------+
   | File                                   | Description                                                                        |
   +========================================+====================================================================================+
   | ``Portal_Dashboard.json``              | Dashboard widget layouts and configurations for all Portal dashboards              |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_CustomStatistic.json``        | Custom statistic chart definitions displayed on Portal dashboards                  |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_UserMenu.json``               | Custom items and links added to the default user menu                              |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_CaseDetails.json``            | Configuration of built-in widgets or custom panels on the case details page        |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_ThirdPartyApplications.json`` | Third-party application links integrated into the Portal menu                      |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_CustomMenuItems.json``        | Custom items added to the left-side navigation menu                                |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_ExternalLinks.json``          | External link processes displayed in the left-side navigation or process list page |
   +----------------------------------------+------------------------------------------------------------------------------------+
   | ``Portal_MenuOrder.json``              | Custom ordering of the main navigation menu items in the sidebar                   |
   +----------------------------------------+------------------------------------------------------------------------------------+

.. note::
   Except for ``Portal_MenuOrder.json`` (a single configuration object, not a list), each file's
   content is a wrapper object: ``{"version": "...", "items": [...]}``. The ``version`` field
   identifies the format of the file itself and is used to migrate older exports on import -
   individual entries in ``items`` do not carry their own ``version`` field.

HowTo: export a Portal package
--------------------------------

#. Select :guilabel:`Export` button.

#. The package is downloaded as ``Portal_Package.zip``.

HowTo: import a Portal package
--------------------------------

#. Select :guilabel:`Import` button.

#. The :guilabel:`Import Portal Package` dialog is opened.

#. Drag and drop, or click :guilabel:`browse files` to select the zip file containing the Portal package you want to import.

|import-portal-package-dialog|

#. The dialog previews the recognized and unrecognized files found in the uploaded zip:

   - Recognized files are marked valid and will be imported.
   - Unrecognized files are skipped and will not be imported.

|import-portal-package-preview|

#. Select :guilabel:`Import` button to apply the package.

#. The dialog shows the result for each file: imported successfully, skipped (unrecognized), or failed.

.. important::

      - Importing a package **replaces** the existing configuration for each recognized file type. This action cannot be undone.
      - File names must match exactly as :ref:`listed above <exportable-configuration-files>` for a file to be recognized on import.

.. note::
   Only ``.zip`` files are accepted. If the uploaded file cannot be read, or contains no recognized Portal configuration files, an error message is shown and nothing is imported.

Permission Reference
====================

Different Portal Configuration actions require specific permissions:

.. table::
   :widths: 35 65

   +---------------------------------------+------------------------------------------------------------------------------+
   | Action                                | Required Permission                                                          |
   +=======================================+==============================================================================+
   | **Import private dashboard**          | :ref:`🔑DashboardImportOwn <DashboardImportOwn>`                             |
   +---------------------------------------+------------------------------------------------------------------------------+
   | **Export private dashboard**          | :ref:`🔑DashboardExportOwn <DashboardExportOwn>`                             |
   +---------------------------------------+------------------------------------------------------------------------------+
   | **Import public dashboard**           | :ref:`🔑DashboardImportPublic <DashboardImportPublic>`                       |
   +---------------------------------------+------------------------------------------------------------------------------+
   | **Export public dashboard**           | :ref:`🔑DashboardExportPublic <DashboardExportPublic>`                       |
   +---------------------------------------+------------------------------------------------------------------------------+
   | **Share public dashboard link**       | :ref:`🔑ShareDashboardLink <ShareDashboardLink>`                             |
   +---------------------------------------+------------------------------------------------------------------------------+
   | **Manage sidebar navigation**         | :ref:`🔑PortalSidebarConfiguration <PortalSidebarConfiguration>`             |
   +---------------------------------------+------------------------------------------------------------------------------+
   | **Export/import Portal package**      | :ref:`🔑PortalPackageManagement <PortalPackageManagement>`                   |
   +---------------------------------------+------------------------------------------------------------------------------+

.. include:: ../includes/_common-icon.rst

.. |portal-configuration| image:: ../../screenshots/settings/dashboard-configuration.png
   :alt: Portal Configuration entry pinned to the bottom of the left sidebar
.. |private-dashboard-configuration| image:: ../../screenshots/dashboard-configuration/private-dashboard-configuration.png
   :alt: Private dashboard configuration
.. |private-dashboard-actions-menu| image:: ../../screenshots/dashboard-configuration/private-dashboard-actions-menu.png
   :alt: Private dashboard actions menu
.. |create-private-dashboard-dialog| image:: ../../screenshots/dashboard-configuration/create-private-dashboard-dialog.png
   :alt: Create private dashboard dialog
.. |edit-private-dashboards| image:: ../../screenshots/dashboard-configuration/edit-private-dashboards.png
   :alt: Edit private dashboard dialog
.. |reorder-your-dashboards| image:: ../../screenshots/dashboard-configuration/reorder-your-dashboards.png
   :alt: Reorder private dashboards
.. |public-dashboard-configuration| image:: ../../screenshots/dashboard-configuration/public-dashboard-configuration.png
   :alt: Public dashboard configuration
.. |public-dashboard-actions-menu| image:: ../../screenshots/dashboard-configuration/public-dashboard-actions-menu.png
   :alt: Public dashboard actions menu
.. |create-public-dashboard-dialog| image:: ../../screenshots/dashboard-configuration/create-public-dashboard-dialog.png
   :alt: Create public dashboard dialog
.. |edit-public-dashboards| image:: ../../screenshots/dashboard-configuration/edit-public-dashboards.png
   :alt: Edit public dashboard dialog
.. |dashboard-templates| image:: ../../screenshots/dashboard-configuration/dashboard-templates.png
   :alt: Dashboard template selection dialog
.. |import-public-dashboard-dialog| image:: ../../screenshots/dashboard-configuration/import-public-dashboard-dialog.png
   :alt: Import public dashboard dialog
.. |import-private-dashboard-dialog| image:: ../../screenshots/dashboard-configuration/import-private-dashboard-dialog.png
   :alt: Import private dashboard dialog
.. |share-public-dashboards| image:: ../../screenshots/dashboard-configuration/share-dashboard-dialog.png
   :alt: Share dashboard panel
.. |sidebar-navigation-configuration| image:: ../../screenshots/dashboard-configuration/sidebar-navigation-configuration.png
   :alt: Sidebar navigation configuration tab
.. |add-menu-item-dialog| image:: ../../screenshots/dashboard-configuration/add-menu-item-dialog.png
   :alt: Add menu item dialog
.. |sidebar-settings-panel| image:: ../../screenshots/dashboard-configuration/sidebar-settings-panel.png
   :alt: Sidebar settings panel
.. |package-management-configuration| image:: ../../screenshots/dashboard-configuration/package-management-configuration.png
   :alt: Package management configuration tab
.. |import-portal-package-dialog| image:: ../../screenshots/dashboard-configuration/import-portal-package-dialog.png
   :alt: Import Portal package dialog
.. |import-portal-package-preview| image:: ../../screenshots/dashboard-configuration/import-portal-package-preview.png
   :alt: Import Portal package preview with valid and invalid files
