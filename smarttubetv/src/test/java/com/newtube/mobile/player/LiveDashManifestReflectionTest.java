package com.newtube.mobile.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.media3.exoplayer.dash.manifest.DashManifest;
import androidx.media3.exoplayer.dash.manifest.Period;
import androidx.media3.exoplayer.dash.manifest.Representation;
import androidx.media3.exoplayer.dash.manifest.SegmentBase;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

/**
 * {@link LiveDashManifestParser} reads and writes these media3 fields by name, and a missing one
 * fails quietly on the phone (live rewind stops working). A media3 upgrade that renames, moves or
 * retypes one fails here instead.
 */
public class LiveDashManifestReflectionTest {
    @Test
    public void fieldsTheLiveParserUsesStillExist() {
        assertEquals(long.class, field(Period.class, "startMs").getType());
        assertEquals(long.class, field(DashManifest.class, "publishTimeMs").getType());
        assertTrue(SegmentBase.class.isAssignableFrom(
                field(Representation.MultiSegmentRepresentation.class, "segmentBase").getType()));
        assertEquals(long.class, field(SegmentBase.SegmentList.class, "presentationTimeOffset").getType());
        assertEquals(long.class, field(SegmentBase.SegmentList.class, "startNumber").getType());
        assertTrue(List.class.isAssignableFrom(
                field(SegmentBase.SegmentList.class, "mediaSegments").getType()));
        assertTrue(List.class.isAssignableFrom(
                field(SegmentBase.SegmentList.class, "segmentTimeline").getType()));
        assertEquals(long.class, field(SegmentBase.SegmentTimelineElement.class, "duration").getType());
        assertEquals(long.class, field(SegmentBase.SegmentTimelineElement.class, "startTime").getType());
    }

    private static Field field(Class<?> type, String name) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // look in the superclass, as Helpers.getDeclaredField does
            }
        }
        throw new AssertionError(type.getName() + " has no field " + name);
    }
}
