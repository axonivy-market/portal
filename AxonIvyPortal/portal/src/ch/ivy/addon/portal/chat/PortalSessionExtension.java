package ch.ivy.addon.portal.chat;

import static ch.ivy.addon.portal.chat.ChatReferencesContainer.app;
import static ch.ivy.addon.portal.chat.ChatReferencesContainer.getChatService;
import static ch.ivy.addon.portal.chat.ChatReferencesContainer.wf;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

import ch.ivyteam.ivy.persistence.IPersistentTransaction;
import ch.ivyteam.ivy.persistence.PersistencyException;
import ch.ivyteam.ivy.request.async.IvyAsyncExecutor;
import ch.ivyteam.ivy.security.ISecurityManager;
import ch.ivyteam.ivy.security.ISession;
import ch.ivyteam.ivy.security.ISessionExtension;
import ch.ivyteam.ivy.security.exec.Sudo;
import ch.ivyteam.log.Logger;

public final class PortalSessionExtension implements ISessionExtension {
  private static final String GENERATION_ID = UUID.randomUUID().toString();
  private static PortalSessionExtension instance;
  private IvyAsyncExecutor asyncExecutor;

  private PortalSessionExtension() {
    asyncExecutor = IvyAsyncExecutor.create();
  }

  public static PortalSessionExtension getInstance() {
    if (instance == null) {
      instance = new PortalSessionExtension();
    }
    return instance;
  }

  public static void install() {
    System.setProperty(generationProperty(), GENERATION_ID);
    ISecurityManager.instance().addSessionExtension(getInstance());
  }

  public static void uninstall() {
    ISecurityManager.instance().removeSessionExtension(getInstance());
  }

  @Override
  public void createSession(ISession session, IPersistentTransaction transaction) throws PersistencyException {
    // this method is called when new session is created, e.g.
    // - After session is timed out, access ivy engine again.
    // - Open incognito browser window then access ivy engine
    // this is unrelated to login user, it is related to session of browser.
  }

  @Override
  public void destroySession(ISession session, IPersistentTransaction transaction) {
    // this method is called when session timed out
    if (isSessionExtensionObsolete()) {
      uninstall();
      return;
    }
    try {
      executeWithIvyContext(() -> {
        if (isSessionExtensionObsolete()) {
          return null;
        }
        if (chatService() != null && !session.getHttpSessionIdentifiers().isEmpty()
            && isLastSessionBoundToUser(session)) {
          chatService().handleUserOffline(session.getSessionUserName());
          ConcurrentChatUtils.removePortalChatResponseHistory(session.getSessionUserName());
        }
        return null;
      });
    } catch (Exception e) {
      Logger.getLogger(PortalSessionExtension.class).error("PortalSessionExtension destroySession", e);
    }
  }

  @Override
  public void logoutSession(ISession session, IPersistentTransaction transaction, long currentTaskId) {
    // this method is called when user logged out
    if (isSessionExtensionObsolete()) {
      uninstall();
      return;
    }
    try {
      executeWithIvyContext(() -> {
        if (isSessionExtensionObsolete()) {
          return null;
        }
        if (chatService() != null && isLastSessionBoundToUser(session)) {
          chatService().handleUserOffline(session.getSessionUserName());
          ConcurrentChatUtils.removePortalChatResponseHistory(session.getSessionUserName());
        }
        return null;
      });
    } catch (Exception e) {
      Logger.getLogger(PortalSessionExtension.class).error("PortalSessionExtension logoutSession", e);
    }
  }

  private boolean isSessionExtensionObsolete() {
    return !isCurrentGeneration();
  }

  private static boolean isCurrentGeneration() {
    return GENERATION_ID.equals(System.getProperty(generationProperty()));
  }

  private static String generationProperty() {
    return "ch.ivy.addon.portal.chat.generation." + app().contextPath();
  }

  private boolean isLastSessionBoundToUser(ISession session) {
    String username = session.getSessionUserName();
    List<ISession> allSessions = Sudo.get(() -> wf().getSecurityContext().sessions().all());
    return allSessions.stream()
        .noneMatch(s -> s.getSessionUserName().equals(username) && !s.equals(session));
  }

  private <T> CompletableFuture<T> executeWithIvyContext(Callable<T> callable) throws Exception {
    return asyncExecutor.call(callable);
  }

  private ChatService chatService() {
    return getChatService();
  }

}
