package com.axonivy.portal.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import com.axonivy.portal.components.document.ImageDocumentDetector;
import com.axonivy.portal.components.util.ImageUploadResult;

import ch.ivyteam.ivy.application.app.Application;
import ch.ivyteam.ivy.cm.ContentObject;
import ch.ivyteam.ivy.cm.ContentObjectValue;
import ch.ivyteam.ivy.cm.exec.ContentManagement;
import ch.ivyteam.ivy.environment.Ivy;

public class ImageUploadUtils {

  public static final String DEFAULT_LOCALE_TAG = "en";
  public static final String EXTERNAL_LINK_IMAGE_DIRECTORY = "com/axonivy/portal/ExternalLink";
  public static final String NAVIGATION_WIDGET_IMAGE_DIRECTORY = "com/axonivy/portal/NavigationWidget";
  private static final String FOLDER_DELIMITER = "/";

  public static ImageUploadResult handleImageUpload(FileUploadEvent event, String imageDir) {
    UploadedFile file = event.getFile();
    if (file != null && file.getContent() != null && file.getContent().length > 0 && file.getFileName() != null) {
      if (file.getSize() > UploadDocumentUtils.getImageUploadSizeLimit()) {
        return new ImageUploadResult(null, null, true, "/ch.ivy.addon.portalkit.ui.jsf/common/errorFileUploadSize");
      }

      String fileExtension = FilenameUtils.getExtension(file.getFileName());
      byte[] content = file.getContent();

      if (!ImageDocumentDetector.isAllowedImageExtension(fileExtension)) {
        return new ImageUploadResult(null, null, true, "/Dialogs/components/CaseDocument/invalidFileMessage");
      }

      if (!ImageDocumentDetector.isImageSafe(content)) {
        return new ImageUploadResult(null, null, true, "/ch.ivy.addon.portalkit.ui.jsf/documentFiles/fileContainScript");
      }

      String fileName = UUID.randomUUID().toString();
      ContentObject imageCMSObject =
          getApplicationCMS().child().folder(imageDir).child().file(fileName, fileExtension);

      if (imageCMSObject != null) {
        readObjectValueOfDefaultLocale(imageCMSObject).write().bytes(content);
        return new ImageUploadResult(imageCMSObject.uri(), fileExtension, false);
      }
    }
    return new ImageUploadResult(StringUtils.EMPTY, StringUtils.EMPTY, false);
  }

  public static void removeImage(String imageUrl, String imageType) {
    ContentObject imageObject = getApplicationCMS().child().file(imageUrl, imageType);
    if (imageObject != null) {
      imageObject.delete();
    }
  }

  public static void removeImage(String imageUrl, String imageType, String imageDir) {
    if (!isAllowedImageType(imageType) || !isImageInDirectory(imageUrl, imageDir)) {
      return;
    }
    ContentObject imageObject = getImageObjectInDirectory(imageUrl, imageType, imageDir);
    if (imageObject != null) {
      imageObject.delete();
    }
  }

  public static boolean isAllowedImageType(String imageType) {
    return StringUtils.isNotBlank(imageType)
        && ImageDocumentDetector.ALLOWED_IMAGE_EXTENSIONS.contains(imageType.toLowerCase(Locale.ROOT));
  }

  public static boolean isImageInDirectory(String imageLocation, String imageDir) {
    if (StringUtils.isAnyBlank(imageLocation, imageDir)) {
      return false;
    }
    String location = imageLocation.startsWith(FOLDER_DELIMITER) ? imageLocation.substring(1) : imageLocation;
    String directory = imageDir.startsWith(FOLDER_DELIMITER) ? imageDir.substring(1) : imageDir;
    String prefix = directory.endsWith(FOLDER_DELIMITER) ? directory : directory.concat(FOLDER_DELIMITER);
    if (!location.startsWith(prefix)) {
      return false;
    }
    String fileName = location.substring(prefix.length());
    return StringUtils.isNotBlank(fileName)
        && !StringUtils.containsAny(fileName, '/', '\\')
        && !".".equals(fileName) && !"..".equals(fileName);
  }

  private static ContentObject getImageObjectInDirectory(String imageLocation, String imageType, String imageDir) {
    return getApplicationCMS().child().folder(imageDir).child().file(getFileNameOfImage(imageLocation), imageType);
  }

  public static String imageBase64ToApplicationCMSFile(String base64Data, String imageType, String imageDir) {
    try {
      if (UploadDocumentUtils.isBase64ImageSizeExceeded(base64Data)) {
        Ivy.log().warn("Image rejected: size exceeded limit (base64 path).");
        return StringUtils.EMPTY;
      }
      if (!isAllowedImageType(imageType)) {
        Ivy.log().warn("Image rejected: invalid image extension (base64 path): {0}", imageType);
        return StringUtils.EMPTY;
      }
      byte[] data = Base64.getDecoder().decode(base64Data.getBytes(StandardCharsets.UTF_8));
      if (!ImageDocumentDetector.isImageSafe(data)) {
        Ivy.log().warn("Image rejected: unsafe image content (base64 path).");
        return StringUtils.EMPTY;
      }
      String fileName = UUID.randomUUID().toString();
      ContentObject imageCMSObject = getApplicationCMS().child().folder(imageDir).child().file(fileName, imageType);

      if (imageCMSObject != null) {
        readObjectValueOfDefaultLocale(imageCMSObject).write().bytes(data);
        return imageCMSObject.uri();
      }
    } catch (Exception e) {
      Ivy.log().warn("Cannot convert base64 image to cms file: {0}", e.getMessage());
    }
    return StringUtils.EMPTY;
  }
  
  public static Boolean isValidImageUrl(String imageLocation, String imageType) {
    if (StringUtils.isBlank(imageLocation)) {
      return false;
    }

    ContentObject imageCMSObject = getApplicationCMS().child().file(imageLocation, imageType);
    return imageCMSObject.exists();
  }

  public static boolean isValidImageUrl(String imageLocation, String imageType, String imageDir) {
    if (!isAllowedImageType(imageType) || !isImageInDirectory(imageLocation, imageDir)) {
      return false;
    }
    return getImageObjectInDirectory(imageLocation, imageType, imageDir).exists();
  }

  public static ContentObjectValue readObjectValueOfDefaultLocale(ContentObject contentObject) {
    if (contentObject == null) {
      return null;
    }
    return contentObject.value().get(DEFAULT_LOCALE_TAG);
  }

  private static ContentObject getApplicationCMS() {
    return ContentManagement.cms(Application.current()).root();
  }
  
  public static String imageToBase64(String imageLocation, String extension, String imageDir) {
    if (StringUtils.isBlank(imageLocation)) {
      return "";
    }
    String result = "";
    String fileName = getFileNameOfImage(imageLocation);
    ContentObject imageCMSObject =
        getApplicationCMS().child().folder(imageDir).child().file(fileName, extension);
    if (imageCMSObject != null) {
      result = new String(Base64.getEncoder().encode(ImageUploadUtils.readObjectValueOfDefaultLocale(imageCMSObject).read().bytes()));
    }
    return result;
  }
  
  private static String getFileNameOfImage(String imageLocation) {
    return StringUtils.defaultIfEmpty(imageLocation, "").substring(imageLocation.lastIndexOf('/') + 1);
  }
}
