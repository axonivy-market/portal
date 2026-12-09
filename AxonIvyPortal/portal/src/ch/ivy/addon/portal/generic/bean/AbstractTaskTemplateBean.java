package ch.ivy.addon.portal.generic.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import ch.ivy.addon.portal.generic.navigation.PortalNavigator;
import ch.ivy.addon.portalkit.enums.AdditionalProperty;
import ch.ivy.addon.portalkit.ivydata.service.impl.CaseService;
import ch.ivy.addon.portalkit.util.TaskUtils;
import ch.ivy.addon.portalkit.util.UrlUtils;
import ch.ivy.addon.portalkit.util.UserUtils;
import ch.ivyteam.ivy.casemap.runtime.ICaseMapService;
import ch.ivyteam.ivy.casemap.runtime.model.ICaseMap;
import ch.ivyteam.ivy.casemap.runtime.model.IStage;
import ch.ivyteam.ivy.casemap.runtime.model.IStartableSideStep;
import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.security.ISecurityContext;
import ch.ivyteam.ivy.security.IUser;
import ch.ivyteam.ivy.security.exec.Sudo;
import ch.ivyteam.ivy.security.query.UserQuery;
import ch.ivyteam.ivy.workflow.ICase;
import ch.ivyteam.ivy.workflow.ITask;
import jakarta.faces.context.FacesContext;

public abstract class AbstractTaskTemplateBean implements Serializable {
  private static final long serialVersionUID = 1L;

  protected List<IStartableSideStep> sideStepList;
  protected IStartableSideStep selectedSideStep;
  protected String caseDetailsLink;
  protected ITask task;
  protected ITask currentTask;
  private Long stageCaseId;
  private Long stageTaskId;
  private List<IStage> headerStages = Collections.emptyList();
  private int headerStageIndex = -1;
  private Long viewableCaseId;
  private boolean caseViewable;

  public List<IStartableSideStep> getSideStepList() {
    return sideStepList;
  }

  public void setSelectedSideStep(IStartableSideStep selectedSideStep) {
    this.selectedSideStep = selectedSideStep;
  }

  public void startSideStep(ITask task) {
    TaskUtils.resetTask(task);
    String link = UrlUtils.formatLinkWithEmbedInFrameParam(selectedSideStep.getStartLink().getRelativeEncoded());
    PortalNavigator.redirect(link);
  }

  public void loadSideStepList(ICase iCase) {
    if (iCase == null) {
      sideStepList = null;
      return;
    }
    if (sideStepList == null || isSkippingTaskList()) {
      sideStepList = generateSideStepList(iCase);
    }
    currentTask = task;
  }

  public List<IStartableSideStep> generateSideStepList(ICase iCase) {
    if (iCase == null) {
      return Collections.emptyList();
    }
    ICaseMapService caseMapService =
        ICaseMapService.current().getCaseMapService(iCase.getBusinessCase(),
            Ivy.session().getSessionUser().getUserToken());
    List<IStartableSideStep> sideSteps = caseMapService.findStartableSideSteps();
    sortSideStepsByName(sideSteps);
    return sideSteps;
  }

  private boolean isSkippingTaskList() {
    return task != null && currentTask != null && currentTask.getId() != task.getId();
  }

  public static String getUserByUsernameAndExternalName(String username, String externalId) {
    if (StringUtils.isBlank(username)) {
      return "";
    }

    return Sudo.get(() -> {
      IUser user = UserUtils.findUserByUsername(username);
      if (user == null) {
        UserQuery query = ISecurityContext.current().users().query();
        query.where().externalId().isEqual(externalId);
        user = query.executor().firstResult();
      }
      return user == null ? "" : UserUtils.getFullName(user);
    });
  }

  public static IUser getUserByUsernameAndExternalId(String username, String externalId) {
    if (StringUtils.isBlank(username)) {
      return null;
    }
    return Sudo.get(() -> {
      IUser user = UserUtils.findUserByUsername(username);
      if (user == null) {
        UserQuery query = ISecurityContext.current().users().query();
        query.where().externalId().isEqual(externalId);
        user = query.executor().firstResult();
      }
      return user;
    });
  }

