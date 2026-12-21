# Portal Selenium: December 20 rerun

Both builds ran revision `128608a63e` on `test/stabilize-master-2`, with two retries. Counts are **distinct test methods**, not attempts, from the Surefire XML.

| Run | Tests | Still failing after retries | Passed on retry |
| --- | ---: | ---: | ---: |
| [50646241169](https://github.com/axonivy-market/portal/actions/runs/50646241169) | 593 | 6 | 7 |
| [50688349543](https://github.com/axonivy-market/portal/actions/runs/50688349543) | 593 | 7 | 4 |

## How to rerun

Push the test changes first. In **Actions → Portal Selenium Test → Run workflow**, select the branch containing the fixes and paste one line below into **Test pattern to run**. Re-running the original jobs uses the old commit.

Eight methods that failed at least one build after retries:

```text
DashboardNavigationWidgetTest#testNavigateToHiddenDashboardUsingWidget,DashboardProcessWidgetTest#testHideExpandMode+testHideWidgetInfoIcon,FullProcessPageTest#testEditDeleteProcessIcon,LeaveRequestTest#testApproveScenario+testLeaveRequestValidation+testRejectScenario,RoleManagementTest#testAssigningUsersToExistedRole
```

All 16 methods with at least one failed attempt, including those that recovered:

```text
CaseDetailsTest#testShowRelatedCaseLinkInNote,DashboardNavigationWidgetTest#testNavigateToHiddenDashboardUsingWidget,DashboardProcessWidgetTest#testHideExpandMode+testHideWidgetInfoIcon,DashboardTaskWidgetTest#testCollapseExpandedTaskWidgetByEscapeKey+testHideExpandMode,FullProcessPageTest#testEditDeleteProcessIcon,LeaveRequestTest#testApproveScenario+testLeaveRequestValidation+testRejectScenario,MenuManagementTest#testDeleteExternalLinkMenu,PortalPermissionTest#testShowHideSystemTaskByPermission,RoleManagementTest#testAssigningUsersToExistedRole,ShowTaskNoteHistoryTest#testShowTaskNoteHistory,StickyNavigationDashboardTest#testStickyDashboardAfterStartTask,TaskWidgetTest#testDisplayTaskAndCaseCategory
```

Run the focused set twice on fresh engines. Compare first attempts as well as final results, then run the full suite: filtering tests changes their order and shared data. In particular, check whether the role test ran before the process test.

## What the failures showed

| Tests | Evidence and change to verify |
| --- | --- |
| LeaveRequestTest (3) | 16 of 18 attempts timed out closing a date picker. In the other two, the time picker blocked the approver. PrimeFaces ignores dismissal before the picker is open. Wait for `aria-expanded`, send Escape, verify the value and closed panel. |
| DashboardProcessWidgetTest (2), DashboardTaskWidgetTest (2) | The process menu was still displayed after the second click. Wait for expanded state before using it and for closure before Escape. The portal handles Escape on open menus before fullscreen widgets; whether this caused the single Escape failure is unconfirmed. |
| RoleManagementTest | Four attempts passed a null row key to a Selenide attribute comparison after deleting a member. Another read a stale role tree. Use a dedicated persisted role with one direct member, wait for the empty table, then check the live row for `No users` and `3 users`. |
| FullProcessPageTest | In both runs role management ran first. The later role snapshot shows HR with no members, and all five failed process attempts show no matching process for David. The earlier build passed only after role assignment recovered. Shared membership is the leading explanation, not proven by the screenshots alone. Preserve HR, verify the saved role, and wait for the named process or visible empty message. |
| DashboardNavigationWidgetTest, MenuManagementTest | The panels were still open with Sidebar or Process selected rather than Hidden or External Link. Use the shared dropdown helper and verify the selected label. |
| ShowTaskNoteHistoryTest | Both first attempts loaded case history without the Add Note button. The template renders it only with `TASK_CASE_ADD_NOTE`. Grant it in setup rather than depending on earlier tests. |
| StickyNavigationDashboardTest | A stale snapshot failed despite the expected dashboard being active in the DOM. Re-query the active link during the assertion. |
| PortalPermissionTest | The delayed system task was visible in the screenshot after the immediate check failed. Wait for the expected task name in the first row. |
| TaskWidgetTest | The screenshot showed the home dashboard, not the dedicated task list. Wait for the task-list widget before clicking Details. If it never appears, investigate navigation rather than increasing the timeout. |
| CaseDetailsTest | The second note was already in history while the dialog was still open. Scope the check to the note dialog and verify the text before saving. The reason it stayed open is not confirmed; check the next snapshot before considering another save. |

## What to collect

Download **artifacts** (10-day retention). Match `surefire-reports/TEST-*.xml` with `selenide/reports/<class>/<method>/failure-*.json` and the screenshot paths printed in the logs. The pre-teardown hook runs on failed test bodies with an active browser, including retries. It reuses a Selenide screenshot when present, otherwise writes a PNG. The JSON describes the current frame, focused control, overlays, dates, dropdowns, role counts, task and process UI, and note lengths. It does not dump all input values. Screenshots and existing Selenide page sources can still contain test data; share the run link rather than pasting raw artifacts publicly.
