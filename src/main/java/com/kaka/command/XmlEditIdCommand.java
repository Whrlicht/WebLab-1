package com.kaka.command;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;

/**
 * 修改元素ID命令，支持撤销（把id改回原值）
 */
public class XmlEditIdCommand implements Command {
    private final XmlDocument document;
    private final String oldId;
    private final String newId;

    public XmlEditIdCommand(XmlDocument document, String oldId, String newId) {
        this.document = document;
        this.oldId = oldId;
        this.newId = newId;
    }

    @Override
    public void execute() {
        if (!document.containsId(oldId)) throw new IllegalArgumentException("元素不存在: " + oldId);
        if (document.containsId(newId)) throw new IllegalArgumentException("目标ID已存在: " + newId);

        XmlElement el = document.getById(oldId);
        if (el == document.getRoot()) {
            System.out.println("警告：不建议修改根元素ID");
        }

        document.unregisterRecursively(el);
        el.setId(newId);
        document.registerRecursively(el);
    }

    @Override
    public void undo() {
        XmlElement el = document.getById(newId);
        if (el == null) return;
        document.unregisterRecursively(el);
        el.setId(oldId);
        document.registerRecursively(el);
    }
}
