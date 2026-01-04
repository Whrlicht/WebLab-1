package com.kaka.command;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;
import com.kaka.editor.xml.XmlNode;

/**
 * 在目标元素之前插入新元素（支持undo）
 */
public class XmlInsertBeforeCommand implements Command {
    private final XmlDocument document;
    private final String tag;
    private final String newId;
    private final String targetId;
    private final String text;

    private XmlElement createdElement;

    public XmlInsertBeforeCommand(XmlDocument document, String tag, String newId, String targetId, String text) {
        this.document = document;
        this.tag = tag;
        this.newId = newId;
        this.targetId = targetId;
        this.text = text;
    }

    @Override
    public void execute() {
        if (document.containsId(newId)) throw new IllegalArgumentException("元素ID已存在: " + newId);
        XmlElement target = document.getById(targetId);
        if (target == null) throw new IllegalArgumentException("目标元素不存在: " + targetId);

        XmlNode parent = target.getParent();
        if (!(parent instanceof XmlElement)) throw new IllegalArgumentException("不能在根元素前插入元素");

        XmlElement p = (XmlElement) parent;
        createdElement = new XmlElement(tag, newId);
        createdElement.setText(text == null ? "" : text);

        int idx = p.getChildren().indexOf(target);
        createdElement.setParent(p);
        p.getChildren().add(idx, createdElement);
        document.registerRecursively(createdElement);
    }

    @Override
    public void undo() {
        if (createdElement == null) return;
        XmlElement parent = (XmlElement) createdElement.getParent();
        if (parent != null) parent.removeChild(createdElement);
        document.unregisterRecursively(createdElement);
    }
}
