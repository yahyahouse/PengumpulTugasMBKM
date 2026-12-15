package com.fasilkom.pengumpulmbkm.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UploadedFilesTest {

    @Test
    void acceptsPdfPngAndJpegByContent() {
        assertTrue(UploadedFiles.isPdfOrImage("%PDF-1.7".getBytes()));
        assertTrue(UploadedFiles.isPdfOrImage(new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D}));
        assertTrue(UploadedFiles.isPdfOrImage(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00}));
    }

    @Test
    void rejectsOtherContentEmptyAndNull() {
        assertFalse(UploadedFiles.isPdfOrImage("MZ executable".getBytes()));
        assertFalse(UploadedFiles.isPdfOrImage("%PD".getBytes()));
        assertFalse(UploadedFiles.isPdfOrImage(new byte[0]));
        assertFalse(UploadedFiles.isPdfOrImage(null));
    }
}
