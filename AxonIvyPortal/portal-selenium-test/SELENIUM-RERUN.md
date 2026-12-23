# Portal Selenium review and rerun

Compare `17e41a676d` (before the wait refactor) to the working tree for the whole change, or `git diff 7c570978d5 -- src_test` for this cleanup only. This guide covers the reported failures and directly edited tests, not every indirect caller of a shared page object. **Only the seven rows in section 1 needed retries in the six runs below.** They ran *before* the cleanup.

## 1. First review: seven retries by test name

Six full runs of `7c570978d5`, 593 methods each: [3300](https://github.com/axonivy-market/portal/actions/runs/50966258211) (2 retries), [3301](https://github.com/axonivy-market/portal/actions/runs/50966261747) (2), [3302](https://github.com/axonivy-market/portal/actions/runs/50966265075) (1), [3308](https://github.com/axonivy-market/portal/actions/runs/50992299844) (1), [3309](https://github.com/axonivy-market/portal/actions/runs/50992328342) (2), [3310](https://github.com/axonivy-market/portal/actions/runs/50992349949) (0). All passed eventually. Eight first attempts failed; one method failed twice across runs.

| Test and run | Observed problem | Change and reason to review |
|---|---|---|
| `TaskTemplateIFrameTest#testCustomParamsForIFrameTaskTemplate` 3300 | Reading all headers to locate Start went stale despite three immediate retries. | `TopMenuTaskWidgetPage.filterByTaskName` checks the exact task name; `TaskWidgetNewDashBoardPage.startTask` clicks that row's `:start-task` button. The Start action needs no column index. |
| `TaskTemplateIFrameTest#testTextOutIFrameChangeWithSkipTaskList` 3308 | Same stale header scan after filtering. | Use the same row button after the first name contains `Approve Investment`. Keep the original iframe text/navigation checks. For other cell reads, locate one matching header and use its `cellIndex` rather than retrying a snapshot. |
| `AbsenceTest#testEditAbsenceChangeDateAndSubstitutes` 3309 | `getAbsenceRowCount` read a detached table body before editing. | `AbsencePage.waitForAbsenceTableChange(1)` asserts a live collection of data rows, not a saved body or placeholder. The test still checks the changed period and substitutes. |
| `TaskTemplateTest#testLeaveWorkingTaskByClickingOnLogo` 3301 | The employee focus check introduced earlier timed out. Focus is not a requirement of this form. | `TaskIFrameTemplatePage.inputValue` sets Employee and Representation and checks the actual values. Remove explicit clicks, focus and redundant readiness checks. |
| `StatisticWidgetTest#testNumberChart` 3301 | Two task state cards instead of one. Both page objects read the first chart; two `.equals()` results were discarded. | Scope to the named chart and require a numeric value for its `Open` card. `Statistic.json` groups workable tasks by state, so additional states are allowed. **Running Cases** is the title, but its filter is `OPEN`. The saved page had values 5 and 13; those are not hard-coded. |
| `DashboardEditCaseWidgetTest#filterNameTest` 3302, 3309 | Add Widget did not open once; reopening Filter after Apply failed once. The snapshot does not prove why the first activation failed. | Activate Add with Enter and check its dialog. In `ComplexFilterHelper`, check visible filter content, not an inline style. Apply closes the dialog before replacing the preview: wait for closure, old preview removal and the new table header. Counts alone can repeat. Keep all six result counts: 1, 2, 0, 2, 0, 0. **Verify both transitions in CI.** |
| `SideStepTest#testSideSteps` 3300 | The direct task URL showed `Tasks - Portal` without a dashboard or task table. Cause unknown. | Use the Tasks menu from the prepared dashboard, like the companion case test. Start the task and assert two side steps once. No fallback or repeated navigation. **This does not test the direct URL.** |

After pushing, select the new revision in [Portal Selenium Test](https://github.com/axonivy-market/portal/actions/workflows/portal-selenium-test.yml). Paste this into **Test pattern to run**:

```text
AbsenceTest#testEditAbsenceChangeDateAndSubstitutes,DashboardEditCaseWidgetTest#filterNameTest,SideStepTest#testSideSteps,StatisticWidgetTest#testNumberChart,TaskTemplateIFrameTest#testCustomParamsForIFrameTaskTemplate+testTextOutIFrameChangeWithSkipTaskList,TaskTemplateTest#testLeaveWorkingTaskByClickingOnLogo
```

Then run the full suite. Filtering changes order and shared data. Check Surefire `flakyFailure` and `flakyError`, not just the final result. Re-running an old job does not pick up local changes.

## 2. Earlier failures: what is still necessary?

Evidence: [50646241169](https://github.com/axonivy-market/portal/actions/runs/50646241169), [50688349543](https://github.com/axonivy-market/portal/actions/runs/50688349543), runs 3271–3276, [3284](https://github.com/axonivy-market/portal/actions/runs/50784214850), [3285](https://github.com/axonivy-market/portal/actions/runs/50784239449) and [3288](https://github.com/axonivy-market/portal/actions/runs/50786018003). These fixes include earlier commits; a clean later run does not prove the cause.

| Test | Problem → decision and expected result |
|---|---|
| `LeaveRequestTest#testLeaveRequestValidation` | Escape could arrive before the picker opened. Wait for expanded, dismiss and check value and hidden picker. Submit once and compare the five required messages, then the invalid date-range message. No count-based retry or joined strings. |
| `LeaveRequestTest#testApproveScenario` | Picker interference and an empty approval comment. Share `openRequestForApproval` with rejection, set and check `Approved`, then select the exact approved task and verify Approval Result. No unrelated case/task widget waits before logout. |
| `LeaveRequestTest#testRejectScenario` | One missing Ivy runtime (404) after account switching; cause unconfirmed. Start from the requester's dashboard after permission setup, use Tasks, verify the rejected task and result title. No retry of the 404. |
| `CaseDetailsTest#testShowRelatedCaseLinkInNote` | Save succeeded but an opening callback reopened the empty dialog. Here focus is meaningful: PrimeFaces focuses the note field in `postShow`. Save once, require dialog and mask gone, verify the note in history before refresh. No duplicate input check. |
| `CaseDetailsTest#testDragDropWidgets` | Edit/reset controls were replaced. Check resizing enabled on Edit and disabled on Save; activate Edit/Reset by keyboard, then click the actual confirmation. Do not depend on class order or check each button twice. |
| `ChatTest#chatAddGroup` | Chat stayed inactive across account changes. Open the signed-in user's dashboard once per session, then require two visible groups for both Admin and Demo. Avoid stale page instances and a refresh. Why the toggle failed is unconfirmed. |
| `DocumentTableComponentTest#testUploadMultipleDocuments` | Only the first file was present after refresh. `uploadAndCheckPersistence` requires the count and both filenames before and after refresh, independent of order. |
| `AbsenceTest#testAddAbsenceWithSubstitutesAndPermanent` | Stale table despite correct UI. Check one real row and the permanent deputy star; deleting a deputy checks the reduced row count. |
| `RoleManagementTest#testAssigningUsersToExistedRole` | Missing row key or replaced tree; removing HR members could corrupt later tests. Use an isolated persisted role, remove its one member and verify `No users` then `3 users` on the live role row. |
| `FullProcessPageTest#testEditDeleteProcessIcon` | David saw no matching process. Loss of HR membership is plausible, not proven. Preserve HR, verify selected/saved permission and use `findTestProcess` for the named process in each view, not just the filter input. |
| `ShowTaskNoteHistoryTest#testShowTaskNoteHistory` | Missing Add Note control. Grant `TASK_CASE_ADD_NOTE` explicitly in setup; waiting cannot grant a permission. |
| `PortalPermissionTest#testShowHideSystemTaskByPermission` | Task appeared after an immediate check. Assert the task name on the live table cell. |
| `TaskPriorityChangeTest#testChangeTaskPriority` | Home dashboard instead of the task list. Verify the admin session, use Tasks and select the priority by its own menu. |
| `TaskWidgetTest#testDisplayTaskAndCaseCategory` | A home widget also matched the generic table. Require the dedicated task list before opening Details. |
| `GlobalGrowlTest#testDisplayDefaultGrowlAfterFinishTaskWithoutIFrame` | An empty Employee field triggered validation instead of completion. Retain exact input values, not the focus check that later failed in `TaskTemplateTest`. |
| `DashboardNavigationWidgetTest#testNavigateToHiddenDashboardUsingWidget` | Sidebar remained selected. `SelectOneMenu` picks Hidden within the correct panel and checks the resulting label. |
| `MenuManagementTest#testDeleteExternalLinkMenu` | Process remained selected. Use the same helper for External Link; no animation CSS wait. |
| `DashboardProcessWidgetTest#testHideExpandMode` | Menu remained open. Check its expanded state before inspecting the missing expand action and closing it. |
| `DashboardProcessWidgetTest#testHideWidgetInfoIcon` | Same menu race, not a visible info action. Keep the independent info-item assertion. |
| `DashboardProcessWidgetTest#testFilterCompactModeProcessFilterProcessNameWhenExpanded` | A closing menu could be mistaken for an open one. Share `toggleCompactModeFullscreen`, verify menu closure and fullscreen state before filtering. |
| `DashboardProcessWidgetTest#testSearchRemoveCompactModeProcessFilterWhenExpanded` | Same transition when reopening actions to clear the search. Reuse only a genuinely expanded menu. |
| `DashboardTaskWidgetTest#testHideExpandMode` | Task actions menu stayed open. Check expanded menu before the negative action assertion. |
| `DashboardTaskWidgetTest#testCollapseExpandedTaskWidgetByEscapeKey` | Escape could dismiss the action menu instead. Require the menu closed before sending Escape to the widget. |
| `DashboardTaskWidgetTest#testShowBusinessCustomFieldOnTaskWidget` | Still editing when clicking the logo. Save columns and widget, exit via configuration and navigate home. |
| `DashboardTaskWidgetFilterTest#testFilterTaskState` | Save could race a preview refresh. Use the same replacement check as the case editor, not the filter header alone. |
| `QuickSearchTest#testTaskQuickSearchStandardFields` | Manage Columns missing while the parent title had focus. Keep the editor's initial focus check before opening child controls; cause is inferred. |
| `QuickSearchTest#testCaseQuickSearchStandardFields` | Child settings missing under the same conditions. Keep the case editor focus check; remove the duplicate edit-link check. |
| `DashboardRestoreConfigurationTest#testRestorePublicDashboardToDefaultTemplate` | Permission options visible without the expected CSS class. Select the option and require its token. |
| `StickyNavigationDashboardTest#testStickyDashboardAfterAddPublicDashboard` | Same permission dropdown. Verify the token, not an animation class. |
| `StickyNavigationDashboardTest#testStickyDashboardAfterStartTask` | Active dashboard was present but a saved element was stale. Assert the live active link. |

## 3. Other direct edits: no separate failure claimed

Review these as reuse or assertion changes, not new CI incidents. Paths below are relative to [the Selenium sources](src_test/com/axonivy/portal/selenium/).

| Class / method | Why and what to check |
|---|---|
| `FullProcessPageTest#testFindProcess` | Replace the previous search term. Check the named result, then the visible empty state instead of sampling immediately. |
| `RoleManagementTest#testVisibilityForAssigningUsersAction` | A changed string could still be wrong. Check the actual transition from `1 user` to `3 users`. |
| `DocumentTableComponentTest#testUploadDocument` | One placeholder row is not one file. Require the sample filename before and after refresh. |
| `DocumentTableComponentTest#testPreviewDocument` | Same persistence check before opening Preview. Keep the PDF check. `testUploadDocumentToCustomFolder` intentionally expects an empty display folder and does not use this helper. |
| `AbsenceTest#testRemoveAbsence` | Assert one real row before deleting. |
| `AbsenceTest#testAddPastAbsenceAndToggle` | Assert one current row and two with past absences included; no second immediate count. |
| `AbsenceTest#testAdminCanViewOtherUserAbsences` | Check the selected user's one data row after switching. |
| `AbsenceTest#testAdminCanAddAbsenceForOtherUser` | Check one row in the target user's table. |
| `AbsenceTest#testAdminCanEditOtherUserAbsence` | Check one row after including past absences. |
| `AbsenceTest#testShowErrorWhenNewAbsenceOverlaps` | Require the existing absence before attempting an overlap. |

**`DashboardEditCaseWidgetTest`** — `addCaseWidget()` replaces repeated navigation and initial preview checks. `applyFilter()` owns the refresh; each test owns its expected result. `filterNameTest` is covered above.

| Method | Check preserved |
|---|---|
| `toggleFilterDialogTest` | Dialog opens and closes; closure is explicit even without a row assertion. |
| `filterCreatorTest` | 2 → 1 → 1 → 0 rows. A repeated count does not prove refresh. |
| `filterCategoryTest` | 1 → 0 → 0 rows, including repeated empty results. |
| `filterMixFieldTest` | Two cases after applying the combined filters. |
| `testCaseQueryTypeBusinessCase` | Two business cases. Keep the separate query-type update. |
| `testCaseQueryTypeSubCase` | Two initially, at least one subcase after switching. |
| `testCaseQueryTypeAll` | Two initially, at least three combined. |
| `testDefaultSortOnCaseWidget` | Existing widget, not a new one. Only an intermediate local variable was removed. |

**`DashboardEditTaskWidgetTest`** — `addTaskWidget()` replaces eight copies of navigation and initial preview setup. No additional filter-specific sleeps or retries.

| Method | Check preserved |
|---|---|
| `testFilterName` | 4 → 4 → 1; the same count can describe two previews. |
| `testFilterDate` | Four created today; the later `>= 0` check does not constrain the result count. |
| `testFilterCategory` | At least two → one → zero. |
| `testFilterMixedFields` | Combined filters applied and a fresh preview. Existing `>= 0` cannot detect incorrect results. Define deterministic fixture expectations before tightening this and the date test. |
| `testFilterResponsible` | Zero matches after exclusions. |
| `testFilterWorker` | One matching working user. |
| `testFilterBusinessCaseId` | Initially nonempty, then zero matches. |
| `testFilterTechnicalCaseId` | Initially nonempty, then zero matches. |

**`TaskTemplateIFrameTest`** — `filterByTaskName` replaces the repeated open/add/type/apply sequence. Only the two methods in section 1 had stale header failures. The remaining callers retain their scenario assertions:

| Method | Why reuse the filter |
|---|---|
| `testDefaultTaskHeaderModeShowsHeader` | Start Approve Investment before checking default controls. |
| `testLegacyTaskHeaderModeKeepsHeaderControlsFunctional` | Same task in legacy mode. |
| `testHiddenTaskHeaderModeRemovesHeaderElements` | Same task without the header. |
| `testHiddenTaskHeaderModeRemovesVerticalProcessChain` | Same task without the process chain. |
| `testVisibleTaskHeaderModeKeepsVerticalLineProcessChain` | Same task with the process chain. |
| `testNotDisplayWarningInIFrameTaskTemplate` | Start the intended task before checking warning behavior. |
| `testRedirectToApplicationHome` | Start the intended task before checking redirection. |
| `testStickyTaskList` | Keep the filter badge and persistence checks. |
| `testShowCategoryInCaseByDefaultIframe` | Use the `sale department` match rather than the first unfiltered row. |

## 4. Shared code worth reviewing once

- `common/SelectOneMenu.java`: scope by menu ID, choose a clickable option, require the panel hidden and selected label. No animation-class check. Applies also to priority, language, homepage, side steps, statistics and operator selection.
- `common/ComplexFilterHelper.java`: wait for replacement controls only when the UI rebuilds them. For task/case preview, the cached element is used **only** to detect removal, not to read the new result.
- `page/StatisticConfigurationPage.java` and `page/UserProfilePage.java`: chart color controls and notification checkboxes are replaced. Check the replacement/expected icon; tri-state changes are bounded, not unlimited clicks.
- `common/FailureDiagnostics.java`: existing failure-only screenshot/JSON capture is unchanged in this cleanup. Inspect the failing attempt's artifacts before adding another synchronization condition. No extra per-test logging or workflow changes.
