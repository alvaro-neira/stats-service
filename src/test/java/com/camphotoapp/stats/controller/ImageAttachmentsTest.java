package com.camphotoapp.stats.controller;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ImageAttachmentsTest {

    @Test
    void keepsRasterDataUris() {
        List<String> in = List.of(
                "data:image/png;base64,iVBORw0KGgo=",
                "data:image/jpeg;base64,/9j/4AAQ",
                "data:image/webp;base64,UklGRg==");
        assertThat(ImageAttachments.safeImages(in)).isEqualTo(in);
    }

    @Test
    void dropsSvgUrlsAndJunk() {
        List<String> in = Arrays.asList(
                "data:image/svg+xml;base64,PHN2Zz4=",
                "https://example.com/a.png",
                "javascript:alert(1)",
                "data:image/png;base64,abc\" onerror=\"x",
                "data:text/html;base64,PGI+",
                null);
        assertThat(ImageAttachments.safeImages(in)).isEmpty();
    }

    @Test
    void nullListIsEmpty() {
        assertThat(ImageAttachments.safeImages(null)).isEmpty();
    }
}
