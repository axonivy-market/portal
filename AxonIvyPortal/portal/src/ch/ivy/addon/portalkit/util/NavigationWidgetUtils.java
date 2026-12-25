package ch.ivy.addon.portalkit.util;

import java.io.IOException;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;

import com.axonivy.portal.components.document.ImageDocumentDetector;
import com.axonivy.portal.dto.dashboard.NavigationDashboardWidget;
import com.axonivy.portal.util.ImageUploadUtils;

import ch.ivyteam.ivy.application.app.Application;
import ch.ivyteam.ivy.cm.ContentObject;
import ch.ivyteam.ivy.cm.exec.ContentManagement;
import ch.ivyteam.ivy.environment.Ivy;

public class NavigationWidgetUtils {
  public static final String DOT = ".";
  public static final String DEFAULT_LOCALE_TAG = "en";

  private static void cloneImage(String extension, String oldImageLocation,
      NavigationDashboardWidget newWidget, boolean isDarkMode) throws IOException {
    clearWidgetImage(newWidget, isDarkMode);
    if (StringUtils.isBlank(extension)
        || StringUtils.isBlank(oldImageLocation)) {
      return;
    }

    if (!ImageUploadUtils.isAllowedImageType(extension)) {
      return;
    }

    if (!ImageUploadUtils.isImageInDirectory(oldImageLocation, ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY)) {
      return;
    }

    String fileName = getFileNameOfImage(oldImageLocation);
    ContentObject imageCMSObject =
        getApplicationCMS().child().folder(ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY).child().file(fileName, extension);
    byte[] oldFileContent = imageCMSObject.value().get(DEFAULT_LOCALE_TAG)
                                          .read().inputStream().readAllBytes();

    if (oldFileContent != null && oldFileContent.length > 0) {
      if (!ImageDocumentDetector.isImageSafe(oldFileContent)) {
        Ivy.log().warn("Navigation widget image clone rejected: unsafe content");
        return;
      }
      String newFileName = UUID.randomUUID().toString();
      ContentObject newImageCMSObject =
          getApplicationCMS().child().folder(ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY).child().file(newFileName, extension);

      ImageUploadUtils.readObjectValueOfDefaultLocale(newImageCMSObject).write().bytes(oldFileContent);
      if (isDarkMode) {
        newWidget.setImageLocationDarkMode(newImageCMSObject.uri());
        newWidget.setImageTypeDarkMode(extension);
      } else {
        newWidget.setImageLocation(newImageCMSObject.uri());
        newWidget.setImageType(extension);
      }
    }
  }

  private static void clearWidgetImage(NavigationDashboardWidget widget, boolean isDarkMode) {
    if (isDarkMode) {
      widget.setImageLocationDarkMode(null);
      widget.setImageTypeDarkMode(null);
    } else {
      widget.setImageLocation(null);
      widget.setImageType(null);
    }
  }
  
  public static void prepareWidgetForExport(NavigationDashboardWidget widget) {
    String content = imageToBase64(widget.getImageLocation(), widget.getImageType());
    if (StringUtils.isNotBlank(content)) {
      widget.setImageContent(content);
      widget.setImageLocation(null);
    }
    String contentDarkMode = imageToBase64(widget.getImageLocationDarkMode(), widget.getImageTypeDarkMode());
    if (StringUtils.isNotBlank(contentDarkMode)) {
      widget.setImageContentDarkMode(contentDarkMode);
      widget.setImageLocationDarkMode(null);
    }
  }

  private static String imageToBase64(String imageLocation, String imageType) {
    if (!ImageUploadUtils.isAllowedImageType(imageType)
        || !ImageUploadUtils.isImageInDirectory(imageLocation, ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY)) {
      return StringUtils.EMPTY;
    }
    return ImageUploadUtils.imageToBase64(imageLocation, imageType, ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY);
  }

  public static void cloneDarkModeImage(String extension, String oldImageLocation,
      NavigationDashboardWidget newWidget) throws IOException {
    cloneImage(extension, oldImageLocation, newWidget, true);
  }
  
  public static void cloneLightModeImage(String extension, String oldImageLocation,
      NavigationDashboardWidget newWidget) throws IOException {
    cloneImage(extension, oldImageLocation, newWidget, false);
  }
  
  private static ContentObject getApplicationCMS() {
    return ContentManagement.cms(Application.current()).root();
  }
  
  private static String getFileNameOfImage(String imageLocation) {
    return StringUtils.defaultIfEmpty(imageLocation, "").substring(imageLocation.lastIndexOf('/') + 1);
  }
  
  public static void writeNavigateWidgetImage(NavigationDashboardWidget widget) {
    if (StringUtils.isNotBlank(widget.getImageContent())) {
      String newImageLocation = ImageUploadUtils.imageBase64ToApplicationCMSFile(widget.getImageContent(), 
          widget.getImageType(), ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY);
      if (StringUtils.isBlank(newImageLocation)) {
        widget.setImageLocation(null);
        widget.setImageType(null);
      } else {
        widget.setImageLocation(newImageLocation);
      }
      widget.setImageContent(null);
    } else {
      try {
        cloneLightModeImage(widget.getImageType(), widget.getImageLocation(), widget);
      } catch (IOException e) {
        // just continue if cannot find the image
        Ivy.log().error("Cannot read data of old image", e);
      }
    }
    
    if (StringUtils.isNotBlank(widget.getImageContentDarkMode())) {
      String newImageLocation = ImageUploadUtils.imageBase64ToApplicationCMSFile(widget.getImageContentDarkMode(), 
          widget.getImageTypeDarkMode(), ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY);
      if (StringUtils.isBlank(newImageLocation)) {
        widget.setImageLocationDarkMode(null);
        widget.setImageTypeDarkMode(null);
      } else {
        widget.setImageLocationDarkMode(newImageLocation);
      }
      widget.setImageContentDarkMode(null);
    } else {
      try {
        cloneDarkModeImage(widget.getImageTypeDarkMode(), widget.getImageLocationDarkMode(), widget);
      } catch (IOException e) {
        // just continue if cannot find the image
        Ivy.log().error("Cannot read data of old image", e);
      }
    }
  }
  
  public static void removeNavigateWidgetImage(NavigationDashboardWidget navWid) {
    if (!StringUtils.isAllBlank(navWid.getImageLocation(), navWid.getImageType())) {
      ImageUploadUtils.removeImage(navWid.getImageLocation(), navWid.getImageType(),
          ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY);
    }
    if (!StringUtils.isAllBlank(navWid.getImageLocationDarkMode(), navWid.getImageTypeDarkMode())) {
      ImageUploadUtils.removeImage(navWid.getImageLocationDarkMode(), navWid.getImageTypeDarkMode(),
          ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY);
    }
  }
}
