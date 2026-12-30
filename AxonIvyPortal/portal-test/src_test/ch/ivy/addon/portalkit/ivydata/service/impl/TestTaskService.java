package ch.ivy.addon.portalkit.ivydata.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.apache.commons.lang3.time.DateUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import ch.ivy.addon.portalkit.enums.PortalPermission;
import ch.ivy.addon.portalkit.enums.TaskSortField;
import ch.ivy.addon.portalkit.ivydata.searchcriteria.TaskSearchCriteria;
import ch.ivy.addon.portalkit.util.HiddenTasksCasesConfig;
import ch.ivyteam.ivy.bpm.engine.client.BpmClient;
import ch.ivyteam.ivy.bpm.engine.client.RequestBuilder;
import ch.ivyteam.ivy.bpm.engine.client.element.BpmProcess;
import ch.ivyteam.ivy.bpm.exec.client.IvyProcessTest;
import ch.ivyteam.ivy.environment.AppFixture;
import ch.ivyteam.ivy.persistence.query.QueryImpl;
import ch.ivyteam.ivy.security.IPermission;
import ch.ivyteam.ivy.security.IRole;
import ch.ivyteam.ivy.security.ISecurityContext;
import ch.ivyteam.ivy.security.IUser;
import ch.ivyteam.ivy.security.SubstitutionType;
import ch.ivyteam.ivy.security.exec.Sudo;
import ch.ivyteam.ivy.security.restricted.permission.IPermissionRepository;
import ch.ivyteam.ivy.workflow.ITask;
import ch.ivyteam.ivy.workflow.TaskState;
import ch.ivyteam.ivy.workflow.WorkflowPriority;
import ch.ivyteam.ivy.workflow.query.TaskQuery;
import ch.ivyteam.ivy.workflow.task.TaskBusinessState;

import com.axonivy.portal.components.publicapi.TaskAPI;
import com.axonivy.portal.enums.SearchScopeTaskField;

@IvyProcessTest
class TestTaskService {

  private static final BpmProcess CREATE_TASK = BpmProcess.path("com/axonivy/portal/CreateTestTask");
  private static final String OWNER = "taskOwner";
  private static final String OTHER_USER = "otherUser";
  private static final String ROLE = "taskRole";

  private final String category = "Category" + UUID.randomUUID();
  private IPermission readSystemTasks;
  private boolean isReadSystemTasksCreated;

  @BeforeEach
  void login(AppFixture fixture) {
    findOrCreateUser(OWNER);
    findOrCreateUser(OTHER_USER);
    fixture.loginUser("demo");
    String name = PortalPermission.SYSTEM_TASK_READ_ALL.getValue();
    readSystemTasks = Sudo.get(() -> IPermissionRepository.instance().findByName(name));
    isReadSystemTasksCreated = readSystemTasks == null;
    if (isReadSystemTasksCreated) {
      readSystemTasks = Sudo.get(() -> IPermissionRepository.instance().create(name));
    }
  }

  @AfterEach
  void cleanUp() {
    for (String name : List.of(OWNER, OTHER_USER)) {
      setPermission(readSystemTasks, findOrCreateUser(name), false);
    }
    if (isReadSystemTasksCreated) {
      Sudo.run(() -> IPermissionRepository.instance().delete(readSystemTasks));
    }
    Sudo.run(() -> {
      IUser colleague = findOrCreateUser(OTHER_USER);
      List.copyOf(colleague.getSubstitutes()).forEach(colleague::deleteSubstitute);
      List.copyOf(colleague.getAbsences()).forEach(colleague::deleteAbsence);
      var roles = ISecurityContext.current().roles();
      if (roles.find(ROLE) != null) {
        roles.delete(ROLE);
      }
    });
  }

