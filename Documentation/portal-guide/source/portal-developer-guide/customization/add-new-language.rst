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

   Both files contain the top-level sections ``Dialogs`` and ``Labels``.
   Do not paste the files one after the other, because YAML does not allow duplicate keys
   and the second block would overwrite the first.
   Instead, keep each top-level key only once and put the child entries of both files under it.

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

   .. note::
      Since Axon Ivy 14, you can also add the language and edit the CMS entries in the
      :doc-url:`CMS Editor </reference/cms/cms-editor.html>` instead of writing the YAML file by hand.

#. Copy the file manually into the ``cms`` folder of the application in your engine:

   ``<engine>/data/<security system>/apps/<app>/cms``

#. Override the following variables of the Portal project.
   In each of them, add an entry for the new locale, for example ``{ "locale": "it", "value": "..." }``,
   to every ``locale``/``value`` list (such as ``titles``, ``names`` and ``descriptions``):

   - ``Portal.Dashboard`` (``config/variables/Portal/Dashboard.json``)
   - ``Portal.DashboardTemplates`` (``config/variables/Portal/DashboardTemplates.json``)
   - ``Portal.Statistic`` (``config/variables/Portal/Statistic.json``)

   Rename the modified files to ``Portal.Dashboard.json``, ``Portal.DashboardTemplates.json`` and
   ``Portal.Statistic.json`` and place them directly in the ``config/variables`` folder of the application ``.zip``.
   See :doc-url:`Application Configuration </engine-guide/deployment/prepare/application-configuration/index.html>`.

#. In the :doc-url:`Engine Cockpit </engine-guide/reference/engine-cockpit/security.html#security-system-detail>`
   open :guilabel:`Security Systems`, select your security system and open its detail view.
   Add the new language to the workflow (content) languages. This step is required:
   Portal builds its list of supported languages from them, so a language that is not registered there
   is not offered in the Portal language selector.
   Then set the default content language and the formatting language as needed.

.. note::
   Copying the CMS file is not enough. The JSON variables must be overridden
   and the language must be added to the workflow languages of the security system.

.. tip::
   Entries without a value in the new language are displayed in the default language.
