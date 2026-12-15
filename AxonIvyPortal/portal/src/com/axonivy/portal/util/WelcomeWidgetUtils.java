package com.axonivy.portal.util;

import static ch.ivy.addon.portalkit.enums.DashboardWidgetType.WELCOME;
import static org.apache.commons.lang3.StringUtils.EMPTY;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import com.axonivy.portal.components.document.ImageDocumentDetector;

import ch.ivy.addon.portalkit.dto.dashboard.WelcomeDashboardWidget;
import ch.ivy.addon.portalkit.util.DashboardWidgetUtils;
import ch.ivyteam.ivy.application.app.Application;
import ch.ivyteam.ivy.cm.ContentObject;
import ch.ivyteam.ivy.cm.ContentObjectValue;
import ch.ivyteam.ivy.cm.exec.ContentManagement;
import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.scripting.objects.File;
import jakarta.faces.context.FacesContext;

public class WelcomeWidgetUtils {

  public static final String IMAGE_DIRECTORY = "DashboardWelcomeWidget";
  public static final String DEFAULT_LOCALE_AND_DOT = "_en.";
  public static final String DARK_MODE = "_darkmode";
  public static final String DEFAULT_LOCALE_TAG = "en";
  public static final String FOLDER_DELIMITER = "/";
  public static final String IMAGE_PREFIX = "image";

  public static boolean isObsoleteImageData(String imageLocation, String widgetId) {
    return imageLocation.startsWith(IMAGE_DIRECTORY.concat(FOLDER_DELIMITER).concat(widgetId));
  }

  /**
   * Silent migrate old welcome widget
   * @param widgetId welcome widget ID
   * @param imageType imageType of welcome widget
   * @param imageLocation location of image
   * @return false if the old image was rejected, so the widget must drop it
   */
  public static boolean migrateWelcomeWidget(String widgetId, String imageType, String imageLocation) {
    // Create new file in CMS and update image location
    byte[] oldFileContent = getImageAsByteData(imageLocation);
    if (oldFileContent == null) {
      return true;
    }
    if (!isSafeImage(toImageExtension(imageType), oldFileContent)) {
      Ivy.log().warn("WidgetId [{0}] image migration rejected: invalid extension [{1}] or unsafe content.", widgetId, imageType);
      return false;
    }
    // keep the raw extension: the widget's imageType is not updated here, so lookups still use it
    String fileExtension = getFileTypeOfImage(imageType);
    imageLocation = widgetId.concat(DEFAULT_LOCALE_AND_DOT).concat(fileExtension);
    ContentObject imageObject = getImageContentObject(getFileNameOfImage(imageLocation), fileExtension);
    if (imageObject != null) {
      readObjectValueOfDefaultLocale(imageObject).write().bytes(oldFileContent);
    }
    return true;
  }

  public static byte[] getImageAsByteData(String filePath) {
    byte[] fileContent = null;
    try {
      File file = new File(filePath);
      fileContent = FileUtils.readFileToByteArray(file.getJavaFile());
      file.getParentFile().forceDelete();
      Ivy.log().debug("Remove old image file {0} of Image widget", filePath);
    } catch (IOException e) {
      // just continue if cannot find the image
      Ivy.log().error("Cannot read data of old image", e);
    }
    return fileContent;
  }

  public static String generateGreetingTextByTime(int clientTime) {
    String greetingTextCms = "/ch.ivy.addon.portalkit.ui.jsf/dashboard/configuration/WelcomeWidget/Greeting/Afternoon";
    if (clientTime < 12) {
      greetingTextCms = "/ch.ivy.addon.portalkit.ui.jsf/dashboard/configuration/WelcomeWidget/Greeting/Morning";
    } else if (clientTime > 18) {
      greetingTextCms = "/ch.ivy.addon.portalkit.ui.jsf/dashboard/configuration/WelcomeWidget/Greeting/Evening";
    }
    return greetingTextCms;
  }

