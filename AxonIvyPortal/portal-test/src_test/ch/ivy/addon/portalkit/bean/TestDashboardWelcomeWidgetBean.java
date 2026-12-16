package ch.ivy.addon.portalkit.bean;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.axonivy.portal.util.WelcomeWidgetUtils;

import ch.ivy.addon.portalkit.dto.dashboard.WelcomeDashboardWidget;
import ch.ivyteam.ivy.environment.IvyTest;
import ch.ivyteam.ivy.scripting.objects.File;

@IvyTest
class TestDashboardWelcomeWidgetBean {

  private static final String WIDGET_ID = "welcome_bean_junittest";
  private static final String IMAGE_LOCATION = WIDGET_ID + "_en.png";
  private static final String DARK_IMAGE_LOCATION = WIDGET_ID + "_darkmode_en.png";
  private static final byte[] VALID_PNG = new byte[] {
      (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
      0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
  };
  private static final String UNSAFE_SVG = encode("<svg><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8));

  @AfterEach
  void removeTestImages() {
    WelcomeWidgetUtils.removeWelcomeImage(IMAGE_LOCATION, "png");
    WelcomeWidgetUtils.removeWelcomeImage(DARK_IMAGE_LOCATION, "png");
  }

  @Test
  void renderImage_badExtension_writesNothing() {
    DashboardWelcomeWidgetBean bean = beanWithLightImage("exe", encode(VALID_PNG));

    assertRejected(bean.renderImage(), bean.getWidget());
  }

  @Test
  void renderImage_blankType_writesNothing() {
    DashboardWelcomeWidgetBean bean = beanWithLightImage(null, encode(VALID_PNG));

    assertRejected(bean.renderImage(), bean.getWidget());
  }

  @Test
  void renderImage_unsafeContent_writesNothing() {
    DashboardWelcomeWidgetBean bean = beanWithLightImage("png", UNSAFE_SVG);

    assertRejected(bean.renderImage(), bean.getWidget());
  }

  @Test
  void renderImage_invalidBase64_writesNothing() {
    DashboardWelcomeWidgetBean bean = beanWithLightImage("png", "not base64!");

    assertRejected(bean.renderImage(), bean.getWidget());
  }

  @Test
  void renderImageDarkMode_unsafeContent_writesNothing() {
    WelcomeDashboardWidget widget = new WelcomeDashboardWidget();
    widget.setId(WIDGET_ID);
    widget.setImageLocationDarkMode(DARK_IMAGE_LOCATION);
    widget.setImageTypeDarkMode("png");
    widget.setImageContentDarkMode(UNSAFE_SVG);
    DashboardWelcomeWidgetBean bean = new DashboardWelcomeWidgetBean();
    bean.setWidget(widget);

    assertThat(bean.renderImageDarkMode()).isNull();
    assertThat(widget.getImageContentDarkMode()).isNull();
    assertThat(widget.getImageLocationDarkMode()).isNull();
    assertThat(WelcomeWidgetUtils.findImage(DARK_IMAGE_LOCATION, "png")).isEmpty();
  }

  @Test
  void renderImage_unsafeContent_deletesExistingCmsImage() {
    WelcomeWidgetUtils.readObjectValueOfDefaultLocale(WelcomeWidgetUtils.getImageContentObject(IMAGE_LOCATION, "png"))
        .write().bytes(VALID_PNG);
    DashboardWelcomeWidgetBean bean = beanWithLightImage("png", UNSAFE_SVG);

    assertRejected(bean.renderImage(), bean.getWidget());
  }

  @Test
  void renderImage_unsafeObsoleteImage_clearsWidget() throws IOException {
    File oldImage = new File(WelcomeWidgetUtils.IMAGE_DIRECTORY + "/" + WIDGET_ID + "/old_image.svg");
    try {
      FileUtils.writeByteArrayToFile(oldImage.getJavaFile(), "<svg><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8));
      DashboardWelcomeWidgetBean bean = beanWithLightImage("image/svg+xml", null);
      bean.getWidget().setImageLocation(oldImage.getPath());

      assertThat(bean.renderImage()).isNull();
      assertThat(bean.getWidget().getImageLocation()).isNull();
      assertThat(WelcomeWidgetUtils.findImage(WIDGET_ID + "_en.svg", "svg")).isEmpty();
    } finally {
      if (oldImage.getParentFile().exists()) {
        oldImage.getParentFile().forceDelete();
      }
    }
  }

  private static DashboardWelcomeWidgetBean beanWithLightImage(String imageType, String imageContent) {
    WelcomeDashboardWidget widget = new WelcomeDashboardWidget();
    widget.setId(WIDGET_ID);
    widget.setImageLocation(IMAGE_LOCATION);
    widget.setImageType(imageType);
    widget.setImageContent(imageContent);
    DashboardWelcomeWidgetBean bean = new DashboardWelcomeWidgetBean();
    bean.setWidget(widget);
    return bean;
  }

  private static void assertRejected(Object renderedImage, WelcomeDashboardWidget widget) {
    assertThat(renderedImage).isNull();
    assertThat(widget.getImageContent()).isNull();
    assertThat(widget.getImageLocation()).isNull();
    assertThat(WelcomeWidgetUtils.findImage(IMAGE_LOCATION, "png")).isEmpty();
  }

  private static String encode(byte[] content) {
    return Base64.getEncoder().encodeToString(content);
  }
}
