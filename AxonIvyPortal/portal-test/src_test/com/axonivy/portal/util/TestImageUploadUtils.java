package com.axonivy.portal.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import ch.ivyteam.ivy.application.app.Application;
import ch.ivyteam.ivy.cm.ContentObject;
import ch.ivyteam.ivy.cm.exec.ContentManagement;
import ch.ivyteam.ivy.environment.IvyTest;

@IvyTest
class TestImageUploadUtils {

  private static final String TEST_DIR = ImageUploadUtils.NAVIGATION_WIDGET_IMAGE_DIRECTORY;
  private static final byte[] VALID_PNG = new byte[] {
      (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
      0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
  };
  private static final String VALID_PNG_BASE64 = Base64.getEncoder().encodeToString(VALID_PNG);
  private static final String UNSAFE_SVG_BASE64 =
      Base64.getEncoder().encodeToString("<svg><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8));
  private static final String SAFE_SVG_BASE64 =
      Base64.getEncoder().encodeToString("<svg xmlns=\"http://www.w3.org/2000/svg\"><rect width=\"10\" height=\"10\"/></svg>".getBytes(StandardCharsets.UTF_8));

  @AfterEach
  void cleanCmsFolder() {
    folder().ifPresent(f -> {
      for (ContentObject child : f.children()) {
        child.delete();
      }
    });
  }

  @Test
  void imageBase64ToApplicationCMSFile_validPng_writesAndReturnsUri() {
    String uri = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png", TEST_DIR);
    assertThat(uri).isNotEmpty();
  }

  @Test
  void imageBase64ToApplicationCMSFile_safeSvg_writesAndReturnsUri() {
    String uri = ImageUploadUtils.imageBase64ToApplicationCMSFile(SAFE_SVG_BASE64, "svg", TEST_DIR);
    assertThat(uri).isNotEmpty();
  }

  @Test
  void imageBase64ToApplicationCMSFile_unsafeSvg_returnsEmpty() {
    String uri = ImageUploadUtils.imageBase64ToApplicationCMSFile(UNSAFE_SVG_BASE64, "svg", TEST_DIR);
    assertThat(uri).isEmpty();
  }

  @Test
  void imageBase64ToApplicationCMSFile_invalidExtension_returnsEmpty() {
    String uri = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "exe", TEST_DIR);
    assertThat(uri).isEmpty();
  }

  @Test
  void imageBase64ToApplicationCMSFile_oversized_returnsEmpty() {
    long limit = UploadDocumentUtils.getImageUploadSizeLimit();
    int size = (int) Math.max(limit + 1024, 3 * 1024 * 1024);
    byte[] largeContent = new byte[size];
    System.arraycopy(VALID_PNG, 0, largeContent, 0, VALID_PNG.length);
    String largeBase64 = Base64.getEncoder().encodeToString(largeContent);
    String uri = ImageUploadUtils.imageBase64ToApplicationCMSFile(largeBase64, "png", TEST_DIR);
    assertThat(uri).isEmpty();
  }

  @Test
  void imageToBase64_blankLocation_returnsEmpty() {
    assertThat(ImageUploadUtils.imageToBase64(null, "png", TEST_DIR)).isEmpty();
    assertThat(ImageUploadUtils.imageToBase64("", "png", TEST_DIR)).isEmpty();
  }

  @Test
  void imageToBase64_existingImage_returnsEncodedContent() {
    String uri = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png", TEST_DIR);
    assertThat(uri).isNotEmpty();

    String encoded = ImageUploadUtils.imageToBase64(uri, "png", TEST_DIR);
    assertThat(encoded).isEqualTo(VALID_PNG_BASE64);
  }

  @Test
  void isValidImageUrl_blank_returnsFalse() {
    assertThat(ImageUploadUtils.isValidImageUrl(null, "png")).isFalse();
    assertThat(ImageUploadUtils.isValidImageUrl("", "png")).isFalse();
  }

  @Test
  void isValidImageUrl_nonExistent_returnsFalse() {
    assertThat(ImageUploadUtils.isValidImageUrl("non_existent_image", "png")).isFalse();
  }

  @Test
  void isAllowedImageType_onlyAcceptsBareAllowedExtension() {
    assertThat(ImageUploadUtils.isAllowedImageType("png")).isTrue();
    assertThat(ImageUploadUtils.isAllowedImageType("JPG")).isTrue();
    assertThat(ImageUploadUtils.isAllowedImageType("svg")).isTrue();
    assertThat(ImageUploadUtils.isAllowedImageType(null)).isFalse();
    assertThat(ImageUploadUtils.isAllowedImageType("")).isFalse();
    assertThat(ImageUploadUtils.isAllowedImageType("exe")).isFalse();
    assertThat(ImageUploadUtils.isAllowedImageType("victim.png")).isFalse();
    assertThat(ImageUploadUtils.isAllowedImageType("../ExternalLink/victim.png")).isFalse();
    assertThat(ImageUploadUtils.isAllowedImageType("..\\victim.png")).isFalse();
  }

  @Test
  void imageBase64ToApplicationCMSFile_pathLikeType_returnsEmpty() {
    assertThat(ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "../ExternalLink/victim.png", TEST_DIR))
        .isEmpty();
  }

