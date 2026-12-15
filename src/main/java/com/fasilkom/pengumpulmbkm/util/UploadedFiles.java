package com.fasilkom.pengumpulmbkm.util;

import lombok.experimental.UtilityClass;

/** Checks uploaded bytes by content (magic numbers), not by the client-supplied content type. */
@UtilityClass
public class UploadedFiles {

    public static final String ALLOWED_TYPES_MESSAGE = "Only PDF, PNG or JPEG files are accepted";

    private static final byte[][] SIGNATURES = {
            {0x25, 0x50, 0x44, 0x46},                   // %PDF
            {(byte) 0x89, 0x50, 0x4E, 0x47},            // PNG
            {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF},    // JPEG
    };

    public static boolean isPdfOrImage(byte[] content) {
        if (content == null) {
            return false;
        }
        for (byte[] signature : SIGNATURES) {
            if (startsWith(content, signature)) {
                return true;
            }
        }
        return false;
    }

    private static boolean startsWith(byte[] content, byte[] prefix) {
        if (content.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (content[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }
}
