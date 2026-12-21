.. _installation:

Installation
************

This guide covers Portal installation, configuration, and migration procedures. Whether you're installing Portal for the first time or upgrading from a previous version, follow the appropriate sections below.

Overview
========

.. table::
   :widths: 30 70

   +---------------------------+----------------------------------------------------------------+
   | Installation Type         | Description                                                    |
   +===========================+================================================================+
   | **Basic Installation**    | First-time Portal setup with initial configuration             |
   +---------------------------+----------------------------------------------------------------+
   | **Migration**             | Upgrade existing Portal to a new version                       |
   +---------------------------+----------------------------------------------------------------+
   | **Multi-App Setup**       | Deploy Portal across multiple applications                     |
   +---------------------------+----------------------------------------------------------------+

.. important::
   For first-time installations, follow the :ref:`Basic Installation <basic-installation>` section. For existing Portal installations, refer to :ref:`Migration Notes <installation-migration-notes>`.

.. _basic-installation:

Basic Installation
==================

Prerequisites
-------------

- Visual Studio Code with plugin ``Axon Ivy PRO Designer 14`` or Engine
- Understanding of :ref:`Portal architecture <architecture>`
- For production: Valid Axon Ivy Engine license

Portal Modules
--------------

The Portal application consists of 2 process modules:

.. table::
   :widths: 30 70

   +-------------------------+-----------------------------------------------------------+
   | Module                  | Purpose                                                   |
   +=========================+===========================================================+
   | **portal-components**   | Public UI components and APIs for reuse                   |
   +-------------------------+-----------------------------------------------------------+
   | **portal**              | Portal-specific UI, templates, and pages                  |
   +-------------------------+-----------------------------------------------------------+

For detailed module information, refer to :ref:`architecture`.

For project deployment procedures, see :doc-url:`project deployment </engine-guide/deployment/index.html>`.

Installation by Environment
---------------------------

Visual Studio Code
^^^^^^^^^^^^^^^^^^

Import Portal modules (portal and portal-components) or download from The Axon Ivy Marketplace to your Visual Studio Code.

To importal Portal modules, open all commands in Visual Studio Code (Ctrl+Shift+P or Cmd+Shift+P) and search for ``Axon Ivy: Install Market Product``. Follow the prompt to install Portal by selecting ``Axon Ivy Portal`` from the product list.

Demo Mode (Engine Without License)
^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^

The engine automatically deploys the Portal application with pre-configured demo users:

.. table::
   :widths: 20 20 60

   +-----------------------+-----------------------+-----------------------------------------------+
   | Username              | Password              | Description                                   |
   +=======================+=======================+===============================================+
   | **admin**             | admin                 | Full Portal permissions, can access           |
   |                       |                       | Admin Settings                                |
   +-----------------------+-----------------------+-----------------------------------------------+
   | **demo**              | demo                  | Can manage user absences                      |
   +-----------------------+-----------------------+-----------------------------------------------+
   | **guest**             | guest                 | Standard Portal user                          |
   +-----------------------+-----------------------+-----------------------------------------------+

.. warning::
   Demo users are for development/testing only. Do not use in production environments.

Production Mode (Engine With License)
^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^

The engine does not deploy Portal automatically. You must deploy and configure Portal manually.

Dashboard Configuration
^^^^^^^^^^^^^^^^^^^^^^^

For dashboard configuration methods (deployment files, Engine Cockpit UI, or Portal import), see :ref:`Dashboard Configuration <deployment>` in the Deployment guide.

Multi-Application Setup
^^^^^^^^^^^^^^^^^^^^^^^

Portal supports multi-application deployment where Portal and your business applications run separately within the same security context, enabling unified task and case management.

**Architecture:**

- **Application 1 (Portal)**: portal + portal-components  
- **Application 2+ (Your Apps)**: your projects + portal-components (only if using Portal UI components)

.. important::
   All applications must be in the same security context for Portal to display tasks and cases from all applications.

For detailed multi-app architecture and step-by-step deployment instructions, see :ref:`Deployment <deployment>`.


.. _installation-migration-notes:

Migration Notes
===============

This document informs you in detail about incompatibilities that were
introduced between Portal versions and tells you what needs to be done
to make your existing Portal working with current Axon Ivy Engine.

How To Migrate
--------------

.. important::
   If you call any Portal API which is not mentioned in the API documentation,
   it may have changed or have been removed. Don't forget to re-implement the
   APIs concerned in your own project.

   To migrate the Portal, you need to migrate Axon Ivy first. Refer to the
   :doc-url:`Axon Ivy Migration Notes
   </technical-info/migration/migration-notes.html#migration-notes>`. Changes in Axon Ivy could lead
   to problems if a customer project is not migrated properly.