  public static int parseClientTime() {
    int parsedClientTime = 0;
    String clientTime = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("clientTime");
    if (clientTime != null) {
      parsedClientTime = Integer.parseInt(clientTime);
    }
    return parsedClientTime;
  }

  public static ContentObject getImageContentObject(String imageLocation, String imageType) {
    String fileName = getFileNameOfImage(imageLocation);
    String fileExtension = getFileTypeOfImage(imageType);
    if (StringUtils.isEmpty(fileName) || StringUtils.isEmpty(fileExtension)) {
      return null;
    }
    return getApplicationCMS().child().folder(IMAGE_DIRECTORY).child()
        .file(fileName, fileExtension);
  }

  public static Optional<ContentObject> findImage(String imageLocation, String imageType) {
    String fileName = getFileNameOfImage(imageLocation);
    String fileExtension = getFileTypeOfImage(imageType);
    if (StringUtils.isEmpty(fileName) || StringUtils.isEmpty(fileExtension)) {
      return Optional.empty();
    }
    return getApplicationCMS().child().folder(IMAGE_DIRECTORY).child().get(fileName);
  }

  public static void removeWelcomeImage(String imageLocation, String imageType) {
    if (StringUtils.isNotEmpty(imageLocation) && StringUtils.isNotEmpty(imageType)) {
      ContentObject imageObject = getImageContentObject(imageLocation, imageType);
      if (imageObject != null) {
        imageObject.delete();
      }
    }
  }

  private static ContentObject getApplicationCMS() {
    return ContentManagement.cms(Application.current()).root();
  }

  public static ContentObjectValue readObjectValueOfDefaultLocale(ContentObject contentObject) {
    if (contentObject == null) {
      return null;
    }
    return contentObject.value().get(DEFAULT_LOCALE_TAG);
  }

  public static String getFileTypeOfImage(String imageType) {
    String[] types = StringUtils.defaultIfEmpty(imageType, EMPTY).split(FOLDER_DELIMITER);
    List<String> filteredTypes = Stream.of(types).filter(type -> !IMAGE_PREFIX.equals(type)).toList();
    return filteredTypes.isEmpty() ? EMPTY : filteredTypes.get(filteredTypes.size() - 1);
  }

  public static String toImageExtension(String imageType) {
    return SvgUtils.normalizeSvgExtension(getFileTypeOfImage(imageType));
  }

  public static boolean isSafeImage(String fileExtension, byte[] content) {
    return ImageDocumentDetector.isAllowedImageExtension(fileExtension) && ImageDocumentDetector.isImageSafe(content);
  }

