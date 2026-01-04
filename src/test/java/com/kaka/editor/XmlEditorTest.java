package com.kaka.editor;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class XmlEditorTest {
    private XmlEditor xmlEditor;
    private XmlDocument doc;

    @Before
    public void setUp() {
        xmlEditor = new XmlEditor("test.xml");
        doc = xmlEditor.getDocument();
    }

    @Test
    public void testAppendChildAndUndoRedo() {
        // append a child to root
        xmlEditor.appendChild("item", "a", "root", "Hello");
        XmlElement a = doc.getById("a");
        assertNotNull(a);
        assertEquals("Hello", a.getText());

        // undo should remove it
        assertTrue(xmlEditor.undo());
        assertNull(doc.getById("a"));

        // redo should bring it back
        assertTrue(xmlEditor.redo());
        assertNotNull(doc.getById("a"));
    }

    @Test
    public void testInsertBeforeAndUndoRedo() {
        // prepare two siblings
        xmlEditor.appendChild("item", "b", "root", "B");
        xmlEditor.appendChild("item", "c", "root", "C");

        // insert before c
        xmlEditor.insertBefore("item", "x", "c", "X");
        assertNotNull(doc.getById("x"));

        // undo
        assertTrue(xmlEditor.undo());
        assertNull(doc.getById("x"));

        // redo
        assertTrue(xmlEditor.redo());
        assertNotNull(doc.getById("x"));
    }

    @Test
    public void testDeleteAndUndoRedo() {
        xmlEditor.appendChild("item", "d", "root", "D");
        assertNotNull(doc.getById("d"));

        xmlEditor.deleteElement("d");
        assertNull(doc.getById("d"));

        assertTrue(xmlEditor.undo());
        assertNotNull(doc.getById("d"));

        assertTrue(xmlEditor.redo());
        assertNull(doc.getById("d"));
    }

    @Test
    public void testEditIdAndUndoRedo() {
        xmlEditor.appendChild("item", "e", "root", "E");
        assertNotNull(doc.getById("e"));

        xmlEditor.editId("e", "e2");
        assertNull(doc.getById("e"));
        assertNotNull(doc.getById("e2"));

        assertTrue(xmlEditor.undo());
        assertNotNull(doc.getById("e"));
        assertNull(doc.getById("e2"));
    }

    @Test
    public void testEditTextAndUndoRedo() {
        xmlEditor.appendChild("item", "f", "root", "old");
        assertEquals("old", doc.getById("f").getText());

        xmlEditor.editText("f", "new");
        assertEquals("new", doc.getById("f").getText());

        assertTrue(xmlEditor.undo());
        assertEquals("old", doc.getById("f").getText());
    }
}