In Designer
-----------

#. Replace all Portal projects with the versions of the new release.
#. Upgrade your projects to use the latest portal version by using the **Convert Project** feature. Please find more information here: :doc-url:`Converting Projects </designer/commands/index.html#project-conversion>`
#. Follow detailed migration notes for each version below.
#. If customization needs copying code from Portal, merge changes between the
   two versions of the Portal for copied code.

..

In Engine
---------

#. Convert database schema if needed.

#. Redeploy Portal projects and customer project.

#. Follow detailed migration notes for each version below.

Migrate 14.0.0 To 14.0.1
------------------------

#. The task, case and document action menus now follow the standard menu keyboard pattern:
   **Arrow Down** / **Arrow Up** move between the items, **Home** / **End** jump to the first / last item,
   **Enter** or **Space** runs the focused item, and **Esc** or **Tab** closes the menu and returns focus to
   its actions button. **Alt + W** and **Alt + Q** no longer move through the items of an open action menu;
   they only move to the next task or case. See :ref:`Accessibility <accessibility>`.

Migrate To 14.0
---------------

#. Permissions **🔑AccessFullCaseList** and **🔑AccessFullTaskList** have been removed.
   Default Tasks and Cases dashboards now work like any other dashboards. If you want to restrict access to these dashboards, you can now configure their permissions using user roles.
   Please access the :ref:`Dashboard Configuration <dashboard-configuration>` page to change its default settings.

#. The global variable ``Portal.KeepSidebarExpanded`` has been removed. Use ``Portal.Sidebar.Mode`` instead.
   Set ``Portal.Sidebar.Mode`` to ``STICK`` to achieve the same effect as ``Portal.KeepSidebarExpanded=true``.

#. The new **Menu Management** feature lets admins customize the order of items in the Portal sidebar.

   Set an explicit ``id`` on each ``CustomSubMenuItem`` returned from your ``portalLoadSubMenuItems`` sub-process so admin-customized ordering survives code changes (renaming the application, changing the link, or changing the menu kind).

   Example:

   .. code-block:: java

      CustomSubMenuItem item = new CustomSubMenuItem();
      item.setId("my-project.tasks-shortcut");  // stable across refactors
      item.setLabel("My Tasks");
      item.setLink("/my-project/Tasks.ivp");
      item.setMenuKind(MenuKind.CUSTOM);

#. In complex filters, the list of selectable fields now depends on the widget's Column Management configuration.
   Only fields that are added in Column Management and enabled in the **Filter** column are available in
   :ref:`Complex Filter <complex-filter>`. To make a field available, add it and enable filtering in
   :ref:`Task list column management <task-widget-column-management>` or
   :ref:`Case list column management <case-widget-column-management>`.

#. The **Applications** tab has been removed from :ref:`Admin Settings <admin-settings>`,
   as third-party applications duplicate the **External Link** sidebar items of the new
   Menu Management feature.

   No data migration is needed: existing third-party applications configured in the
   ``Portal.ThirdPartyApplications`` variable still appear in the sidebar and can be
   edited, reordered, and deleted in :guilabel:`Portal Configuration` →
   :guilabel:`Sidebar`. Creating *new* third-party applications is no longer
   possible — create an **External Link** sidebar item instead.

   The ``Portal.ThirdPartyApplications`` variable is deprecated and will be removed in a
   future version.

#. Operators can be restricted globally by admins and further narrowed per field in each widget via Column Management.
   Filters using disabled operators are automatically removed.
   See :ref:`Restricting Filter Fields And Operators <restricting-filter-fields-and-operators>` for details.

#. Filters on a case custom field of a task widget now query only the case the filtered column refers to:
   a **Custom Case Field** column filters the task's own case, a **Custom Business Case Field** column filters the
   task's business case. Previously both were stored as ``custom_case`` and queried both cases at once, which was
   slower and could return tasks whose value matched on the other case.

   Existing dashboards are migrated automatically, taking each filter's type from the widget column
   using the same field. Two cases cannot be resolved and need a check after upgrading:

   - The field is not a column of that widget: the filter stays ``custom_case``, which now means the
     task's own case only.
   - The widget has both column types for that field: the filter becomes **Custom Business Case Field**.

   Review these in the widget's filter configuration. A wrong type still returns results, just the
   wrong case's.

#. We recommend updating your dashboards and dashboard templates to the latest version after
   upgrading. Open and re-save each dashboard once (:guilabel:`Portal Configuration` → open the
   dashboard → :guilabel:`Edit Layout` → :guilabel:`Save`), and re-save the
   ``Portal.DashboardTemplates`` variable the same way, so their stored JSON is stamped at the
   current schema version.

