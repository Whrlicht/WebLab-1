package com.kaka.command;

import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;
 
/**
 * 删除元素命令（支持undo，通过保存被删除子树和父结构恢复）
 */
public class XmlDeleteElementCommand implements Command {
    private final XmlDocument document;
    private final String elementId;

    // undo 信息
    private XmlElement removedElement;
    private XmlElement parent;
    private int indexInParent = -1;

    public XmlDeleteElementCommand(XmlDocument document, String elementId) {
        this.document = document;
        this.elementId = elementId;
    }

    @Override
    public void execute() {
        XmlElement el = document.getById(elementId);
        if (el == null) throw new IllegalArgumentException("元素不存在: " + elementId);
        if (el == document.getRoot()) throw new IllegalArgumentException("不能删除根元素");

        parent = (XmlElement) el.getParent();
        if (parent == null) throw new IllegalArgumentException("父元素为空");

        // 保存被删除元素引用（保留子树）
        removedElement = el;
        indexInParent = parent.getChildren().indexOf(el);

        parent.removeChild(el);
        document.unregisterRecursively(el);
    }

    @Override
    public void undo() {
        if (removedElement == null || parent == null) return;
        // 恢复父子关系
        if (indexInParent >= 0 && indexInParent <= parent.getChildren().size()) {
            parent.getChildren().add(indexInParent, removedElement);
            removedElement.setParent(parent);
        } else {
            parent.addChild(removedElement);
        }
        document.registerRecursively(removedElement);
    }
}