  @Test
  void findTasksByCriteria_returnsOnlyTasksOfTheCurrentUser(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Own task", category, OWNER);
    createTask(bpmClient, "Foreign task", category, OTHER_USER);
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 0, 10)).extracting(ITask::getName)
        .containsExactly("Own task");
  }

  @Test
  void findTasksByCriteria_returnsTasksOfAllUsersForAnAdminQuery(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Own task", category, OWNER);
    createTask(bpmClient, "Foreign task", category, OTHER_USER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setAdminQuery(true);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName)
        .containsExactlyInAnyOrder("Own task", "Foreign task");
  }

  @Test
  void findTasksByCriteria_returnsTheRequestedPage(BpmClient bpmClient, AppFixture fixture) {
    for (String name : List.of("Task C", "Task A", "Task B")) {
      createTask(bpmClient, name, category, OWNER);
    }
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setSortField(TaskSortField.NAME.name());

    assertThat(findTasksByCriteria(criteria, 0, 2)).extracting(ITask::getName).containsExactly("Task A", "Task B");
    assertThat(findTasksByCriteria(criteria, 2, 2)).extracting(ITask::getName).containsExactly("Task C");
  }

  @Test
  void findTasksByCriteria_returnsTheSameTasksForPagesTooLargeToEagerlyFetch(BpmClient bpmClient,
      AppFixture fixture) {
    createTask(bpmClient, "Task A", category, OWNER);
    createTask(bpmClient, "Task B", category, OWNER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setSortField(TaskSortField.NAME.name());

    assertThat(findTasksByCriteria(criteria, 0, 1001)).extracting(ITask::getName).containsExactly("Task A", "Task B");
  }

  @ParameterizedTest(name = "hidden tasks excluded {0}")
  @CsvSource({"true, Visible task", "false, 'Visible task,Hidden task'"})
  void findTasksByCriteria_excludesHiddenTasksOnlyWhenConfigured(boolean isHiddenExcluded, String expectedNames,
      BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Visible task", category, OWNER);
    hide(createTask(bpmClient, "Hidden task", category, OWNER));
    fixture.var(HiddenTasksCasesConfig.PORTAL_HIDDEN_TASK_CASE_EXCLUDED, String.valueOf(isHiddenExcluded));
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 0, 10)).extracting(ITask::getName)
        .containsExactlyInAnyOrder(expectedNames.split(","));
  }

  @ParameterizedTest(name = "may read system tasks {0}")
  @CsvSource({"true, 1", "false, 0"})
  void findTasksByCriteria_returnsSystemTasksOnlyWithPermission(boolean canReadSystemTasks, int expectedCount,
      BpmClient bpmClient, AppFixture fixture) {
    ITask systemTask = createTaskFinishedBySystem(bpmClient);
    setPermission(readSystemTasks, findOrCreateUser(OWNER), canReadSystemTasks);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = new TaskSearchCriteria();
    criteria.setTaskId(systemTask.getId());
    criteria.setAdminQuery(true);

    assertThat(findTasksByCriteria(criteria, 0, 10)).hasSize(expectedCount);
  }

  @Test
  void findTasksByCriteria_excludesHiddenTasksAlsoForAnAdminQuery(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Visible task", category, OTHER_USER);
    hide(createTask(bpmClient, "Hidden task", category, OTHER_USER));
    fixture.var(HiddenTasksCasesConfig.PORTAL_HIDDEN_TASK_CASE_EXCLUDED, "true");
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setAdminQuery(true);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Visible task");
  }

  @ParameterizedTest(name = "may read system tasks {0}")
  @CsvSource({"true, 1", "false, 0"})
  void findTasksByCriteria_returnsOwnTasksFinishedBySystemOnlyWithPermission(boolean canReadSystemTasks,
      int expectedCount, BpmClient bpmClient, AppFixture fixture) {
    ITask systemTask = createTaskFinishedBySystem(bpmClient);
    Sudo.run(() -> systemTask.responsibles().set(findOrCreateUser(OWNER)));
    setPermission(readSystemTasks, findOrCreateUser(OWNER), canReadSystemTasks);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = new TaskSearchCriteria();
    criteria.setTaskId(systemTask.getId());

    assertThat(findTasksByCriteria(criteria, 0, 10)).hasSize(expectedCount);
  }

  @Test
  void findTasksByCriteria_returnsTasksOfTheRolesOfTheCurrentUser(BpmClient bpmClient, AppFixture fixture) {
    ITask task = createTask(bpmClient, "Role task", category, OTHER_USER);
    Sudo.run(() -> {
      IRole role = ISecurityContext.current().roles().create(ROLE);
      findOrCreateUser(OWNER).addRole(role);
      task.responsibles().set(role);
    });
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 0, 10)).extracting(ITask::getName)
        .containsExactly("Role task");
  }

  @Test
  void findTasksByCriteria_returnsTasksTheCurrentUserAlreadyFinished(BpmClient bpmClient, AppFixture fixture) {
    finish(bpmClient, createTask(bpmClient, "Finished task", category, OWNER));
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 0, 10))
        .extracting(ITask::getName, ITask::getBusinessState)
        .containsExactly(tuple("Finished task", TaskBusinessState.DONE));
  }

  @ParameterizedTest(name = "count {0} returns {1} of 2 tasks")
  @CsvSource({"0, 0", "1, 1", "-1, 2"})
  void findTasksByCriteria_limitsTheResultToTheCount(int count, int expectedSize, BpmClient bpmClient,
      AppFixture fixture) {
    createTask(bpmClient, "Task A", category, OWNER);
    createTask(bpmClient, "Task B", category, OWNER);
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 0, count)).hasSize(expectedSize);
  }

  @Test
  void findTasksByCriteria_returnsNothingBeyondTheLastTask(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Task A", category, OWNER);
    createTask(bpmClient, "Task B", category, OWNER);
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 1, 10)).hasSize(1);
    assertThat(findTasksByCriteria(criteriaForCategory(category), 2, 10)).isEmpty();
  }

  @Test
  void findTasksByCriteria_rejectsANegativeStartIndex() {
    TaskSearchCriteria criteria = criteriaForCategory(category);

    assertThatThrownBy(() -> findTasksByCriteria(criteria, -1, 10)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void findTasksByCriteria_rejectsNullCriteria() {
    assertThatThrownBy(() -> findTasksByCriteria(null, 0, 10)).isInstanceOf(NullPointerException.class);
  }

  @ParameterizedTest(name = "count {0} eagerly fetches: {1}")
  @CsvSource({"-1, false", "0, false", "1, true", "1000, true", "1001, false"})
  void findTasksByCriteria_eagerlyFetchesOnlyForPagesOfUpTo1000Tasks(int count, boolean isFetched) {
    TaskQuery query = captureExecutedQuery(criteriaForCategory(category), count);

    assertThat(!eagerFetches(query).isEmpty()).isEqualTo(isFetched);
  }

  @ParameterizedTest(name = "column {0}")
  @EnumSource(value = TaskSortField.class,
      names = {"NAME", "ACTIVATOR", "CATEGORY", "TECHNICAL_CASE_ID", "BUSINESS_CASE_ID", "ID"})
  void findTasksByCriteria_eagerlyFetchesTheDataOfTheRequestedColumn(TaskSortField column) {
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setColumns(List.of(column.name()));
    TaskQuery expected = TaskQuery.create();
    switch (column) {
      case NAME -> expected.eagerlyFetch().tasks().nameAndDescription();
      case ACTIVATOR -> expected.eagerlyFetch().tasks().responsibles();
      case CATEGORY, TECHNICAL_CASE_ID -> expected.eagerlyFetch().cases().data();
      case BUSINESS_CASE_ID -> expected.eagerlyFetch().businessCases().data();
      default -> {
      }
    }

    assertThat(eagerFetches(captureExecutedQuery(criteria, 10))).containsExactlyElementsOf(eagerFetches(expected));
  }

  @Test
  void findTasksByCriteria_returnsTasksOfTheCategoryAndItsSubCategories(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Top", "Branch", OWNER);
    createTask(bpmClient, "Sub", "Branch/Leaf", OWNER);
    createTask(bpmClient, "Elsewhere", "Elsewhere", OWNER);
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory("Branch"), 0, 10)).extracting(ITask::getName)
        .containsExactlyInAnyOrder("Top", "Sub");
  }

  @Test
  void findTasksByCriteria_ignoresABlankCategory(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "BlankCategoryMarker", "AnyCategory", OWNER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory("  ");
    criteria.setKeyword("BlankCategoryMarker");

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("BlankCategoryMarker");
  }

  @Test
  void findTasksByCriteria_findsTheKeywordInTheNameIgnoringCaseAndOuterSpaces(BpmClient bpmClient,
      AppFixture fixture) {
    createTask(bpmClient, "Vacation Request", category, OWNER);
    createTask(bpmClient, "Travel Request", category, OWNER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setKeyword("  vACATion  ");

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Vacation Request");
  }

  @Test
  void findTasksByCriteria_findsTheKeywordInTheDescription(BpmClient bpmClient, AppFixture fixture) {
    describe(createTask(bpmClient, "Described", category, OWNER), "Contains a Zebra inside");
    createTask(bpmClient, "Plain", category, OWNER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setKeyword("zebra");

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Described");
  }

  @ParameterizedTest(name = "global search {0}")
  @ValueSource(booleans = {false, true})
  void findTasksByCriteria_findsATaskByANumericKeywordAsItsId(boolean isGlobalSearch, BpmClient bpmClient,
      AppFixture fixture) {
    createTask(bpmClient, "Older", category, OWNER);
    ITask newer = createTask(bpmClient, "Newer", category, OWNER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setGlobalSearch(isGlobalSearch);
    criteria.setKeyword(" " + newer.getId() + " ");

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Newer");
  }

  @ParameterizedTest(name = "global search in {0}")
  @MethodSource("searchScopes")
  void findTasksByCriteria_searchesOnlyTheScopeFieldsInAGlobalSearch(List<SearchScopeTaskField> scope,
      List<String> expectedNames, BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Owl by name", category, OWNER);
    describe(createTask(bpmClient, "Described", category, OWNER), "owl inside");
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setGlobalSearch(true);
    criteria.setSearchScopeTaskFields(scope);
    criteria.setKeyword("owl");

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName)
        .containsExactlyInAnyOrderElementsOf(expectedNames);
  }

  @ParameterizedTest(name = "states {0}, business states {1}")
  @MethodSource("stateFilters")
  void findTasksByCriteria_filtersByStateAndBusinessState(List<TaskState> states,
      List<TaskBusinessState> businessStates, List<String> expectedNames, BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Open", category, OWNER);
    finish(bpmClient, createTask(bpmClient, "Done", category, OWNER));
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setIncludedStates(states);
    criteria.setIncludedBusinessStates(businessStates);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName)
        .containsExactlyInAnyOrderElementsOf(expectedNames);
  }

  @Test
  void findTasksByCriteria_looksUpATaskByIdIgnoringTheOtherFilters(BpmClient bpmClient, AppFixture fixture) {
    ITask wanted = createTask(bpmClient, "Wanted", "IdWanted", OWNER);
    ITask other = createTask(bpmClient, "Other", "IdOther", OWNER);
    Long otherCaseId = Sudo.get(() -> other.getCase().getId());
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory("IdOther");
    criteria.setKeyword("matches no task");
    criteria.setCaseId(otherCaseId);
    criteria.setTaskId(wanted.getId());

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Wanted");
  }

  @Test
  void findTasksByCriteria_appliesVisibilityAndStateFiltersToALookUpById(BpmClient bpmClient, AppFixture fixture) {
    ITask own = createTask(bpmClient, "Own task", category, OWNER);
    ITask foreign = createTask(bpmClient, "Foreign task", category, OTHER_USER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = new TaskSearchCriteria();

    criteria.setTaskId(foreign.getId());
    assertThat(findTasksByCriteria(criteria, 0, 10)).isEmpty();

    criteria.setTaskId(own.getId());
    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Own task");

    criteria.setIncludedStates(List.of(TaskState.DONE));
    assertThat(findTasksByCriteria(criteria, 0, 10)).isEmpty();
  }

  @Test
  void findTasksByCriteria_treatsTaskIdAndCaseIdZeroAsNotSet(BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Own task", category, OWNER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setTaskId(0L);
    criteria.setCaseId(0L);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Own task");
  }

  @ParameterizedTest(name = "by business case {0}, case of the second task {1}")
  @CsvSource({"false, false, First", "true, false, 'First,Second'", "true, true, Second"})
  void findTasksByCriteria_filtersByCaseOrBusinessCase(boolean isByBusinessCase, boolean isSecondCase,
      String expectedNames, BpmClient bpmClient, AppFixture fixture) {
    ITask first = createTask(bpmClient, "First", category, OWNER);
    ITask second = createTask(bpmClient, "Second", category, OWNER);
    createTask(bpmClient, "Unrelated", category, OWNER);
    Long caseId = Sudo.get(() -> {
      second.getCase().attachToBusinessCase(first.getCase().getBusinessCase().getId());
      return (isSecondCase ? second : first).getCase().getId();
    });
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setCaseId(caseId);
    criteria.setQueryByBusinessCaseId(isByBusinessCase);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName)
        .containsExactlyInAnyOrder(expectedNames.split(","));
  }

  @Test
  void findTasksByCriteria_narrowsByACustomQueryWithoutWideningVisibility(BpmClient bpmClient,
      AppFixture fixture) {
    createTask(bpmClient, "Own A", category, OWNER);
    createTask(bpmClient, "Own B", category, OWNER);
    createTask(bpmClient, "Foreign", category, OTHER_USER);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setCustomTaskQuery(TaskQuery.create().where().name().isEqual("Own A").or().name().isEqual("Foreign"));

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Own A");
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"task id", "case id", "new query created"})
  void findTasksByCriteria_dropsTheCustomQueryWhenANewQueryIsNeeded(String trigger, BpmClient bpmClient,
      AppFixture fixture) {
    ITask task = createTask(bpmClient, "Own task", category, OWNER);
    Long caseId = Sudo.get(() -> task.getCase().getId());
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setCustomTaskQuery(TaskQuery.create().where().name().isEqual("Nothing"));
    switch (trigger) {
      case "task id" -> criteria.setTaskId(task.getId());
      case "case id" -> criteria.setCaseId(caseId);
      default -> criteria.setNewQueryCreated(true);
    }

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName).containsExactly("Own task");
  }

  @ParameterizedTest(name = "{0} descending {1} global search {2}")
  @CsvSource({
      "NAME, false, false, 'A,B,C'", "NAME, true, false, 'C,B,A'", "name, false, false, 'A,B,C'",
      "PRIORITY, false, false, 'B,A,C'", "PRIORITY, true, false, 'C,A,B'",
      "ID, false, false, 'C,A,B'", "ID, true, false, 'B,A,C'",
      "CREATION_TIME, false, false, 'C,A,B'", "CREATION_TIME, true, false, 'B,A,C'",
      "BUSINESS_CASE_ID, false, false, 'C,A,B'", "BUSINESS_CASE_ID, true, false, 'B,A,C'",
      "businessCaseId, true, false, 'B,A,C'",
      "TECHNICAL_CASE_ID, false, false, 'C,A,B'", "TECHNICAL_CASE_ID, true, false, 'B,A,C'",
      "technicalCaseId, true, false, 'B,A,C'",
      "EXPIRY_TIME, false, false, 'A,C,B'", "EXPIRY_TIME, true, false, 'B,C,A'",
      "EXPIRY_TIME, false, true, 'B,A,C'", "EXPIRY_TIME, true, true, 'C,A,B'",
      "COMPLETED_ON, false, false, 'B,A,C'", "COMPLETED_ON, true, false, 'C,A,B'"})
  void findTasksByCriteria_sortsByTheSortField(String sortField, boolean isDescending, boolean isGlobalSearch,
      String expectedNames, BpmClient bpmClient, AppFixture fixture) {
    ITask taskC = createTask(bpmClient, "C", category, OWNER);
    ITask taskA = createTask(bpmClient, "A", category, OWNER);
    ITask taskB = createTask(bpmClient, "B", category, OWNER);
    Sudo.run(() -> {
      taskA.setOriginalPriority(WorkflowPriority.HIGH);
      taskB.setOriginalPriority(WorkflowPriority.EXCEPTION);
      taskC.setOriginalPriority(WorkflowPriority.LOW);
      taskA.setExpiryTimestamp(DateUtils.addDays(new Date(), 1));
      taskC.setExpiryTimestamp(DateUtils.addDays(new Date(), 2));
    });
    finish(bpmClient, taskB);
    finish(bpmClient, taskA);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setSortField(sortField);
    criteria.setSortDescending(isDescending);
    criteria.setGlobalSearch(isGlobalSearch);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName)
        .containsExactly(expectedNames.split(","));
  }

  @ParameterizedTest(name = "descending {0}")
  @CsvSource({"false, 'Open,Done'", "true, 'Done,Open'"})
  void findTasksByCriteria_sortsByState(boolean isDescending, String expectedNames, BpmClient bpmClient,
      AppFixture fixture) {
    ITask done = createTask(bpmClient, "Done", category, OWNER);
    createTask(bpmClient, "Open", category, OWNER);
    finish(bpmClient, done);
    fixture.loginUser(OWNER);
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setSortField(TaskSortField.STATE.name());
    criteria.setSortDescending(isDescending);

    assertThat(findTasksByCriteria(criteria, 0, 10)).extracting(ITask::getName)
        .containsExactly(expectedNames.split(","));
  }

  @ParameterizedTest(name = "sorting on {0}, sort field {1}")
  @CsvSource({"true, NAME, true", "false, NAME, false", "true, , false"})
  void findTasksByCriteria_ordersTheResultOnlyWhenSortingIsAskedFor(boolean isSorted, String sortField,
      boolean isOrdered) {
    TaskSearchCriteria criteria = criteriaForCategory(category);
    criteria.setSorted(isSorted);
    criteria.setSortField(sortField);

    assertThat(captureExecutedQuery(criteria, 10).toString().contains("ORDER BY")).isEqualTo(isOrdered);
  }

  @ParameterizedTest(name = "substitution {0}, colleague absent {1}")
  @CsvSource({"ON_ABSENCE, true, 1", "ON_ABSENCE, false, 0", "PERMANENT, false, 1"})
  void findTasksByCriteria_returnsTasksOfAColleagueTheCurrentUserSubstitutes(SubstitutionType type,
      boolean isAbsent, int expectedCount, BpmClient bpmClient, AppFixture fixture) {
    createTask(bpmClient, "Colleague task", category, OTHER_USER);
    Sudo.run(() -> {
      findOrCreateUser(OTHER_USER).createSubstitute(findOrCreateUser(OWNER), "cover", type);
      if (isAbsent) {
        findOrCreateUser(OTHER_USER).createAbsence(DateUtils.addDays(new Date(), -1),
            DateUtils.addDays(new Date(), 1), "away");
      }
    });
    fixture.loginUser(OWNER);

    assertThat(findTasksByCriteria(criteriaForCategory(category), 0, 10)).hasSize(expectedCount);
  }

  private static TaskSearchCriteria criteriaForCategory(String category) {
    TaskSearchCriteria criteria = new TaskSearchCriteria();
    criteria.setColumns(Stream.of(TaskSortField.values()).map(Enum::name).toList());
    criteria.setCategory(category);
    return criteria;
  }

  private static List<ITask> findTasksByCriteria(TaskSearchCriteria criteria, int startIndex, int count) {
    return TaskService.newInstance().findTasksByCriteria(criteria, startIndex, count).getTasks();
  }

  static Stream<Arguments> searchScopes() {
    return Stream.of(
        Arguments.of(List.of(SearchScopeTaskField.NAME), List.of("Owl by name")),
        Arguments.of(List.of(SearchScopeTaskField.DESCRIPTION), List.of("Described")),
        Arguments.of(List.of(SearchScopeTaskField.NAME, SearchScopeTaskField.DESCRIPTION),
            List.of("Owl by name", "Described")),
        Arguments.of(List.of(), List.of()),
        Arguments.of(null, List.of()));
  }

  static Stream<Arguments> stateFilters() {
    return Stream.of(
        Arguments.of(null, null, List.of("Open", "Done")),
        Arguments.of(List.of(TaskState.DONE), null, List.of("Done")),
        Arguments.of(null, List.of(TaskBusinessState.OPEN), List.of("Open")),
        Arguments.of(List.of(TaskState.SUSPENDED), List.of(TaskBusinessState.DONE), List.of()));
  }

  private static TaskQuery captureExecutedQuery(TaskSearchCriteria criteria, int count) {
    List<TaskQuery> queries = new ArrayList<>();
    new TaskService() {
      @Override
      protected List<ITask> executeTaskQuery(TaskQuery query, Integer startIndex, Integer size) {
        queries.add(query);
        return super.executeTaskQuery(query, startIndex, size);
      }
    }.findTasksByCriteria(criteria, 0, count);
    return queries.get(0);
  }

  private static List<Object> eagerFetches(TaskQuery query) {
    return List.copyOf(((QueryImpl<?>) query).toPersistentQuery().getEagerlyFetchHints());
  }

  private ITask createTaskFinishedBySystem(BpmClient bpmClient) {
    return Sudo.get(() -> startCreateTask(bpmClient, "Task", category, OTHER_USER).as().systemUser().execute()
        .workflow().executedTask());
  }

  private static void finish(BpmClient bpmClient, ITask task) {
    bpmClient.start().task(task).as().user(OWNER).execute();
  }

  private static void describe(ITask task, String description) {
    Sudo.run(() -> task.setDescription(description));
  }

  private static ITask createTask(BpmClient bpmClient, String name, String category, String responsible) {
    return startCreateTask(bpmClient, name, category, responsible).execute().workflow().anyActiveTask()
        .orElseThrow();
  }

  private static RequestBuilder startCreateTask(BpmClient bpmClient, String name, String category,
      String responsible) {
    return bpmClient.start().process(CREATE_TASK.elementName("start"))
        .withParam("name", name)
        .withParam("category", category)
        .withParam("responsible", responsible);
  }

  private static void hide(ITask task) {
    Sudo.run(() -> TaskAPI.setHidePropertyToHideInPortal(task));
  }

  private static void setPermission(IPermission permission, IUser user, boolean isGranted) {
    Sudo.run(() -> {
      var descriptor = ISecurityContext.current().securityDescriptor();
      if (isGranted) {
        descriptor.grantPermission(permission, user);
      } else {
        descriptor.ungrantPermission(permission, user);
      }
    });
  }

  private static IUser findOrCreateUser(String name) {
    return Sudo.get(() -> {
      var users = ISecurityContext.current().users();
      IUser user = users.find(name);
      return user != null ? user : users.create(name);
    });
  }
}