Migrate 13.1 To 13.2
--------------------

#. If you are using DeepL translation service in the Portal, please reconfigure it according to the instructions provided here: :doc-url:`Axon Ivy Translation service </engine-guide/configuration/translation-service/index.html>`

#. Global variables ``Portal.Histories.HideSystemNotes`` and ``Portal.Histories.HideSystemNotesForAdministrator`` have been removed and no longer supported.
   Use permission ``NoteReadAllCaseTaskDetails`` instead to control the visibility of system notes in task and case details.

Migrate 11.3.2 To 12.0.0
------------------------

#. Custom field values for business details pages are migrated silently from the process link relative path 
   to its :doc-url:`IWebStartable ID </reference/public-api/ch/ivyteam/ivy/workflow/start/IWebStartable.html#getId()>`.
   You don't need to do anything, this is just for your information.

#. We implemented a new feature to adjusting column widths in the Task and Case widgets.
   This change may slightly impact the column widths of Task and Case widgets from previous versions.
   To manually adjust column widths, please refer to the :ref:`Task widget configuraiton <new-dashboard-task-list-widget>`,
   and :ref:`Case widget configuraiton <new-dashboard-case-list-widget>` guides.

Migrate 11.1.0 To 11.2.0
------------------------

The ``AxonIvyExpress`` module is renamed to ``axonivy-express`` and becomes an item on the Axon Ivy Market, To migrate it you need to do the following steps:

- Open **Portal**, go to **Setting** -> **Express Management**. Export all Express configurations.
- Open the **Cockpit**, stop the PM **AxonIvyExpress** in your **Portal** application.
- Deploy the **axonivy-express** module which gets from the Axon Ivy Market into the **Portal** application.
- Restart Engine.
- Open **Portal**, go to **Setting** -> **Express Management**. Import the configuration which is exported at the first step.


- If you override ``PortalStartTimeCleanObsoletedDataExpression`` variable, please update it to new Ivy CRON job pattern.
- Refer to Axon Ivy CRON job pattern: :doc-url:`CRON Expression </engine-guide/configuration/advanced-configuration.html#cron-expression>`.
- Example: Change ``0 0 1 * * ?`` to ``0 1 * * *`` for job trigger 01:00 AM everyday.

Migrate 10.0.19 To 10.0.20
--------------------------

So far, Portal supports configuring process steps of :ref:`Process chain <components-portal-components-process-chain>` with String or Array format. 
We deprecated the String format but still support it for backward compatibility. We recommend you use the Array format. You could change as follows:

- Change ``window.processSteps = "Create Investment Request,Approve Investment Request";`` to ``window.processSteps = ["Create Investment Request", "Approve Investment Request"];``

- Change ``window.processSteps = "#{fn:join(data.steps.toArray(), ',')}";`` to ``window.processSteps = #{portalComponentUtilsBean.convertToJSON(data.steps)};``

Migrate 10.0.12 To 10.0.13
--------------------------

- Override HTML dialog ``UserWithEnvironmentInfo`` is removed and no longer supported, use ``GlobalFooterInfo`` dialog instead with the GlobalVariable.

- Override HTML dialog ``PageHeader`` and ``PageFooter`` are no longer supported, use callable instead.

Migrate 10.0.11 To 10.0.12
--------------------------

