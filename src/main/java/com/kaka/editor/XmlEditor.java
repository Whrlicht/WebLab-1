package com.kaka.editor;

import com.kaka.editor.xml.XmlCommand;
import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;
import com.kaka.editor.xml.XmlNode;
import com.kaka.command.Command;
import com.kaka.command.XmlAppendChildCommand;
import com.kaka.command.XmlInsertBeforeCommand;
import com.kaka.command.XmlDeleteElementCommand;
import com.kaka.command.XmlEditIdCommand;
import com.kaka.command.XmlEditTextCommand;

import java.util.Stack;

/**
 * 最小化的 XML 编辑器包装类，便于后续集成到工作区。
 * 当前实现直接调用 XmlCommand 执行修改，并提供简单的序列化为 XML 字符串的方法。
 */
public class XmlEditor implements Editor {
    private String filename;
    private final XmlCommand xmlCommand = new XmlCommand();
    private boolean modified = false;
    private boolean loggingEnabled = false;
    private java.util.Set<String> logExclusions = new java.util.HashSet<>();
    private Stack<Command> undoStack = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();

    public XmlEditor(String filename) {
        this.filename = filename;
        XmlDocument doc = getDocument();
        if (!doc.containsId("root")) {
            XmlElement visibleRoot = new XmlElement("root", "root");
            XmlElement artificial = doc.getRoot();
            artificial.addChild(visibleRoot);
            visibleRoot.setParent(artificial);
            doc.register(visibleRoot);
        }
    }

    public XmlDocument getDocument() {
        return xmlCommand.getDocument();
    }

    public XmlCommand getXmlCommand() {
        return xmlCommand;
    }

    /**
     * 在父元素末尾追加子元素（通过命令模式，支持 undo/redo）
     */
    public void appendChild(String tag, String newId, String parentId, String text) {
        Command c = new XmlAppendChildCommand(getDocument(), tag, newId, parentId, text);
        c.execute();
        undoStack.push(c);
        redoStack.clear();
        setModified(true);
    }

    /**
     * 在目标元素之前插入元素（通过命令模式）
     */
    public void insertBefore(String tag, String newId, String targetId, String text) {
        Command c = new XmlInsertBeforeCommand(getDocument(), tag, newId, targetId, text);
        c.execute();
        undoStack.push(c);
        redoStack.clear();
        setModified(true);
    }

    public void deleteElement(String elementId) {
        Command c = new XmlDeleteElementCommand(getDocument(), elementId);
        c.execute();
        undoStack.push(c);
        redoStack.clear();
        setModified(true);
    }

    public void editId(String oldId, String newId) {
        Command c = new XmlEditIdCommand(getDocument(), oldId, newId);
        c.execute();
        undoStack.push(c);
        redoStack.clear();
        setModified(true);
    }

    public void editText(String elementId, String text) {
        Command c = new XmlEditTextCommand(getDocument(), elementId, text);
        c.execute();
        undoStack.push(c);
        redoStack.clear();
        setModified(true);
    }

    public boolean undo() {
        if (!undoStack.isEmpty()) {
            Command c = undoStack.pop();
            c.undo();
            redoStack.push(c);
            setModified(true);
            return true;
        }
        return false;
    }

    public boolean redo() {
        if (!redoStack.isEmpty()) {
            Command c = redoStack.pop();
            c.execute();
            undoStack.push(c);
            setModified(true);
            return true;
        }
        return false;
    }

    @Override
    public String getFilename() {
        return filename;
    }

    @Override
    public void setFilename(String filename) {
        this.filename = filename;
    }

    @Override
    public String getContent() {
        // 简单序列化为 XML 字符串
        StringBuilder sb = new StringBuilder();
        if (isLoggingEnabled()) {
            sb.append("# log\n");
        }
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        // The document uses an internal artificial container root to avoid
        // id collisions. Do not serialize that container tag to disk — instead
        // serialize each visible child element as a top-level element so the
        // saved XML matches normal XML files.
        XmlElement container = getDocument().getRoot();
        for (XmlNode child : container.getChildren()) {
            if (child instanceof XmlElement) {
                serializeElement((XmlElement) child, sb, 0);
            }
        }
        return sb.toString();
    }

    private void serializeElement(XmlElement e, StringBuilder sb, int indent) {
        String indentStr = "";
        for (int i = 0; i < indent; i++) indentStr += "    ";

        sb.append(indentStr).append('<').append(e.getTag()).append(" id=\"")
                .append(e.getId()).append("\">");

        String text = e.getText();
        if (text != null && !text.isEmpty()) {
            sb.append(escapeXml(text));
        }

        if (!e.getChildren().isEmpty()) {
            sb.append('\n');
            for (int i = 0; i < e.getChildren().size(); i++) {
                if (e.getChildren().get(i) instanceof XmlElement) {
                    serializeElement((XmlElement) e.getChildren().get(i), sb, indent + 1);
                }
            }
            sb.append(indentStr);
        }

        sb.append("</").append(e.getTag()).append(">\n");
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    @Override
    public boolean isModified() {
        return modified;
    }

    @Override
    public void setModified(boolean modified) {
        this.modified = modified;
    }

    @Override
    public boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    @Override
    public void setLoggingEnabled(boolean enabled) {
        this.loggingEnabled = enabled;
    }

    @Override
    public java.util.Set<String> getLogExclusions() {
        return new java.util.HashSet<>(this.logExclusions);
    }

    @Override
    public void setLogExclusions(java.util.Set<String> exclusions) {
        this.logExclusions.clear();
        if (exclusions != null) this.logExclusions.addAll(exclusions);
    }
}
