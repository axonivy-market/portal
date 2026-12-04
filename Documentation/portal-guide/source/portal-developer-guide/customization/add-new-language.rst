.. _customization-add-new-language:

Add a New Language
******************

Portal ships with English (``en``), German (``de``), French (``fr``), Spanish (``es``) and Japanese (``ja``).
To add another language, for example Italian (``it``), add a CMS file for it to a customization project.

.. note::
   Do not edit the delivered Portal projects. Your changes would be lost on every Portal update.

HowTo: Add a New Language to Portal
===================================

#. Prepare the YAML file ``cms_it.yaml`` (pattern: ``cms_<language code>.yaml``).
   Use the following two files as templates and merge all their sections into this one file:

   - ``AxonIvyPortal/portal/cms/cms_en.yaml``
   - ``AxonIvyPortal/portal-components/cms/cms_en.yaml``

   Keep all keys and the structure, and translate only the values.

   .. code-block:: yaml

      ch.ivy.addon.portalkit.ui.jsf:
        AbsenceAndDeputy:
          absences: Assenze
          addAbsence: Aggiungi assenza
      Dialogs:
        com:
          axonivy:
            portal:
              components:
                Common:
                  Cancel: Annulla

#. Copy the file manually into the ``cms`` folder of the application in your engine:

   ``<engine>/data/<security system>/apps/<app>/cms``

#. Override the following variables of the Portal project.
   In each of them, add an entry for the new locale, for example ``{ "locale": "it", "value": "..." }``,
   to every ``locale``/``value`` list (such as ``titles``, ``names`` and ``descriptions``):

   - ``Portal.Dashboard`` (``config/variables/Portal/Dashboard.json``)
   - ``Portal.DashboardTemplates`` (``config/variables/Portal/DashboardTemplates.json``)
   - ``Portal.ClientStatistic`` (``config/variables/Portal/ClientStatistic.json``)

   Rename the modified files to ``Portal.Dashboard.json``, ``Portal.DashboardTemplates.json`` and
   ``Portal.ClientStatistic.json`` and place them directly in the ``config/variables`` folder of the application ``.zip``.
   See :dev-url:`Application Configuration </doc/12.0/engine-guide/deployment/prepare/application-configuration/index.html>`.

#. Add the new language to the security system of the application.
   In the :dev-url:`Engine Cockpit </doc/12.0/engine-guide/reference/engine-cockpit/security.html#security-system-detail>`
   open :guilabel:`Security Systems`, select your security system and open its detail view.
   There you can set the default (content) language, the formatting language (date, time, number, currency) and the workflow languages.
   Add the new language to the workflow languages.

.. note::
   Copying the CMS file is not enough. The JSON variables must also be overridden.

.. tip::
   Entries without a value in the new language are displayed in the default language.