#. Portal no longer supports the override process approach for some subprocesses. Please follow the guidelines below to migrate your override subprocesses.

   - :ref:`Customize Forgot Password <customization-forgot-password>`
      - Remove subprocess override of ``ResetPassword`` and ``SendPasswordResetEmail``` from your project.
      - Change the signature of your callable start as described below.

         +-------------------------+-------------------------------+
         | Subprocess              | New signature                 |
         +=========================+===============================+
         | ResetPassword           | portalResetPassword           |
         +-------------------------+-------------------------------+
         | SendPasswordResetEmail  | portalSendPasswordResetEmail  |
         +-------------------------+-------------------------------+

   - :ref:`Document Processes <customization-document-processes>`
      - Remove subprocess override of ``GetDocumentList``, ``UploadDocument``, ``DeleteDocument``, and ``DownloadDocument`` from your project.
      - Change the signature of your callable starts as described below.

         +----------------------+----------------------------+
         | Subprocess           | New signature              |
         +======================+============================+
         | GetDocumentList      | portalGetDocumentList      |
         +----------------------+----------------------------+
         | UploadDocument       | portalUploadDocument       |
         +----------------------+----------------------------+
         | DeleteDocument       | portalDeleteDocument       |
         +----------------------+----------------------------+
         | DownloadDocument     | portalDownloadDocument     |
         +----------------------+----------------------------+

   - :ref:`Customize Logout Process <customization-logout>`
      - Remove subprocess override of ``LogoutPage`` and ``Logout`` from your project.
      - Change the signature of your callable start as described below.

         +----------------------+----------------------------+
         | Subprocess           | New signature              |
         +======================+============================+
         | LogoutPage           | portalGetLogoutPage        |
         +----------------------+----------------------------+
         | Logout               | portalLogout               |
         +----------------------+----------------------------+

   - :ref:`Customize Change Password Process <customization-change-password-process>`
      - Remove subprocess override of ``ChangePassword`` from your project.
      - Change the signature of your callable start as described below.

         +----------------------+----------------------------+
         | Subprocess           | New signature              |
         +======================+============================+
         | ChangePassword       | portalChangePassword       |
         +----------------------+----------------------------+

   - :ref:`Task Delegation <customization-task-delegation>`
      - Remove subprocess override of ``CalculateTaskDelegate`` from your project.
      - Change the signature of your callable start as described below.

            +-------------------------+-------------------------------+
            | Subprocess              | New signature                 |
            +=========================+===============================+
            | CalculateTaskDelegate   | portalCalculateTaskDelegate   |
            +-------------------------+-------------------------------+

   - :ref:`Customize Menu Items <customization-menu-customization>`
      - Remove subprocess override of ``LoadSubMenuItems`` from your project.
      - Change the signature of your callable start as described below.

         +-------------------------+-------------------------------+
         | Subprocess              | New signature                 |
         +=========================+===============================+
         | LoadSubMenuItems        | portalLoadSubMenuItems        |
         +-------------------------+-------------------------------+
      - To hide default menu items, you can utilize variables. Here's a link :ref:`Show/hide default menu items <customization-menu-hide-default-menu-item>` that provides instructions on how to do so.
      - Update ``index`` for each custom menu item.
      - Refer to process ``CustomLoadSubMenuItems`` in the project ``portal-developer-examples`` for an example of how to create custom menu items.

#. We changed the **External Link** configuration for the field ``imageContent``, refer to :ref:`Portal Processes External Links <portal-process-external-link>` for more information. Basically, you do not need any migration on your engine. In case you have overridden the variable `Portal.Processes.ExternalLinks` by deployment, update the field ``imageContent`` by removing the prefix like `data:image/jpeg;base64,` in your JSON variable `Portal.Processes.ExternalLinks` file.

Migrate 10.0 To 10.0.7
----------------------

The ``ch.ivy.addon.portalkit.publicapi.PortalNavigatorInFrameAPI`` class is removed and no longer supported, use 
``com.axonivy.portal.components.util.PortalNavigatorInFrameAPI`` instead.

Migrate 8.x To 10.0
-------------------

You need to do all steps starting at ``Migrate 8.x To ...`` up to and including
``Migrate ... To 9.x``

After migrating to version 10, reset the ``StandardProcess.DefaultPages`` value in your application configuration as needed.

Migrate 9.3 To 9.4
------------------

``PortalStyle``, ``PortalKit`` and ``PortalTemplate`` have been replaced by ``portal-components`` and ``portal`` from 9.4, refer to :ref:`architecture`.

#. If you have customized PortalStyle, please refer to
   :ref:`Customization Portal Logos And Colors <customization-portal-logos-and-colors>` to override login background, favicon & logo images.
   If you have changed the CMS in ``PortalStyle``, please adapt the ``portal`` CMS accordingly.

#. The ``customization.css`` file has been removed, in case you use it in your project, please switch to using
   :doc-url:`Engine Branding </getting-productive/user-interface/branding/branding-engine.html>` to customize styling

#. Subprocesses related to documents are moved to the independent project ``portal-components``.
   If you customized these processes, please override the correspond subprocess again and added your customization to it.

   Below is a list of deprecated processes in project ``portal`` and new processes in project ``portal-components``.

   +-----------------------------------+--------------------------+
   | New subprocess                    | Deprecated subprocess    |
   +===================================+==========================+
   | GetDocumentItems                  | GetDocumentList          |
   +-----------------------------------+--------------------------+
   | UploadDocumentItem                | UploadDocument           |
   +-----------------------------------+--------------------------+
   | DeleteDocumentItem                | DeleteDocument           |
   +-----------------------------------+--------------------------+
   | DownloadDocumentItem              | DownloadDocument         |
   +-----------------------------------+--------------------------+

#. Some classes of the Portal have been moved to the independent project ``portal-components``. Please refer to below table to migrate them correctly

   .. csv-table::
      :file: documents/class_replacement_9.4.csv
      :header-rows: 1
      :class: longtable
      :widths: 1 1

#. Some components of the Portal have been moved to the independent project ``portal-components``. Please follow these steps to migrate them:

   - :ref:`Migration steps <components-portal-components-migrate-from-old-user-selection>` for the new :ref:`User Selection <components-portal-components-user-selection>` component.

   - :ref:`Migration steps <components-portal-components-migrate-from-old-role-selection>` for the new :ref:`Role Selection <components-portal-components-role-selection>` component.

   - :ref:`Migration steps <components-portal-components-migrate-from-old-document-table>` for the new :ref:`Document Table <components-portal-components-document-table>` component.

   - :ref:`Migration steps <components-portal-components-migrate-from-old-process-chain>` for the new :ref:`Process Chain <components-portal-components-process-chain>` component.

#. Portal dashboard widgets only support the ``CustomFields`` declared in the ``custom-fields.yaml`` file.
   If your ``CustomFields`` are used in the dashboard widget, please follow the :doc-url:`Custom Fields Meta Information </getting-productive/workflow/case-task/custom-fields.html#meta-information>` to adapt the data.

