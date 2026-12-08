.. _statistic-chart:

Statistic Chart
***************

Introduction
------------

Portal offers an all-new statistic charts widget, designed to empower users with deeper insights into their tasks, cases, overall productivity and more customization capabilities.

.. important::

    - Access Requirement: Only users with the :ref:`🔑StatisticWritePublic <StatisticWritePublic>` permission can create statistic charts on the dashboard.

How to use
----------

To utilize the Statistic feature on the Dashboard Configuration, follow these steps:

- Navigate to Dashboard Configuration of the dashboard where you want to add the widget and click :guilabel:`Add Widget` button to open :guilabel:`Add a widget` dialog.

- Select a predefined Standard Chart from the **Statistic Widgets** section, or click :guilabel:`Create custom statistic widget` to configure a new statistic chart.

|statistic-widget-list-page|

Available Standard Charts
-------------------------

- Tasks By Priority

    |tasks-by-prior-pie-chart|

    - This pie chart displays all tasks by priority.
    - Chart type: ``Pie``

- Top Priority: 3 Days

    |top-prior-chart|

    - This chart displays all tasks that the user can work on, grouped by expiry within the next 3 days.
    - Chart type: ``Bar``

- Tasks By Priority
 
    |tasks-by-prior-bar-chart|

    - This bar chart displays all tasks that the user can work on grouped by priority.
    - Chart type: ``Bar``

- Case Category Avg. Runtime

    |avg-runtime-chart|

    - This chart shows the average processing time of cases by category. 
    - Chart type: ``Bar``

- New Cases Per Day

    |new-cases-chart|

    - This chart shows the number of cases started per day for the last 5 days.
    - Chart type: ``Line``

- Completed Cases Per Day

    |completed-cases-chart|

    - This chart shows the number of cases finished per day for the last 5 days.
    - Chart type: ``Line``

- Running Cases

    |running-cases-chart|

    - This chart shows all running cases in which the user is involved.
    - Chart type: ``Number``

- Tasks that expire by the end of the week

    |tasks-expire-end-week-chart|

    - This chart shows all tasks that expire by the end of the week.
    - Chart type: ``Number``

- Tasks By Priority

    |tasks-by-prior-number-chart|

    - This chart shows all tasks the user can work on by priority.
    - Chart type: ``Number``

- Open Tasks

    |open-tasks-chart|

    - This chart shows all tasks the user can work on.
    - Chart type: ``Number``

- Tasks Due Today

    |due-today-chart|

    - This chart shows all tasks that are due today.
    - Chart type: ``Number``
    
How to configure new statistic chart
------------------------------------

- Navigate to Dashboard Configuration of the dashboard and select :guilabel:`Create custom statistic widget`.

    |create-new-custom-statistic-widget|

- From the configuration for statistic chart, fill in the form to create new statistic chart.

    |custom-statistic-widget-configuration-page|

- In the **Filters** section, click :guilabel:`Add condition` to filter the data used for the chart.

Advanced Configuration
----------------------

The advanced configuration options allow you to customize your statistic charts with enhanced features for better data visualization and user interaction.

|advanced-settings|

Chart Drill-down Enabled
========================

Enable drill-down functionality for interactive data exploration. Users can click chart elements to view detailed lists of the underlying tasks or cases.

- **Chart drill-down enabled**: When activated, users can click on chart elements to navigate to a detailed view of the underlying data.

- All chart types support the drill-down feature.

|drill-down dashboard|

- When users click a chart element, the Portal navigates to the drill-down dashboard containing a widget that shows the detailed list filtered by the selected value. Features that the user can use on the widget are the same as those on a standard widget, including sorting, complex filtering, quick search, etc.

- There is a back button on the top left corner to return to the main dashboard. When going back, all configured filters, quick search inputs and sorts on the detailed list widget are reset.

.. important::

    - Users must have the necessary permissions **TaskReadAll** for task and **CaseReadAll** for case to view the detailed data when using the drill-down feature.

