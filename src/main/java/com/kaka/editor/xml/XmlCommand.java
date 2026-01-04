package com.kaka.editor.xml;

import java.util.List;

public class XmlCommand {

    private final XmlDocument document = new XmlDocument();

    public XmlDocument getDocument() {
        return document;
    }

    /* ========== insert-before ========== */
    public void insertBefore(String tag, String newId, String targetId, String text) {
        if (document.containsId(newId)) {
            throw new IllegalArgumentException("元素ID已存在: " + newId);
        }

        XmlElement target = document.getById(targetId);
        if (target == null) {
            throw new IllegalArgumentException("目标元素不存在: " + targetId);
        }

        XmlNode parent = target.getParent();
        if (parent == null) {
            throw new IllegalArgumentException("不能在根元素前插入元素");
        }

        XmlElement newElement = new XmlElement(tag, newId);
        newElement.setText(text);

        List<XmlNode> siblings = parent.getChildren();
        int index = siblings.indexOf(target);
        newElement.setParent(parent);
        siblings.add(index, newElement);

        document.register(newElement);
    }

    /* ========== append-child ========== */
    public void appendChild(String tag, String newId, String parentId, String text) {
        if (document.containsId(newId)) {
            throw new IllegalArgumentException("元素ID已存在: " + newId);
        }

        XmlElement parent = document.getById(parentId);
        if (parent == null) {
            throw new IllegalArgumentException("父元素不存在: " + parentId);
        }

        XmlElement child = new XmlElement(tag, newId);
        child.setText(text);

        parent.addChild(child);
        document.register(child);
    }

    /* ========== edit-id ========== */
    public void editId(String oldId, String newId) {
        if (!document.containsId(oldId)) {
            throw new IllegalArgumentException("元素不存在: " + oldId);
        }
        if (document.containsId(newId)) {
            throw new IllegalArgumentException("目标ID已存在: " + newId);
        }

        XmlElement element = document.getById(oldId);
        if (element == document.getRoot()) {
            System.out.println("警告：不建议修改根元素ID");
        }

        // 先递归注销当前元素及子元素的 id 映射
        document.unregisterRecursively(element);
        // 修改 id
        element.setId(newId);
        // 递归重新注册当前元素及其子元素
        document.registerRecursively(element);
    }

    /* ========== edit-text ========== */
    public void editText(String elementId, String text) {
        XmlElement element = document.getById(elementId);
        if (element == null) {
            throw new IllegalArgumentException("元素不存在: " + elementId);
        }
        element.setText(text);
    }

    /* ========== delete ========== */
    public void delete(String elementId) {
        XmlElement element = document.getById(elementId);
        if (element == null) {
            throw new IllegalArgumentException("元素不存在: " + elementId);
        }
        if (element == document.getRoot()) {
            throw new IllegalArgumentException("不能删除根元素");
        }

        XmlNode parent = element.getParent();
        parent.removeChild(element);
        document.unregisterRecursively(element);
    }

    /* ========== xml-tree ========== */
    public void printTree() {
        new XmlTreePrinter().print(document.getRoot(), "", true);
    }
}