#. The ``DefaultChartColor.p.json`` subprocess has been removed, in case you use it in your project, please remove override this subprocess and switch to using
   :doc-url:`Engine Branding </getting-productive/user-interface/branding/branding-engine.html>` to customize chart, data labels, legend color.

#. Deploy :download:`portal-migration-9.4.0.iar <documents/portal-migration-9.4-9.4.0.iar>` project to your Ivy application and run it by access link
   ``your_host/your_application/pro/portal-migration/175F92F71BC45295/startMigrateConfiguration.ivp``

   .. important::
      * If you have many applications, deploy to only one application and run it by access the migration link,
        for example: ``https://portal.io/Portal/pro/portal-migration/175F92F71BC45295/startMigrateConfiguration.ivp``

      * Use an administrator account to sign in
      * Run migration process only once
      * You must remove some process models: ``portal-migration``, ``PortalStyle``, ``PortalKit`` and ``PortalTemplate`` after successfully migrating.

Migrate 9.2 To 9.3
------------------

#. Deploy :download:`portal-migration.iar <documents/portal-migration-9.3.0.iar>` project to your Ivy application and run it by access link
   ``your_host/your_application/pro/portal-migration/175F92F71BC45295/startMigrateConfiguration.ivp``

   .. important::
      * If you have many applications, deploy to only one application and run it by access the migration link,
        for example: ``https://portal.io/Portal/pro/portal-migration/175F92F71BC45295/startMigrateConfiguration.ivp``

      * Use an administrator account to sign in
      * Run migration process only once

#. We changed the way to navigate to Task Analysis component. Process ``Start Processes/TaskAnalysis/start.ivp`` is moved to new place ``Start Processes/PortalStart/showTaskAnalysis.ivp``.

#. We moved the configuration of announcement, thirdparty applications, default statistic charts, application favorite processes, public external links and express processes from the BusinessData tovariables.

#. Copy the PortalStart process from PortalTemplate to your project because we changed something relate to DefaultApplicationHomePage.ivp and PortalDashboardConfiguration.ivp.
   Then apply your customization to the PortalStart in your project.

#. Portal date filter such as TaskCreationDateFilter, CaseCreationDateFilter... messages ``<p:messages for="..." />`` have been added for each calendar component to validate date format.
   If you use have any customized date filters in your project, update template accordingly.

#. The callable process ``DefaultChart.p.json``, ``DefaultUserProcess.p.json`` has been removed. They are replaced by
   the :doc-url:`Variables </reference/configuration/variables.html>` configuration approach.
   

Migrate 9.1 To 9.2
------------------

#. Deploy :download:`MigrateData.iar <documents/MigrateData.iar>` project to your Ivy application and run it by access link
   ``your_host/your_application/pro/MigrateData/175F92F71BC45295/startMigrateConfiguration.ivp``

   If you have many applications, deploy to only one application and run it by access link
   ``your_host/your_application/pro/MigrateData/175F92F71BC45295/startMigrateConfiguration.ivp``

   Example: ``https://portal.io/Portal/pro/MigrateData/175F92F71BC45295/startMigrateConfiguration.ivp``

   .. important:: Run migration process only once