  public static byte[] decodeBase64(String content) {
    try {
      return Base64.getDecoder().decode(content);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  public static String getFileNameOfImage(String imageLocation) {
    return StringUtils.defaultIfEmpty(imageLocation, EMPTY).split(DEFAULT_LOCALE_AND_DOT)[0];
  }
  
  /**
   * Create new image with new widgetId
   * 
   * @param widget
   */
  public static void writeWelcomeWidgetImage(WelcomeDashboardWidget widget) {
    String widgetId = DashboardWidgetUtils.generateNewWidgetId(WELCOME);
    writeLightModeImage(widget, widgetId);
    writeDarkModeImage(widget, widgetId);
  }

  private static void writeLightModeImage(WelcomeDashboardWidget widget, String widgetId) {
    boolean hasImageContent = StringUtils.isNotBlank(widget.getImageContent());
    if (StringUtils.isBlank(widget.getImageLocation()) && !hasImageContent) {
      return;
    }
    String fileExtension = toImageExtension(widget.getImageType());
    if (!ImageDocumentDetector.isAllowedImageExtension(fileExtension)) {
      Ivy.log().warn("WidgetId [{0}] image rejected: invalid image extension [{1}].", widget.getId(), fileExtension);
      widget.setImageContent(null);
      widget.setImageLocation(null);
      return;
    }
    String imageLocation = widgetId.concat(WelcomeWidgetUtils.DEFAULT_LOCALE_AND_DOT).concat(fileExtension);
    ContentObject newImageObject = WelcomeWidgetUtils.getImageContentObject(getFileNameOfImage(imageLocation), fileExtension);
    if (hasImageContent) {
      if (UploadDocumentUtils.isBase64ImageSizeExceeded(widget.getImageContent())) {
        Ivy.log().warn("WidgetId [{0}] image rejected: size exceeded limit (base64 path).", widget.getId());
        widget.setImageContent(null);
        widget.setImageLocation(null);
        return;
      }
      byte[] content = decodeBase64(widget.getImageContent());
      if (!ImageDocumentDetector.isImageSafe(content)) {
        Ivy.log().warn("WidgetId [{0}] image rejected: unsafe or invalid image content (base64 path).", widget.getId());
        widget.setImageContent(null);
        widget.setImageLocation(null);
        return;
      }
      WelcomeWidgetUtils.readObjectValueOfDefaultLocale(newImageObject).write().bytes(content);
      widget.setImageLocation(imageLocation);
      widget.setImageType(fileExtension);
      widget.setImageContent(null);
      return;
    }
    byte[] oldFileContent = WelcomeWidgetUtils.getImageAsByteData(widget.getImageLocation());
    if (oldFileContent == null) {
      return;
    }
    if (!ImageDocumentDetector.isImageSafe(oldFileContent)) {
      Ivy.log().warn("WidgetId [{0}] image clone rejected: unsafe or invalid image content (clone path).", widget.getId());
      widget.setImageLocation(null);
      return;
    }
    WelcomeWidgetUtils.readObjectValueOfDefaultLocale(newImageObject).write().bytes(oldFileContent);
  }

  private static void writeDarkModeImage(WelcomeDashboardWidget widget, String widgetId) {
    boolean hasImageContentDarkMode = StringUtils.isNotBlank(widget.getImageContentDarkMode());
    if (StringUtils.isBlank(widget.getImageLocationDarkMode()) && !hasImageContentDarkMode) {
      return;
    }
    String fileExtensionDarkMode = toImageExtension(widget.getImageTypeDarkMode());
    if (!ImageDocumentDetector.isAllowedImageExtension(fileExtensionDarkMode)) {
      Ivy.log().warn("WidgetId [{0}] dark mode image rejected: invalid image extension [{1}].", widget.getId(), fileExtensionDarkMode);
      widget.setImageContentDarkMode(null);
      widget.setImageLocationDarkMode(null);
      return;
    }
    String imageLocationDarkMode = widgetId.concat(WelcomeWidgetUtils.DARK_MODE).concat(WelcomeWidgetUtils.DEFAULT_LOCALE_AND_DOT).concat(fileExtensionDarkMode);
    ContentObject newImageObjectDarkMode = WelcomeWidgetUtils.getImageContentObject(getFileNameOfImage(imageLocationDarkMode), fileExtensionDarkMode);
    if (hasImageContentDarkMode) {
      if (UploadDocumentUtils.isBase64ImageSizeExceeded(widget.getImageContentDarkMode())) {
        Ivy.log().warn("WidgetId [{0}] dark mode image rejected: size exceeded limit (base64 path).", widget.getId());
        widget.setImageContentDarkMode(null);
        widget.setImageLocationDarkMode(null);
        return;
      }
      // If has defined content, create new image
      byte[] content = decodeBase64(widget.getImageContentDarkMode());
      if (!ImageDocumentDetector.isImageSafe(content)) {
        Ivy.log().warn("WidgetId [{0}] image rejected: unsafe or invalid SVG/image content (base64 path).", widget.getId());
        widget.setImageContentDarkMode(null);
        widget.setImageLocationDarkMode(null);
        return;
      }
      WelcomeWidgetUtils.readObjectValueOfDefaultLocale(newImageObjectDarkMode).write().bytes(content);
      widget.setImageLocationDarkMode(imageLocationDarkMode);
      widget.setImageTypeDarkMode(fileExtensionDarkMode);
      widget.setImageContentDarkMode(null);
      return;
    }
    // If has defined location, clone new image
    byte[] oldFileContentDarkMode = WelcomeWidgetUtils.getImageAsByteData(widget.getImageLocationDarkMode());
    if (oldFileContentDarkMode == null) {
      return;
    }
    if (!ImageDocumentDetector.isImageSafe(oldFileContentDarkMode)) {
      Ivy.log().warn("WidgetId [{0}] dark mode image clone rejected: unsafe or invalid image content (clone path).", widget.getId());
      widget.setImageLocationDarkMode(null);
      return;
    }
    WelcomeWidgetUtils.readObjectValueOfDefaultLocale(newImageObjectDarkMode).write().bytes(oldFileContentDarkMode);
  }

  public static void prepareWidgetForExport(WelcomeDashboardWidget welcomeWidget) {
    welcomeWidget.setImageType(getFileTypeOfImage(welcomeWidget.getImageType()));
    welcomeWidget.setImageTypeDarkMode(getFileTypeOfImage(welcomeWidget.getImageTypeDarkMode()));
    String content = encodeImage(welcomeWidget.getImageLocation(), welcomeWidget.getImageType());
    if (StringUtils.isNotBlank(content)) {
      welcomeWidget.setImageContent(content);
    }
    String contentDarkMode = encodeImage(welcomeWidget.getImageLocationDarkMode(), welcomeWidget.getImageTypeDarkMode());
    if (StringUtils.isNotBlank(contentDarkMode)) {
      welcomeWidget.setImageContentDarkMode(contentDarkMode);
    }
  }

  public static String encodeImage(String imageLocation, String imageType) {
    if (StringUtils.isBlank(imageLocation)) {
      return "";
    }
    String result = "";
    ContentObject widgetImage = getImageContentObject(imageLocation, imageType);
    if (widgetImage != null && widgetImage.exists()) {
      result = new String(Base64.getEncoder().encode(readObjectValueOfDefaultLocale(widgetImage).read().bytes()));
    }
    return result;
  }

  public static void cloneImage(String extension, String oldImageLocation,
      WelcomeDashboardWidget newWidget, boolean isDarkMode) throws IOException {
    if (StringUtils.isBlank(extension)
        || StringUtils.isBlank(oldImageLocation)) {
      return;
    }

    if (!ImageDocumentDetector.isAllowedImageExtension(extension)) {
      clearWidgetImage(newWidget, isDarkMode);
      return;
    }

    String newImageLocation = newWidget.getId()
        .concat(isDarkMode ? DARK_MODE : "").concat(DEFAULT_LOCALE_AND_DOT)
        .concat(extension);

    ContentObject oldImageObject = getImageContentObject(
        WelcomeWidgetUtils.getFileNameOfImage(oldImageLocation), extension);
    ContentObject newImageObject = getImageContentObject(
        WelcomeWidgetUtils.getFileNameOfImage(newImageLocation), extension);

    byte[] oldFileContent = oldImageObject.value().get(DEFAULT_LOCALE_TAG)
        .read().inputStream().readAllBytes();
    if (oldFileContent != null && oldFileContent.length > 0) {
      if (!ImageDocumentDetector.isImageSafe(oldFileContent)) {
        Ivy.log().warn("Welcome widget image clone rejected: unsafe content");
        clearWidgetImage(newWidget, isDarkMode);
        return;
      }
      WelcomeWidgetUtils.readObjectValueOfDefaultLocale(newImageObject).write()
          .bytes(oldFileContent);
    }

    if (isDarkMode) {
      newWidget.setImageLocationDarkMode(newImageLocation);
    } else {
      newWidget.setImageLocation(newImageLocation);
    }
  }

  private static void clearWidgetImage(WelcomeDashboardWidget widget, boolean isDarkMode) {
    if (isDarkMode) {
      widget.setImageLocationDarkMode(null);
      widget.setImageTypeDarkMode(null);
    } else {
      widget.setImageLocation(null);
      widget.setImageType(null);
    }
  }

}
