package com.axonivy.portal.selenium.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.ex.UIAssertionError;

/** Capture the failing frame before teardown. Do not log arbitrary input values, URLs or page text. */
final class FailureDiagnostics {
  private FailureDiagnostics() {}

  private static final String UI_STATE = """
      const visible = e => e.getClientRects().length && getComputedStyle(e).visibility !== 'hidden';
      const shown = selector => Array.from(document.querySelectorAll(selector)).filter(visible);
      const describe = e => ({tag: e.tagName, id: e.id, classes: e.className, expanded: e.getAttribute('aria-expanded')});
      const text = e => e.innerText.trim().slice(0, 100);
      const chat = document.getElementById('chat-panel');
      const taskDocument = document.getElementById('iFrame')?.contentDocument ?? document;
      const leaveFields = taskDocument.querySelectorAll(
          '[id="leave-request:fullname"], [id="leave-request:substitute"], [id="leave-request:approver-comment"]');
      const controls = shown(['#toggle-chat-panel-command', '[id$=":actions-menu-button_button"]',
          '[id$=":switch-to-edit-mode-button"]', '[id$=":switch-to-view-mode-button"]',
          '[id$=":reset-details-settings-button"]', '[id$=":manage-column"]', '[id$=":show-filter"]',
          '[id$=":widget-configuration-button"]', '#widget-configuration-save-button'].join(','));
      const exception = document.querySelector('body.exception-body');
      const details = exception?.querySelector('.ui-dialog-content')?.textContent;
      const history = shown('td.history-note a[id*=":case-histories:case-histories:"]');
      return JSON.stringify({
        capturedAt: new Date().toISOString(),
        inFrame: window !== window.top,
        viewport: [innerWidth, innerHeight],
        ivyError: exception ? {
          status: details?.match(/([45][0-9]{2}) - /)?.[1],
          errorId: details?.match(/[0-9A-F]{16}/)?.[0],
          missingDialogId: exception.querySelector('.exception-content > p')?.textContent
              .match(/Dialog runtime '([0-9A-F]{16})' not found/)?.[1]
        } : undefined,
        focus: document.activeElement && describe(document.activeElement),
        overlays: shown('.ui-dialog, .ui-datepicker, .ui-menu-dynamic, .ui-selectonemenu-panel, .ui-autocomplete-panel')
            .slice(0, 10).map(describe),
        chat: chat && {
          active: chat.classList.contains('active'),
          contactsActive: !!chat.querySelector('.js-chat-contact-panel.active'),
          groups: chat.querySelectorAll('.js-group-chat-container .js-group-card-name').length,
          visibleGroups: shown('#chat-panel .js-group-chat-container .js-group-card-name').length
        },
        controls: controls.slice(0, 15).map(e => {
          const r = e.getBoundingClientRect();
          const target = document.elementFromPoint(r.x + r.width / 2, r.y + r.height / 2);
          return {...describe(e), disabled: e.matches(':disabled'), inViewport: !!target,
              blockedBy: target && !e.contains(target) ? describe(target) : null};
        }),
        leaveFields: Array.from(leaveFields, e => ({id: e.id, length: e.value.length,
            invalid: e.getAttribute('aria-invalid'), focused: e === taskDocument.activeElement})),
        validationErrors: taskDocument.querySelectorAll('.ui-messages-error-summary').length,
        documentRows: shown('[id$=":document-table-component:document-table_data"] tr[data-ri]').length,
        absenceRows: shown('[id$=":absence-table_data"] tr[data-ri]').length,
        permissionOptions: shown('[id$=":dashboard-permission_panel"] tr.ui-autocomplete-item').length,
        selectedPermissions: shown('[id$=":dashboard-permission"] li.ui-autocomplete-token').length,
        previewRows: shown('[id$=":task-widget-preview:dashboard-tasks_data"] tr[data-ri]').length,
        dates: shown('[id="leave-request:from_input"], [id="leave-request:to_input"]')
            .map(e => ({...describe(e), value: e.value})),
        dashboards: shown('li.menu-item-dashboard.active-menuitem a.DASHBOARD').map(text),
        dashboardVisible: shown('.js-dashboard__wrapper').length > 0,
        fullTaskListVisible: shown('.js-dashboard-tasks-container-default_task_list_dashboard_task_1').length > 0,
        taskTables: shown('[id$=":dashboard-tasks-container"]').map(e => e.id),
        expandedWidgets: shown('.grid-stack-item.expand-fullscreen').map(e => e.getAttribute('gs-id')),
        caseNote: {
          dialogs: shown('[id$=":case-histories:add-note-dialog"]').map(e => ({
            id: e.id, modal: e.getAttribute('aria-modal'), hidden: e.getAttribute('aria-hidden'),
            maskVisible: shown('[id$=":case-histories:add-note-dialog_modal"]').length > 0,
            saveDisabled: e.querySelector('button[id$=":save-add-note-command"]')?.disabled
          })),
          validationErrors: shown('[id$=":create-note-msg"] .ui-messages-error-summary').length,
          historyRows: history.length,
          recentNoteLengths: history.slice(0, 3).map(e => e.innerText.trim().length)
        },
        noteLengths: shown('textarea[id$=":note-content"]').map(e => e.value.length),
        selections: shown('.ui-selectonemenu-label').slice(0, 10).map(e => ({id: e.id, label: text(e)})),
        roles: shown('tr.role').slice(0, 30).map(row => ({
          name: row.querySelector('.role-username')?.innerText,
          users: row.querySelector('[id$=":role-assigned-users-text"]')?.innerText
        })),
        removableUsers: shown('a[id$=":delete-user-link"]:not(.ui-state-disabled)').length,
        processFilter: document.querySelector('.js-filter-process-widget-list-item')?.value.slice(0, 100),
        processNames: shown('.js-process-start-list-item-name').slice(0, 10).map(text),
        noProcesses: shown('.js-no-found-processes').length > 0,
        addNoteButtons: shown('button[id$=":add-note-command"]').length
      }, null, 2);
      """;

  static void capture(ExtensionContext context, Throwable failure) {
    if (!WebDriverRunner.hasWebDriverStarted() || Configuration.reportsFolder == null) {
      return;
    }
    var reports = Path.of(Configuration.reportsFolder);
    var test = Path.of(context.getRequiredTestClass().getName(), context.getRequiredTestMethod().getName());
    // IvyWebTest already scopes Selenide's reports folder to the current test.
    var folder = reports.endsWith(test) ? reports : reports.resolve(test);
    String name = "failure-" + Instant.now().toEpochMilli();
    try {
      Files.createDirectories(folder);
      String image = failure instanceof UIAssertionError error ? error.getScreenshot().getImage() : null;
      if (image == null) {
        // A plain Java failure has no Selenide report. Capture only the pixels, not the entire form source.
        image = Files.write(folder.resolve(name + ".png"), Selenide.screenshot(OutputType.BYTES)).toString();
      }
      System.err.println("Failure screenshot: " + image);
    } catch (IOException | RuntimeException | AssertionError e) {
      System.err.println("Cannot capture failure screenshot: " + e.getClass().getSimpleName());
    }
    try {
      String state = Selenide.executeJavaScript(UI_STATE);
      var path = folder.resolve(name + ".json");
      Files.writeString(path, state);
      System.err.println("Failure UI state: " + path);
    } catch (IOException | RuntimeException | AssertionError e) {
      System.err.println("Cannot capture failure UI state: " + e.getClass().getSimpleName());
    }
  }
}