Condition-based Coloring Enabled
================================

Apply dynamic coloring rules to your charts based on data conditions:

- When deactivated, all chart elements will use the default color scheme.
- **Condition-based coloring enabled**: When enabled, you can define rules that automatically apply different colors to chart elements based on specific conditions.
- Condition-based coloring is available for **Bar**, **Line**, and **Pie** charts only.

There are two scopes for applying condition-based coloring:

    - **All values**: The coloring rules apply to all values in the chart.
    - **Specific value**: The coloring rules apply only to specific values defined in the conditions.

To make it work effectively, you need to:

    - Define clear conditions.
    - When multiple conditions are satisfied, the first condition defined wins.
    - Keep it simple.

Available values for configuring statistic chart 
------------------------------------------------

.. list-table::

 * - **Value**
   - **Usage Guideline**
 * - Name
   - | Name of the statistic chart.
 * - Description
   - | Description for the statistic chart.
 * - Icon
   - | Icon for custom statistic chart.
     | Click on the plus icon at the end of the line to see full list of icons.
 * - Chart type
   - | Type of the chart (Bar, Line, Pie, Number).
 * - For
   - | Chart target (Task, Case).
 * - KPI
   - | List of numeric custom fields is shown alongside with `Counting`.
     | The calculation using below aggregation method will be performed on selected KPI. 
     | If `Counting` is selected to count numbers of tasks or cases, the aggregation method 
     | selection will be disabled.
 * - Aggregation method
   - | List of 4 aggregation methods: `Sum`, `Average`, `Max`, `Min`.
 * - Group by
   - | Aggregation to group all the results, the drop down values depend on the chart target.
     | Currently we don't support aggregations have type number.
 * - Filters
   - | Works like complex filter of Portal.
     | Please refer to :ref:`complex-filter` for more details.
 * - Permissions
   - | Permission for the current statistic chart.
 * - Auto-refresh enabled
   - | The statistic can be auto-refreshed after a certain prediod.
     | Click on this button to turn on/off the feature.
 * - Auto-refresh interval (seconds)
   - | The time for statistic chart to be auto-refreshed in second.
     | Minimum number is 60.
 * - X axis title
   - | X title for the statistic chart.
 * - Y axis title
   - | Y title for the statistic chart.
 * - Chart drill-down enabled
   - | Toggle to enable/disable chart drill-down feature.
 * - Condition-based coloring enabled
   - | Toggle to enable/disable condition-based coloring feature. 
 * - Color 1-8
   - | Colors for data in the chart.
 * - Hide label
   - | Toggle to show label of number chart.

.. _statistic-sample-kpi-procurement-overview:

Sample: KPI Procurement Overview
--------------------------------

The dashboards shown in the images below demonstrate the capabilities of Custom Statistics Widgets, which are available starting from version 13.2 of the Axon Ivy Portal.
These widgets enable you to visualize KPIs and other information in a fully customizable way.

Specifically, this example is designed for procurement processes, these dashboards provide insights into various aspects of procurement activities.

You can access this statistic demonstration in Axon Ivy Engine Demo Mode.
If you are working with Axon Ivy Designer, run the process :guilabel:`Init sample dashboard (UPDATE PORTAL DASHBOARD AND STATISTIC VARIABLES)`
by yourself to set up the sample dashboards, but please be aware that this action will update the sample's configuration to your **Portal.Dashboard** and **Portal.CustomStatistic** variables.

You will see the item :guilabel:`KPI Procurement Overview` in the left menu, and more data can be generated by starting the process :guilabel:`Procurement Data For Sample Statistic Dashboard`.

  |statistic-sample-dashboard|

The sample charts aggregate on the custom fields declared in the ``custom-fields.yaml`` file of the
``portal-user-examples`` project, for example the :guilabel:`Group by` field ``Department`` and the :guilabel:`KPI`
field ``SpendAmount``:

