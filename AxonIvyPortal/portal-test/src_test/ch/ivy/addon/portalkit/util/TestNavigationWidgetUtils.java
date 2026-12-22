package ch.ivy.addon.portalkit.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.axonivy.portal.dto.dashboard.NavigationDashboardWidget;
import com.axonivy.portal.util.DashboardCloneUtils;
import com.axonivy.portal.util.ImageUploadUtils;

import ch.ivy.addon.portalkit.enums.VisualType;
import ch.ivyteam.ivy.application.app.Application;
import ch.ivyteam.ivy.cm.ContentObject;
import ch.ivyteam.ivy.cm.exec.ContentManagement;
import ch.ivyteam.ivy.environment.IvyTest;

@IvyTest
class TestNavigationWidgetUtils {

  private static final byte[] VALID_PNG = new byte[] {
      (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
      0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
  };
  private static final String VALID_PNG_BASE64 = Base64.getEncoder().encodeToString(VALID_PNG);
  private static final String UNSAFE_SVG_BASE64 =
      Base64.getEncoder().encodeToString("<svg><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8));

  @AfterEach
  void cleanCmsFolder() {
    for (String dir : new String[] {ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY,
        ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY}) {
      folder(dir).ifPresent(f -> {
        for (ContentObject child : f.children()) {
          child.delete();
        }
      });
    }
  }

  @Test
  void writeNavigateWidgetImage_validImageContent_setsLocationAndClearsContent() {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_test");
    widget.setImageType("png");
    widget.setImageContent(VALID_PNG_BASE64);

    NavigationWidgetUtils.writeNavigateWidgetImage(widget);

    assertThat(widget.getImageLocation()).isNotEmpty();
    assertThat(widget.getImageContent()).isNull();
  }

  @Test
  void writeNavigateWidgetImage_unsafeImageContent_rejectsAndDoesNotSetLocation() {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_test_unsafe");
    widget.setImageType("svg");
    widget.setImageContent(UNSAFE_SVG_BASE64);

    NavigationWidgetUtils.writeNavigateWidgetImage(widget);

    assertThat(widget.getImageLocation()).isNull();
    assertThat(widget.getImageType()).isNull();
    assertThat(widget.getImageContent()).isNull();
  }

  @Test
  void cloneLightModeImage_invalidExtension_clearsLocationAndType() throws Exception {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_test_clone_invalid_ext");
    widget.setImageType("exe");
    widget.setImageLocation("some/path/image.exe");

    NavigationWidgetUtils.cloneLightModeImage("exe", "some/path/image.exe", widget);

    assertThat(widget.getImageLocation()).isNull();
    assertThat(widget.getImageType()).isNull();
  }

  @Test
  void writeNavigateWidgetImage_validDarkModeContent_setsDarkModeLocation() {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_test_dark");
    widget.setImageTypeDarkMode("png");
    widget.setImageContentDarkMode(VALID_PNG_BASE64);

    NavigationWidgetUtils.writeNavigateWidgetImage(widget);

    assertThat(widget.getImageLocationDarkMode()).isNotEmpty();
    assertThat(widget.getImageContentDarkMode()).isNull();
  }

  @Test
  void writeNavigateWidgetImage_noImageType_doesNothing() {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_test_no_type");

    NavigationWidgetUtils.writeNavigateWidgetImage(widget);

    assertThat(widget.getImageLocation()).isNull();
    assertThat(widget.getImageLocationDarkMode()).isNull();
  }

  @Test
  void prepareWidgetForExport_existingImages_exportsToBase64() {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_export");
    widget.setImageType("png");
    widget.setImageContent(VALID_PNG_BASE64);
    NavigationWidgetUtils.writeNavigateWidgetImage(widget);

    String location = widget.getImageLocation();
    assertThat(location).isNotEmpty();

    NavigationWidgetUtils.prepareWidgetForExport(widget);

    assertThat(widget.getImageLocation()).isNull();
    assertThat(widget.getImageContent()).isEqualTo(VALID_PNG_BASE64);
  }

  @Test
  void prepareWidgetForExport_locationOutsideNavigationDirectory_doesNotExportImageWithSameName() {
    String navigationImage = createNavigationImage();
    String foreignLocation = "/" + ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY
        + navigationImage.substring(navigationImage.lastIndexOf('/'));

    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_export_outside_dir");
    widget.setImageLocation(foreignLocation);
    widget.setImageType("png");
    widget.setImageLocationDarkMode(foreignLocation);
    widget.setImageTypeDarkMode("png");

    NavigationWidgetUtils.prepareWidgetForExport(widget);

    assertThat(widget.getImageContent()).isNull();
    assertThat(widget.getImageContentDarkMode()).isNull();
  }

  @Test
  void cloneWidget_missingImageType_keepsSourceWidgetUnchanged() {
    String location = createNavigationImage();
    NavigationDashboardWidget source = new NavigationDashboardWidget();
    source.setId("nav_clone_source");
    source.setImageLocation(location);

    NavigationDashboardWidget clone = (NavigationDashboardWidget) DashboardCloneUtils.cloneWidget(source);

    assertThat(source.getId()).isEqualTo("nav_clone_source");
    assertThat(source.getImageLocation()).isEqualTo(location);
    assertThat(clone.getId()).isNotEqualTo(source.getId());
    assertThat(clone.getImageLocation()).isNull();
  }

  @Test
  void cloneWidget_validImages_clonesToOwnImagesAndKeepsSourceImages() {
    String location = createNavigationImage();
    String locationDarkMode = createNavigationImage();
    NavigationDashboardWidget source = new NavigationDashboardWidget();
    source.setId("nav_clone_source_valid");
    source.setTargetDashboardId("target");
    source.setVisualType(VisualType.IMAGE);
    source.setImageLocation(location);
    source.setImageType("png");
    source.setImageLocationDarkMode(locationDarkMode);
    source.setImageTypeDarkMode("png");

    NavigationDashboardWidget clone = (NavigationDashboardWidget) DashboardCloneUtils.cloneWidget(source);

    assertThat(clone.getTargetDashboardId()).isEqualTo("target");
    assertThat(clone.getVisualType()).isEqualTo(VisualType.IMAGE);
    assertThat(clone.getImageLocation()).isNotEmpty().isNotEqualTo(location);
    assertThat(clone.getImageLocationDarkMode()).isNotEmpty().isNotEqualTo(locationDarkMode);
    assertThat(source.getImageLocation()).isEqualTo(location);
    assertThat(source.getImageLocationDarkMode()).isEqualTo(locationDarkMode);

    NavigationWidgetUtils.removeNavigateWidgetImage(clone);
    assertThat(ImageUploadUtils.isValidImageUrl(location, "png")).isTrue();
    assertThat(ImageUploadUtils.isValidImageUrl(locationDarkMode, "png")).isTrue();
  }

  @Test
  void removeNavigateWidgetImage_deletesImages() {
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_remove");
    widget.setImageType("png");
    widget.setImageContent(VALID_PNG_BASE64);
    NavigationWidgetUtils.writeNavigateWidgetImage(widget);

    String location = widget.getImageLocation();
    assertThat(location).isNotEmpty();
    assertThat(ImageUploadUtils.isValidImageUrl(location, "png")).isTrue();

    NavigationWidgetUtils.removeNavigateWidgetImage(widget);

    assertThat(ImageUploadUtils.isValidImageUrl(location, "png")).isFalse();
  }

  @Test
  void writeNavigateWidgetImage_foreignLocationWithoutType_clearsImageAndKeepsVictimImage() {
    String victimLocation = createNavigationImage();
    String victimLocationDarkMode = createNavigationImage();

    NavigationDashboardWidget imported = new NavigationDashboardWidget();
    imported.setId("nav_imported_no_type");
    imported.setImageLocation(victimLocation);
    imported.setImageType("");
    imported.setImageLocationDarkMode(victimLocationDarkMode);
    imported.setImageTypeDarkMode(null);

    NavigationWidgetUtils.writeNavigateWidgetImage(imported);

    assertThat(imported.getImageLocation()).isNull();
    assertThat(imported.getImageType()).isNull();
    assertThat(imported.getImageContent()).isNull();
    assertThat(imported.getImageLocationDarkMode()).isNull();
    assertThat(imported.getImageTypeDarkMode()).isNull();
    assertThat(imported.getImageContentDarkMode()).isNull();

    NavigationWidgetUtils.removeNavigateWidgetImage(imported);
    assertThat(ImageUploadUtils.isValidImageUrl(victimLocation, "png")).isTrue();
    assertThat(ImageUploadUtils.isValidImageUrl(victimLocationDarkMode, "png")).isTrue();
  }

  @Test
  void writeNavigateWidgetImage_foreignLocationWithInvalidContentType_clearsImage() {
    String victimLocation = createNavigationImage();

    NavigationDashboardWidget imported = new NavigationDashboardWidget();
    imported.setId("nav_imported_invalid_type");
    imported.setImageLocation(victimLocation);
    imported.setImageType("exe");
    imported.setImageContent(VALID_PNG_BASE64);

    NavigationWidgetUtils.writeNavigateWidgetImage(imported);

    assertThat(imported.getImageLocation()).isNull();
    assertThat(imported.getImageType()).isNull();
    assertThat(imported.getImageContent()).isNull();
  }

  @Test
  void writeNavigateWidgetImage_foreignLocationWithType_clonesToOwnImage() {
    String victimLocation = createNavigationImage();

    NavigationDashboardWidget imported = new NavigationDashboardWidget();
    imported.setId("nav_imported_with_type");
    imported.setImageLocation(victimLocation);
    imported.setImageType("png");

    NavigationWidgetUtils.writeNavigateWidgetImage(imported);

    assertThat(imported.getImageLocation()).isNotEmpty().isNotEqualTo(victimLocation);
    assertThat(imported.getImageType()).isEqualTo("png");

    NavigationWidgetUtils.removeNavigateWidgetImage(imported);
    assertThat(ImageUploadUtils.isValidImageUrl(victimLocation, "png")).isTrue();
  }

  @Test
  void pathLikeImageType_isNotClonedExportedOrDeleted() {
    String location = createNavigationImage();
    String externalLinkImage = createExternalLinkImage();
    String pathLikeType = "../ExternalLink/" + externalLinkImage.substring(externalLinkImage.lastIndexOf('/') + 1) + ".png";

    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_path_like_type");
    widget.setImageLocation(location);
    widget.setImageType(pathLikeType);

    NavigationWidgetUtils.prepareWidgetForExport(widget);
    assertThat(widget.getImageContent()).isNull();

    NavigationWidgetUtils.removeNavigateWidgetImage(widget);
    assertThat(ImageUploadUtils.isValidImageUrl(location, "png")).isTrue();
    assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png")).isTrue();

    NavigationWidgetUtils.writeNavigateWidgetImage(widget);
    assertThat(widget.getImageLocation()).isNull();
    assertThat(widget.getImageType()).isNull();
  }

  @Test
  void writeNavigateWidgetImage_locationOutsideNavigationDirectory_clearsImage() {
    String externalLinkImage = createExternalLinkImage();

    NavigationDashboardWidget imported = new NavigationDashboardWidget();
    imported.setId("nav_imported_outside_dir");
    imported.setImageLocation(externalLinkImage);
    imported.setImageType("png");

    NavigationWidgetUtils.writeNavigateWidgetImage(imported);

    assertThat(imported.getImageLocation()).isNull();
    assertThat(imported.getImageType()).isNull();
    assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png")).isTrue();
  }

  @Test
  void removeNavigateWidgetImage_locationOutsideNavigationDirectory_doesNotDelete() {
    String externalLinkImage = createExternalLinkImage();
    String fileName = externalLinkImage.substring(externalLinkImage.lastIndexOf('/') + 1);

    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_remove_outside_dir");
    widget.setImageLocation(externalLinkImage);
    widget.setImageType("png");
    widget.setImageLocationDarkMode("/" + ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY + "/../ExternalLink/" + fileName);
    widget.setImageTypeDarkMode("png");

    NavigationWidgetUtils.removeNavigateWidgetImage(widget);

    assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png")).isTrue();
  }

  @Test
  void cloneLightModeImage_blankExtension_clearsForeignLocation() throws Exception {
    String victimLocation = createNavigationImage();
    NavigationDashboardWidget widget = new NavigationDashboardWidget();
    widget.setId("nav_test_clone_blank_ext");
    widget.setImageLocation(victimLocation);

    NavigationWidgetUtils.cloneLightModeImage("", victimLocation, widget);

    assertThat(widget.getImageLocation()).isNull();
    assertThat(widget.getImageType()).isNull();
  }

  private static String createNavigationImage() {
    return ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png",
        ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY);
  }

  private static String createExternalLinkImage() {
    return ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png",
        ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY);
  }

  private static Optional<ContentObject> folder(String dir) {
    return ContentManagement.cms(Application.current()).root().child().get(dir);
  }
}
