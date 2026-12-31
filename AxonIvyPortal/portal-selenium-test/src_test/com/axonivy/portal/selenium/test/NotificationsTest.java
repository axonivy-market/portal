package com.axonivy.portal.selenium.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.axonivy.ivy.webtest.IvyWebTest;
import com.axonivy.portal.selenium.common.BaseTest;
import com.axonivy.portal.selenium.common.TestAccount;
import com.axonivy.portal.selenium.page.NewDashboardPage;
import com.axonivy.portal.selenium.page.UserProfilePage;
import com.codeborne.selenide.CollectionCondition;

import ch.ivy.addon.portalkit.enums.PortalPermission;

@IvyWebTest
public class NotificationsTest extends BaseTest {

  @Override
  @BeforeEach
  public void setup() {
    super.setup();
  }

  @Test
  public void testNotifications() {
    NewDashboardPage homepage = new NewDashboardPage();
    int oldBadge = homepage.getNotificationsBadge();
    redirectToRelativeLink(create12CasesWithCategoryUrl);
    homepage = new NewDashboardPage();
    homepage.openNotificationsPanel();
    homepage.getNotificationItems().shouldHave(CollectionCondition.sizeGreaterThanOrEqual(12));
    redirectToRelativeLink(BaseTest.PORTAL_HOME_PAGE_URL);
    homepage = new NewDashboardPage();
    int newBadge = homepage.getNotificationsBadge();
    assertEquals(newBadge - oldBadge >= 0, true);

    homepage.openNotificationsPanel();
    assertEquals(homepage.isOnlyUnreadDisplayed(), true);
    assertEquals(homepage.isMarkAllAsReadDisplayed(), true);
    assertEquals(homepage.isTodayGroupLineDisplayed(), true);
    homepage.getNotificationItems().shouldHave(CollectionCondition.sizeGreaterThanOrEqual(12));
    // mark as read first notification
    homepage.markAsRead(newBadge - 1);
    assertEquals(homepage.getNotificationsBadge(), newBadge - 1);
    homepage.markAsAllRead();
    homepage.clickOnlyUnreadDisplayed();
    assertEquals(homepage.getNotificationsBadge(), 0);
    homepage.hideNotificationsPanel();
  }
  
  @Test
  public void testLinkToNotificationSetting() {
    NewDashboardPage homepage = new NewDashboardPage();
    homepage.openNotificationsPanel();
    homepage.clickNotificationSetting();
    homepage.waitForUserProfileDisplay();
  }
  
  @Test
  public void testLinkToNotificationFullPage() {
    NewDashboardPage homepage = new NewDashboardPage();
    homepage.openNotificationsPanel();
    homepage.clickNotificationFullPage();
    homepage.waitForNotificationFullpageDisplay();
  }

  @Test
  public void testDisableNotificationIcon() {
    login(TestAccount.ADMIN_USER);
	permissions().grantSpecificPortalPermission(PortalPermission.NOTIFICATION_CHANNELS_SETTING);
    NewDashboardPage homepage = new NewDashboardPage();
    UserProfilePage userProfilePage = homepage.openMyProfilePage();
    userProfilePage.unsubscribeAllChannels();
    userProfilePage.save();
    homepage.hideNotificationsIcon();
    homepage.openMyProfilePage();
    userProfilePage = new UserProfilePage();
    userProfilePage.subscribeAllChannels();
    userProfilePage.save();
    homepage.showNotificationsIcon();
  }
  
  @Test
  public void testDisableNotificationChannelsSettingCheckbox() {
	login(TestAccount.DEMO_USER);
	permissions().grantSpecificPortalPermission(PortalPermission.NOTIFICATION_CHANNELS_SETTING);
	NewDashboardPage homePage = new NewDashboardPage();
	UserProfilePage userProfilePage = homePage.openMyProfilePage();
	assertFalse(userProfilePage.isNoticationChannelsSettingCheckboxHidden());
	userProfilePage.subscribeAllChannels();
	userProfilePage.save();

	permissions().denySpecificPortalPermission(PortalPermission.NOTIFICATION_CHANNELS_SETTING);
	homePage.openMyProfilePage();
	userProfilePage = new UserProfilePage();
	assertTrue(userProfilePage.isNoticationChannelsSettingCheckboxHidden());
  }

}
