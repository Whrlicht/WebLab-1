package com.kaka.command;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;

/**
 * 修改元素文本命令（支持undo）
 */
public class XmlEditTextCommand implements Command {
    private final XmlDocument document;
    private final String elementId;
    private final String newText;

    private String oldText;

    public XmlEditTextCommand(XmlDocument document, String elementId, String newText) {
        this.document = document;
        this.elementId = elementId;
        this.newText = newText == null ? "" : newText;
    }

    @Override
    public void execute() {
        XmlElement el = document.getById(elementId);
        if (el == null) throw new IllegalArgumentException("元素不存在: " + elementId);
        oldText = el.getText();
        el.setText(newText);
    }

    @Override
    public void undo() {
        XmlElement el = document.getById(elementId);
        if (el == null) return;
        el.setText(oldText == null ? "" : oldText);
    }
}
