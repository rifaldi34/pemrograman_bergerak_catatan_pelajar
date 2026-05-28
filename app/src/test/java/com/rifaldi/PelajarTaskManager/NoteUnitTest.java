package com.rifaldi.PelajarTaskManager;

import org.junit.Test;
import static org.junit.Assert.*;

public class NoteUnitTest {
    @Test
    public void noteCreation_isCorrect() {
        Note note = new Note("1", "Study Guide", "Read Pertemuan 04 notes", "High", true, "2026-05-24 15:00");
        
        assertEquals("1", note.getId());
        assertEquals("Study Guide", note.getTitle());
        assertEquals("Read Pertemuan 04 notes", note.getContent());
        assertEquals("High", note.getPriority());
        assertTrue(note.isStarred());
        assertEquals("2026-05-24 15:00", note.getReminder());
    }

    @Test
    public void noteMutators_areCorrect() {
        Note note = new Note("2", "Draft Title", "Draft Content", "Low", false, "");
        
        note.setTitle("Updated Title");
        note.setContent("Updated Content");
        note.setPriority("High");
        note.setStarred(true);
        note.setReminder("2026-06-01 10:00");

        assertEquals("Updated Title", note.getTitle());
        assertEquals("Updated Content", note.getContent());
        assertEquals("High", note.getPriority());
        assertTrue(note.isStarred());
        assertEquals("2026-06-01 10:00", note.getReminder());
    }
}
