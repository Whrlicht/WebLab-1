package com.kaka.editor.xml;

import java.util.ArrayList;
import java.util.List;

public class XmlElement implements XmlNode {

    private final String tag;
    private String id;
    private String text = "";

    private XmlNode parent;
    private final List<XmlNode> children = new ArrayList<>();

    public XmlElement(String tag, String id) {
        this.tag = tag;
        this.id = id;
    }

    @Override
    public String getTag() {
        return tag;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public void setText(String text) {
        this.text = (text == null) ? "" : text;
    }

    @Override
    public void setId(String newId) {
        this.id = newId;
    }

    @Override
    public XmlNode getParent() {
        return parent;
    }

    @Override
    public void setParent(XmlNode parent) {
        this.parent = parent;
    }

    @Override
    public List<XmlNode> getChildren() {
        return children;
    }

    @Override
    public void addChild(XmlNode child) {
        child.setParent(this);
        children.add(child);
    }

    @Override
    public void removeChild(XmlNode child) {
        children.remove(child);
        child.setParent(null);
    }
}