  /**
   * @deprecated use {@link #loadSideStepList(ICase)} and {@link #getSideStepList()} instead.
   */
  @Deprecated
  public boolean checkSideStepsEnabled(ICase iCase) {
    loadSideStepList(iCase);
    return CollectionUtils.isNotEmpty(sideStepList);
  }

  private void sortSideStepsByName(List<IStartableSideStep> sideSteps) {
    sideSteps.sort((s1, s2) -> s1.getName().compareTo(s2.getName()));
  }

  public List<IStage> getStagesBaseOnCurrentStage(ICase iCase, List<String> processSteps) {
    if (iCase == null || CollectionUtils.isNotEmpty(processSteps)) {
      return Collections.emptyList();
    }
    loadStages(iCase);
    return headerStages;
  }

  public int getIndexOfCurrentStage(ICase iCase) {
    if (iCase == null) {
      return -1;
    }
    loadStages(iCase);
    return headerStageIndex;
  }

  private void loadStages(ICase iCase) {
    Long taskId = task == null ? null : task.getId();
    if (stageTaskId == null) {
      stageTaskId = taskId;
    }
    boolean isSameCase = Objects.equals(stageCaseId, iCase.getId());
    boolean isSameTask = taskId == null || taskId.equals(stageTaskId);
    if (isSameCase && isSameTask) {
      return;
    }
    stageCaseId = iCase.getId();
    stageTaskId = taskId;
    queryStages(iCase);
  }

  private void queryStages(ICase iCase) {
    headerStages = Collections.emptyList();
    headerStageIndex = -1;

    ICaseMapService caseMapService = getCaseMapService(iCase);
    ICaseMap caseMap = caseMapService.find().current();
    if (caseMap == null) {
      return;
    }
    List<IStage> stages = caseMap.getStages();
    headerStageIndex = stages.indexOf(caseMapService.findCurrentStage());
    // if current stage is in the main flow, do not display secondary flow
    int firstTerminatingStageIndex = getFirstTerminatingStageIndex(stages);
    if (firstTerminatingStageIndex >= headerStageIndex) {
      stages = new ArrayList<>(stages.subList(0, firstTerminatingStageIndex + 1));
    }
    headerStages = stages;
  }

  public boolean isCaseViewable(ICase iCase) {
    if (iCase == null) {
      return false;
    }
    if (!Objects.equals(viewableCaseId, iCase.getId())) {
      viewableCaseId = iCase.getId();
      boolean isHidden = iCase.customFields().stringField(AdditionalProperty.HIDE.toString()).isPresent();
      caseViewable = !isHidden && CaseService.newInstance().isCaseAccessible(iCase.uuid());
    }
    return caseViewable;
  }

  private ICaseMapService getCaseMapService(ICase wfCase) {
    return Ivy.get(ICaseMapService.class).getCaseMapService(wfCase.getBusinessCase());
  }

  private int getFirstTerminatingStageIndex(List<IStage> stages) {
    int counter = 0;
    for (IStage stage : stages) {
      if (stage.isTerminating()) {
        return counter;
      }
      counter++;
    }
    return -1;
  }

  public void generateCaseDetailInFrame(ICase currentCase) {
    setCaseDetailsLink(PortalNavigator.buildPortalCaseDetailInFrameUrl(currentCase != null ? currentCase.uuid() : ""));
  }

  public Long getIntervalForPollingWhenOpenCaseDetails() {
    Long timeoutInMinute = Long.valueOf(FacesContext.getCurrentInstance().getExternalContext().getSessionMaxInactiveInterval() / 60);
    // interval value should be one minute and 5 seconds before client side timeout to hide Extend session dialog
    Long intervalValue = (timeoutInMinute - 1)*60 - 5;
    return intervalValue < 0 ? null : intervalValue;
  }

  public String getCaseDetailsLink() {
    return caseDetailsLink;
  }

  public void setCaseDetailsLink(String caseDetailsLink) {
    this.caseDetailsLink = caseDetailsLink;
  }

  public ITask getTask() {
    return task;
  }

  public void setTask(ITask task) {
    this.task = task;
  }

  public void doNothing() {
  }
}
