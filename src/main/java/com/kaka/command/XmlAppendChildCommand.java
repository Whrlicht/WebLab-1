package com.kaka.command;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;

/**
 * 在父元素末尾追加子元素的命令（支持undo）
 */
public class XmlAppendChildCommand implements Command {
    private final XmlDocument document;
    private final String tag;
    private final String newId;
    private final String parentId;
    private final String text;

    // undo 信息
    private XmlElement createdElement;

    public XmlAppendChildCommand(XmlDocument document, String tag, String newId, String parentId, String text) {
        this.document = document;
        this.tag = tag;
        this.newId = newId;
        this.parentId = parentId;
        this.text = text;
    }

    @Override
    public void execute() {
        if (document.containsId(newId)) {
            throw new IllegalArgumentException("元素ID已存在: " + newId);
        }
        XmlElement parent = document.getById(parentId);
        if (parent == null) throw new IllegalArgumentException("父元素不存在: " + parentId);

        createdElement = new XmlElement(tag, newId);
        createdElement.setText(text == null ? "" : text);
        parent.addChild(createdElement);
        document.registerRecursively(createdElement);
    }

    @Override
    public void undo() {
        if (createdElement == null) return;
        XmlElement parent = (XmlElement) createdElement.getParent();
        if (parent != null) {
            parent.removeChild(createdElement);
        }
        document.unregisterRecursively(createdElement);
    }
}