.. code-block:: yaml

   CustomFields:
     Cases:
       Department:
         Label: Department
         Description: Department
         Type: STRING
         HasCmsValues: true
       SpendAmount:
         Label: SpendAmount
         Description: SpendAmount
         Type: NUMBER

``HasCmsValues: true`` lets the chart display the values of a custom field in the language of the user.
The sample cases store the values ``DepA`` to ``DepD`` in the ``Department`` field, and the chart displays
the labels defined in the CMS under ``/CustomFields/Cases/Department/Values/{value}``, for example
``Dep A`` in English and ``Abt A`` in German. Without this attribute, the chart displays the stored
value ``DepA``.

Refer to :doc-url:`Custom Fields </reference/configuration/custom-fields.html>`
for more information about declaring custom fields, and to :doc-url:`Localize Label, Description, Category
and Values </reference/configuration/custom-fields.html#localize-label-description-category-and-values>`
for more information about the CMS values.

You can also view the configuration of these example statistic widgets in a similar way with other statistic widgets, follow these steps:

#. In the dashboard configuration page, click the :guilabel:`Add widget` button.
#. Select :guilabel:`Edit` to review their configurations.

  |statistic-config|

.. |statistic-widget-list-page| image:: ../../screenshots/statistic/statistic-widget-list.png
   :alt: Statistic widget list
.. |dashboard-statistic-widget-demo| image:: ../../screenshots/statistic/dashboard-statistic-widget-demo.png
   :alt: Statistic widget demo
.. |tasks-by-prior-pie-chart| image:: ../../screenshots/statistic/tasks-by-prior-pie-chart.png
   :alt: Task by priority pie chart
.. |tasks-by-prior-bar-chart| image:: ../../screenshots/statistic/tasks-by-prior-bar-chart.png
   :alt: Task by priority bar chart
.. |tasks-by-prior-number-chart| image:: ../../screenshots/statistic/tasks-by-prior-number-chart.png
   :alt: Task by priority number chart
.. |avg-runtime-chart| image:: ../../screenshots/statistic/avg-runtime-chart.png
   :alt: Average runtime chart
.. |completed-cases-chart| image:: ../../screenshots/statistic/completed-cases-chart.png
   :alt: Completed cases chart
.. |due-today-chart| image:: ../../screenshots/statistic/due-today-chart.png
   :alt: Number of tasks expire today 
.. |new-cases-chart| image:: ../../screenshots/statistic/new-cases-chart.png
   :alt: Number of new cases chart
.. |open-tasks-chart| image:: ../../screenshots/statistic/open-tasks-chart.png
   :alt: Number of opening tasks chart
.. |tasks-expire-end-week-chart| image:: ../../screenshots/statistic/tasks-expire-end-week-chart.png
   :alt: Number of tasks expire this week chart
.. |top-prior-chart| image:: ../../screenshots/statistic/top-prior-chart.png
   :alt: Top priority tasks chart
.. |running-cases-chart| image:: ../../screenshots/statistic/running-cases-chart.png
   :alt: Running cases chart
.. |create-new-custom-statistic-widget| image:: ../../screenshots/statistic/create-new-custom-statistic-widget.png
   :alt: Create new custom statistic widget
.. |custom-statistic-widget-configuration-page| image:: ../../screenshots/statistic/custom-statistic-widget-configuration-page.png
   :alt: Custom statistic widget configuration page
.. |advanced-settings| image:: ../../screenshots/statistic/advanced-settings.png
   :alt: Custom statistic widget advanced settings
.. |drill-down dashboard| image:: ../../screenshots/statistic/drill-down-dashboard.png
   :alt: Drill-down dashboard
.. |statistic-sample-dashboard| image:: ../../screenshots/sample-dashboard/statistic-sample-dashboard.png
   :alt: Statistic sample dashboard
.. |statistic-config| image:: ../../screenshots/sample-dashboard/statistic-config.png
   :alt: Statistic configuration example