  @Test
  void isValidImageUrlAndRemoveImage_missingOrPathLikeType_ignoresImage() {
    String image = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png", TEST_DIR);
    for (String type : new String[] {null, "", "../NavigationWidget/victim.png"}) {
      assertThat(ImageUploadUtils.isValidImageUrl(image, type, TEST_DIR)).isFalse();
      ImageUploadUtils.removeImage(image, type, TEST_DIR);
    }
    assertThat(ImageUploadUtils.isValidImageUrl(image, "png", TEST_DIR)).isTrue();
  }

  @Test
  void isImageInDirectory_directChild_returnsTrue() {
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "/abc-123", TEST_DIR)).isTrue();
    assertThat(ImageUploadUtils.isImageInDirectory(TEST_DIR + "/abc-123", TEST_DIR)).isTrue();
  }

  @Test
  void isImageInDirectory_outsideOrPathTricks_returnsFalse() {
    assertThat(ImageUploadUtils.isImageInDirectory(null, TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR, TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "/", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "/..", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "/../ExternalLink/abc", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "/sub/abc", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "/..\\abc", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("//" + TEST_DIR + "/abc", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + TEST_DIR + "Evil/abc", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/" + ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY + "/abc", TEST_DIR)).isFalse();
    assertThat(ImageUploadUtils.isImageInDirectory("/ch.ivy.addon.portalkit.ui.jsf/common/logo", TEST_DIR)).isFalse();
  }

  @Test
  void isValidImageUrl_withDirectory_onlyAcceptsImagesInDirectory() {
    String navigationImage = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png", TEST_DIR);
    String externalLinkImage = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png",
        ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY);
    try {
      assertThat(ImageUploadUtils.isValidImageUrl(navigationImage, "png", TEST_DIR)).isTrue();
      assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png")).isTrue();
      assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png", TEST_DIR)).isFalse();
    } finally {
      ImageUploadUtils.removeImage(externalLinkImage, "png", ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY);
    }
  }

  @Test
  void removeImage_withDirectory_ignoresImagesOutsideDirectory() {
    String externalLinkImage = ImageUploadUtils.imageBase64ToApplicationCMSFile(VALID_PNG_BASE64, "png",
        ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY);
    try {
      ImageUploadUtils.removeImage(externalLinkImage, "png", TEST_DIR);
      assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png")).isTrue();
    } finally {
      ImageUploadUtils.removeImage(externalLinkImage, "png", ImageUploadUtils.EXTERNAL_LINK_IMAGE_DIRECTORY);
    }
    assertThat(ImageUploadUtils.isValidImageUrl(externalLinkImage, "png")).isFalse();
  }

  private static Optional<ContentObject> folder() {
    return ContentManagement.cms(Application.current()).root().child().get(TEST_DIR);
  }
}
