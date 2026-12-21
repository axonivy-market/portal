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
      return JSON.stringify({
        capturedAt: new Date().toISOString(),
        inFrame: window !== window.top,
        viewport: [innerWidth, innerHeight],
        focus: document.activeElement && describe(document.activeElement),
        overlays: shown('.ui-dialog, .ui-datepicker, .ui-menu-dynamic, .ui-selectonemenu-panel, .ui-autocomplete-panel')
            .slice(0, 10).map(describe),
        dates: shown('[id="leave-request:from_input"], [id="leave-request:to_input"]')
            .map(e => ({...describe(e), value: e.value})),
        dashboards: shown('li.menu-item-dashboard.active-menuitem a.DASHBOARD').map(text),
        taskTables: shown('[id$=":dashboard-tasks-container"]').map(e => e.id),
        expandedWidgets: shown('.grid-stack-item.expand-fullscreen').map(e => e.getAttribute('gs-id')),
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
    var folder = Path.of(Configuration.reportsFolder, context.getRequiredTestClass().getName(),
        context.getRequiredTestMethod().getName());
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