#. We remove implementation of Portal multiple applications. So that you need to adapt some points below:

   - Adapt start process signature of ``PasswordService`` in ``ChangePassword.mod`` if you overrode this callable.
   - If you are using ``ProcessStartCollector``, replace constructor ``ProcessStartCollector(application)`` with ``ProcessStartCollector()``.
   - If you have TaskLazyDataModel, CaseLazyDataModel customization, remove ``setInvolvedApplications()`` method, ``setInvolvedUsername`` in search criteria.

#. In PortalNavigatorInFrame.java, change the methods from non-static to static.

#. CaseDetails component in PortalTemplate is removed.

#. Deprecated callable processes: ``OpenPortalSearch.mod``, ``OpenPortalTasks.mod``, ``OpenPortalTaskDetails.mod``, ``OpenPortalCases.mod``, ``OpenPortalCaseDetails.mod`` process.

   Portal recommends using :doc-url:`Axon Ivy HtmlOverride wizard </getting-productive/workflow/overrides/index.html#overrides>` to customize ``Portal HTML Dialog``

   .. important:: The callable process which is supporting to open customization dialog will be removed in the future, do not use it in the new project

#. We remove ivy-icon.css and replace current classes with new classes from Tabler icons, which can be found in the `HTML Dialog Demo <https://market.axonivy.com/html-dialog-demo>`_. So that you need to update your files that are using classes in ivy-icon.css.

#. If you have taskItemDetailCustomPanelTop, taskItemDetailCustomPanelBottom customization, follow :ref:`How to override TaskItemDetail <customization-task-item-details>` to add custom widgets.

#. If you have ``caseItemDetailCustomTop`` or ``caseItemDetailCustomMiddle`` or ``caseItemDetailCustomBottom`` customization, follow :ref:`How to override CaseItemDetail <customization-case-item-details>` to add these custom widgets.

Migrate 8.x To 9.1
------------------

#. Remove the ``views`` field in SubMenuItem.java. Adapt it if you overrode the ``LoadSubMenuItems`` callable process

#. Add parameter ``<ui:param name="viewName" value="TASK" />`` to your customized ``PortalTasksTemplate`` to displayed breadcrumb of Task list.

#. Add parameter ``<ui:param name="viewName" value="CASE" />`` to your customized ``PortalCasesTemplate`` to displayed breadcrumb of Case list.

#. Ivy core has enhanced the Ivy URI, so Portal needs to make a migration. For
   each of your applications, execute the following steps:

   #. Deploy process model :download:`PortalUrlMigration.iar <documents/PortalUrlMigration.iar>`
      to your Ivy Application.

   #. run ``migratePortalUrl.ivp`` once and wait until it is redirected to
      another page (i.e. the Homepage) without error.

   #. Remove the process model ``migratePortalUrl.ivp`` after successfully migrating.

#. HOMEPAGE_URL (single Portal app mode) and registered application link (multi
   Portal app mode) are not available anymore. To let Portal know where your new
   Portal home page is, you have to set default pages in your project.
   Follow this chapter to customize default-pages:
   :doc-url:`Default Pages </getting-productive/user-interface/default-pages/index.html>`

#. Portal now uses |css_variable| instead of SASS. Therefore, you have to convert
   the SASS syntax to the new CSS variables or use online tools such as
   |css_variable_convert| to convert it.

#. If the Engine Administrator activates the ``Portal.Cases.EnableOwner``
   setting and you have a customized case list, customize this field to this
   case list, e.g. add filter, column configuration, header.

#. Starting in 9.1, the Ivy engine uses a new mechanism to synchronize user
   data. Therefore, the Portal has to adapt some data related to users. Some
   data has to be migrated to work properly. Please follow these steps to
   migrate the existing data of your application:

   - Deploy process model :download:`MigrateRelatedDataOfUserTo9.iar
     <documents/MigrateRelatedDataOfUserTo9.iar>` to your application.

   - Run ``migratePrivateChat.ivp`` to migrate private chat messages.

   - Run ``migrateGroupChat.ivp`` to migrate group chat.

   - Run ``migrateUserProcessesAndExternalLinks.ivp`` to migrate user processes
     and external links.

   - Run ``migrateExpressProcesses.ivp`` to migrate Express processes. Please
     skip this step if your application does not include Express.

   - Restart Ivy engine.

#. Use ``pageContent`` to define your section in ``BasicTemplate.xhtml`` instead of ``simplePageContent``.

#. ``TaskTemplate-7`` has been removed, change it to ``TaskTemplate-8``. ``TaskTemplate`` has been removed, too, change it to ``frame-8`` (provided by Ivy).

#. The ``MenuKind`` enum has one more entry: EXTERNAL_LINK. Use it if your item
   is an external link. Use CUSTOM if it is an internal link.

