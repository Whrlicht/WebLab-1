package com.kaka.editor.xml;

import java.util.List;

public interface XmlNode {

    String getTag();
    String getId();
    String getText();

    void setText(String text);
    void setId(String newId);

    XmlNode getParent();
    void setParent(XmlNode parent);

    List<XmlNode> getChildren();

    void addChild(XmlNode child);
    void removeChild(XmlNode child);
}
