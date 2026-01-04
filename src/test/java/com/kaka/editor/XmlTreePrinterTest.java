package com.kaka.editor;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;
import com.kaka.editor.xml.XmlNode;
import com.kaka.editor.xml.XmlTreePrinter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.assertTrue;

public class XmlTreePrinterTest {

    @Test
    public void testPrintSimpleTree() throws Exception {
        XmlDocument doc = new XmlDocument();
        XmlElement root = doc.getRoot();

        XmlElement bookstore = new XmlElement("bookstore", "bookstore");
        XmlElement book1 = new XmlElement("book", "book1");
        XmlElement title1 = new XmlElement("title", "title1");
        title1.setText("Everyday Italian");

        book1.addChild(title1);
        bookstore.addChild(book1);
        root.addChild(bookstore);

        // register ids
        doc.registerRecursively(bookstore);

        XmlTreePrinter printer = new XmlTreePrinter();

        // capture stdout
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream oldOut = System.out;
        System.setOut(ps);

        try {
            // print each top-level child (mimic Main behavior)
            for (int i = 0; i < root.getChildren().size(); i++) {
                boolean last = (i == root.getChildren().size() - 1);
                XmlNode node = root.getChildren().get(i);
                printer.print(node, "", last);
            }
        } finally {
            System.out.flush();
            System.setOut(oldOut);
        }

        String output = baos.toString("UTF-8");

    // basic expectations (relaxed to avoid exact whitespace/box-drawing differences)
    assertTrue(output.contains("bookstore"));
    assertTrue(output.contains("book1"));
    assertTrue(output.contains("title1"));
    assertTrue(output.contains("Everyday Italian"));
    }
}
