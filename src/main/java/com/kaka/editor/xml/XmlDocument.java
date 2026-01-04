package com.kaka.editor.xml;

import java.util.HashMap;
import java.util.Map;

public class XmlDocument {

    private final XmlElement root;
    private final Map<String, XmlElement> idMap = new HashMap<>();

    public XmlDocument() {
        //添加人工根元素，避免与用户XML元素ID冲突
        root = new XmlElement("__artificial_root__", "__artificial_root__");
        idMap.put("__artificial_root__", root);
    }

    public XmlElement getRoot() {
        return root;
    }

    public XmlElement getById(String id) {
        return idMap.get(id);
    }

    public boolean containsId(String id) {
        return idMap.containsKey(id);
    }

    public void register(XmlElement element) {
        String id = element.getId();
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("元素必须包含非空 id: tag=" + element.getTag());
        }
        if (idMap.containsKey(id)) {
            throw new IllegalArgumentException("元素ID已存在: " + id);
        }
        idMap.put(id, element);
    }

    /**
     * 注册元素及其子元素到 idMap 中（递归）。
     */
    public void registerRecursively(XmlElement element) {
        if (element == null) return;
        
        register(element);
        for (XmlNode child : element.getChildren()) {
            if (child instanceof XmlElement) {
                registerRecursively((XmlElement) child);
            }
        }
    }

    /**
     * 注销元素及其子元素的 id 映射（递归）。
     */
    public void unregisterRecursively(XmlElement element) {
        if (element == null) return;
        // 先递归移除子节点映射，再移除自身，避免子节点遗留
        for (XmlNode child : element.getChildren()) {
            if (child instanceof XmlElement) {
                unregisterRecursively((XmlElement) child);
            }
        }
        idMap.remove(element.getId());
    }
}