#. The ``PortalNavigatorInFrameAPI#navigateToPortalHome`` method is deprecated,
   redirect to ivy.html.applicationHomeRef() in your page instead.

Migrate 8.x To 9.x
------------------

You need to do all steps starting at ``Migrate 8.x To ...`` up to and including
``Migrate ... To 9.x``

.. _installation-release-notes:

Release notes
=============

This part lists all relevant changes since the last official product
releases of Axon Ivy.

Changes in 14.0.2
-----------------

- Improved the performance of global search, case details and Excel export by no longer counting all matching tasks and cases:

  - The global search results no longer show the number of results in the **View all results** link.
  - The global search result page no longer counts the total number of tasks and cases. If your customized search
    result page displays the row count, override ``SearchResultsDataModel.isCountDisabled()`` to return ``false``.
  - The **Related Tasks** and **Technical Cases** panels in the case details page load more entries while scrolling
    instead of showing a paginator.
  - Exporting tasks and cases to Excel no longer counts them before exporting.

Changes in 14.0.0
-----------------

- Improved the task widget query: a filter on a case custom field now queries only the case its column refers to,
  instead of querying the task's case and business case at once.
- Removed the **AI Assistant** from Portal.
- The public API ``com.axonivy.portal.components.publicapi.AiAssistantAPI`` is removed and no longer supported.

Changes in 13.2.0
-----------------

- Introduced **Renaming Document** feature for the task and case detail. You can rename document in document table of task and case detail page, and the activity will be logged in history notes.
- Enhanced the document preview feature for the task and case detail. If you have `DocFactory <https://market.axonivy.com/doc-factory#tab-description>`_ in the same security context, you can preview Word(doc, docx), Excel(xls, xlsx) and email(eml) documents.
- Removed the Portal Setting ``Portal.DeepL.AuthKey``.
- Renamed the Portal Setting ``Portal.DeepL.Enable`` to ``Portal.TranslationService.Enable``.
- Enhanced the **Document Table** component by adding the lazy loading functionality to the Document Table component, enabling efficient data loading through pagination.

Changes in 13.1.0
-----------------
- Introduced Custom Statistic Chart. Refer to :ref:`statistic-chart` for more information. 
- Rename the old file ``Portal.ClientStatistic`` to ``Portal.Statistic``.

Changes in 12.0.6
-----------------
- Introduced the Portal Setting ``Portal.Cases.EnablePinnedCase`` and ``Portal.Tasks.EnablePinnedTask`` to enable the pinning feature for the case and task widgets on the dashboard.

Changes in 12.0.4
-----------------
- Introduced the Portal Setting ``Portal.Cases.BehaviourWhenClickingOnLineInCaseList`` to toggle between accessing case details or business details when clicking on a case in the case widget on the dashboard, global search, related cases, and the process widget in combined mode.

Changes in 12.0.1
-----------------
- Introduced the document preview feature for the task and case detail. You can preview images(png or jpeg), plain text(txt or log) and pdf documents.
- Introduced the Portal Setting ``Portal.Document.EnablePreview`` to control visibility of the preview document icon in Portal.

Changes in 12.0.0
-----------------

- The old statistic chart is removed, use the new :ref:`statistic-chart` instead.
- Introduce the component IFrameTaskConfig to configure IFrame tasks. Refer to :ref:`iframe-configure-template` for more information.
- The :ref:`Task Widget page <task-widget>` and :ref:`Case Widget page <case-widget>` have been redesigned to align with the concept of a dashboard widget. 
  It now functions as a dashboard with a single, full-width widget. To configure it, you can adjust it like any other widgets.
- Support multiple case owners. The single case owner sort feature is removed.

Changes in 11.2.0
-----------------

- The ``ch.ivy.addon.portalkit.publicapi.ApplicationMultiLanguageAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.ApplicationMultiLanguageAPI`` instead.
- The ``ch.ivy.addon.portalkit.publicapi.CaseAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.CaseAPI`` instead.
- The ``ch.ivy.addon.portalkit.publicapi.PortalGlobalGrowInIFrameAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.PortalGlobalGrowInIFrameAPI`` instead.
- The ``ch.ivy.addon.portalkit.publicapi.PortalNavigatorAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.PortalNavigatorAPI`` instead.
- The ``ch.ivy.addon.portalkit.publicapi.ProcessStartAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.ProcessStartAPI`` instead.
- The ``ch.ivy.addon.portalkit.publicapi.RoleAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.RoleAPI`` instead.
- The ``ch.ivy.addon.portalkit.publicapi.TaskAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.TaskAPI`` instead.
- The ``com.axonivy.portal.components.util.PortalNavigatorInFrameAPI`` class is removed and no longer supported, use ``com.axonivy.portal.components.publicapi.PortalNavigatorInFrameAPI`` instead.
- Introduced the sort feature for the process dashboard widget. User can sort the processes by index, alphabetical order or by custom order.
- Introduced the ``taskId`` param for the component ``ic:com.axonivy.portal.components.ProcessViewer`` to highlight the current step in the Process Viewer.
- Portal Legacy dashboard has been removed.
- The ``AxonIvyExpress`` module is renamed to ``axonivy-express`` and becomes an item on the Axon Ivy Market.

