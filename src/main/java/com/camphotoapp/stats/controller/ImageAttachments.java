package com.camphotoapp.stats.controller;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Picks the attachments that are safe to put in an {@code <img src>} on the comments page.
 *
 * The support form stores each image as a {@code data:} URI in the comment document. The site's
 * AttachmentPolicy already refuses anything else, but this page shows whatever is in Firestore, so
 * it checks again: only raster images as base64, never SVG (which can carry script) or a URL that
 * would make the browser fetch something.
 */
final class ImageAttachments {
    private static final Pattern SAFE_IMAGE =
            Pattern.compile("^data:image/(png|jpeg|webp|gif);base64,[A-Za-z0-9+/]+={0,2}$");

    private ImageAttachments() {
    }

    static List<String> safeImages(List<String> attachments) {
        if (attachments == null) {
            return List.of();
        }
        return attachments.stream()
                .filter(a -> a != null && SAFE_IMAGE.matcher(a).matches())
                .toList();
    }
}