Changes in 10
-------------

- Introduced the ``Application`` filter and the ``Application`` column in the following places: full task list, full case list, dashboard task list, dashboard case list, and task analysis.

Changes in 9.4
--------------

- Combined projects ``PortalStyle``, ``PortalKit``, and ``PortalTemplate`` to one project named ``portal``.

- Introduced the ``Portal.Tasks.BehaviourWhenClickingOnLineInTaskList`` Portal setting to set behaviour when
  clicking on a line in task list, task widget in new dashboard and related tasks in case details, each user can change it via user profile.

- Introduced the ``Portal.StatisticChartScalingInterval`` Portal setting to set the interval in seconds to do periodic statistic chart scaling requests.

- Introduced the ``Portal.LoginPage.ShowFooter`` Portal setting to control visibility of the footer on the login page.

- Introduced the ``Portal.Theme.Mode`` Portal setting to set the default theme mode: Light or Dark.

- Introduced the ``Portal.Theme.EnableSwitchThemeModeButton`` Portal setting to control state of the switch theme button on the top-bar.

- Introduced new ``Task ID``, ``Task Name``, ``Case ID`` and ``Case Name`` filter in the Portal full task list and case list.

- Introduced the ``Process Viewer`` page, user can get the visual viewer of the process start. See details :ref:`Show Process Viewer <how-to-show-process-viewer>`

- Introduced the ``Formatting language setting`` to format values, for example the decimal separator is displayed differently in different regions of the world.

- Removed subprocess ``DefaultChartColor.p.json``, introduced some Portal variables for customizing the default chart color.

- Introduce some components in new ``portal-components`` project.

   - :ref:`User Selection Component <components-portal-components-user-selection>`

   - :ref:`Role Selection Component <components-portal-components-role-selection>`

   - :ref:`Document Table Component <components-portal-components-document-table>`

   - :ref:`Process Chain Component <components-portal-components-process-chain>`

   - :ref:`Process Viewer Component <components-portal-components-process-viewer>`

Changes in 9.3
--------------

- No need to update PortalGroupId variable when you change group id of Portal.


Changes in 9.2
--------------

- Included new TaskState such as ``Destroyed``, ``Failed``, ``Join failed`` and ``Waiting for event`` in Portal Task list, also in Task State filter.

- Included new CaseState ``Destroyed`` in Portal Case list, also in Case State filter.

- Introduced :ref:`Workflow Events table <how-to-show-workflow-events>`, user who has permission: 🔑WorkflowEventReadAll can see all ``WORKFLOW_EVENTS``.

- Introduced the ``Portal.Homepage`` Portal setting to set the default homepage, each user can change it via user profile.

- Introduced new approach to customize :ref:`Portal Case Item details <customization-case-item-details>`. Now, your case information in Case details page and Case Info dialog is the same

- Introduced new approach to customize :ref:`Portal Task Item Details <customization-task-item-details>`.

- Introduced new Portal Setting ``Portal.ShowButtonIcon`` to control visibility of icon of button in Portal.

- Introduced new variable named ``PortalLoginPageDisplay`` to show Login page or hide it then show error page instead.

- No multiple applications anymore, Portal now only works in current application. It means administrator can not add new Ivy application.

- Statistic charts support multiple names for each supported languages.

- Portal supports multilingual user favorites

- Portal supports logos in SVG format.

Changes in 9.1
--------------

- Refactored style customization approach. From now on, Portal use CSS Variable as technology to customize CSS.

- Introduced new Portal Setting ``Portal.ShowButtonIcon`` to control visibility of icon of button in Portal.

- Introduced new Portal dialog with icon decorator.

- TaskTemplate-7, TaskTemplate and TwoColumnTemplate have been removed.


.. |css_variable| raw:: html

   <a href="https://developer.mozilla.org/en-US/docs/Web/CSS/Using_CSS_custom_properties" target="_blank">CSS Variable</a>

.. |css_variable_convert| raw:: html

   <a href="https://www.npmjs.com/package/sass-to-css-variables" target="_blank">SASS to CSS Variables</a>