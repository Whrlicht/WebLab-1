package com.kaka.workspace;

import com.kaka.editor.Editor;
import com.kaka.editor.TextEditor;
import com.kaka.editor.XmlEditor;
import com.kaka.editor.xml.XmlElement;
import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlNode;
import com.kaka.observer.Observer;
import com.kaka.observer.Subject;

import java.io.*;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作区类，管理当前会话的全局状态
 */
public class Workspace implements Subject {
    private Map<String, Editor> editors;  // 已打开的文件编辑器
    private Editor activeEditor;          // 当前活动编辑器
    // 统计编辑时长（毫秒）。键为编辑器 filename
    private Map<String, Long> accumulatedMillis = new HashMap<>();
    // 活动文件开始计时的时间戳（毫秒），0 表示没有正在计时的文件
    private long activeStartMillis = 0L;
    private List<Observer> observers;         // 观察者列表
    private static final String WORKSPACE_FILE = ".workspace.state";
    private static final String TEXT_FILE_DIR = "WorkSpace/TextFile";
    
    /**
     * 构造函数
     */
    public Workspace() {
        this.editors = new HashMap<>();
        this.activeEditor = null;
        this.observers = new ArrayList<>();
    }
    
    /**
     * 加载文件到工作区
     * @param filename 文件名
     * @return 是否成功加载
     */
    public boolean loadFile(String filename) {
        try {
            // 确保文件路径正确
            File file;
            // bugfix：真正确保文件路径正确，不会无限复制延长路径
            String normalizedPrefix = TEXT_FILE_DIR.replace("/", File.separator);
            if (Paths.get(filename).isAbsolute()
                    || filename.startsWith(TEXT_FILE_DIR)
                    || filename.startsWith(normalizedPrefix)) {
                file = new File(filename);
            } else {
                file = new File(TEXT_FILE_DIR, filename);
            }
            
            // 确保目录存在
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            
            String resolvedPath = file.getPath();
            if (!file.exists()) {
                // 文件不存在，创建新文件
                TextEditor editor = new TextEditor(resolvedPath);
                editors.put(resolvedPath, editor);
                setActiveEditor(editor);
                notifyObservers("load" , resolvedPath);
                return true;
            }
            
            // 读取文件内容
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }
            
            // 日志状态由TextEditor构造函数自动管理

            String resolvedContentPath = resolvedPath;
            String lower = resolvedContentPath.toLowerCase();
            if (lower.endsWith(".xml")) {
                // 使用 XmlEditor 并解析为 XmlDocument
                XmlEditor xmlEditor = new XmlEditor(resolvedContentPath);
                XmlDocument doc = xmlEditor.getDocument();

                // 清除现有根子节点，并注销它们在 idMap 中的注册，避免残留 id 导致后续注册冲突
                XmlElement root = doc.getRoot();
                for (XmlNode child : new ArrayList<>(root.getChildren())) {
                    if (child instanceof XmlElement) {
                        // unregister recursively will remove child and all descendants from id map
                        doc.unregisterRecursively((XmlElement) child);
                    }
                    root.removeChild(child);
                }

                // 如果首行包含日志配置（例如 # log -e append -e delete），为 XmlEditor 设置日志开关与排除项
                String contentStr = content.toString();
                if (contentStr.length() > 0) {
                    String[] lines = contentStr.split("\\r?\\n");
                    if (lines.length > 0) {
                        String first = lines[0].trim();
                        if (first.startsWith("# log")) {
                            xmlEditor.setLoggingEnabled(true);
                            // 解析 -e 选项
                            java.util.Set<String> exclusions = new java.util.HashSet<>();
                            String[] toks = first.split("\\s+");
                            for (int i = 2; i < toks.length; i++) {
                                String t = toks[i];
                                if ("-e".equals(t) && i + 1 < toks.length) {
                                    String cmd = toks[++i];
                                    if (cmd != null && !cmd.isEmpty()) {
                                        exclusions.add(cmd);
                                    }
                                }
                            }
                            xmlEditor.setLogExclusions(exclusions);
                        }
                    }
                }

                // 解析简单 XML（只解析标签名、id 属性和文本内容）
                try {
                    parseXmlIntoDocument(content.toString(), doc);
                } catch (IllegalArgumentException ex) {
                    System.err.println("解析 XML 文件失败: " + ex.getMessage());
                    return false;
                }

                editors.put(resolvedContentPath, xmlEditor);
                setActiveEditor(xmlEditor);
                notifyObservers("load", resolvedContentPath);
                return true;
            }

            // 创建文本编辑器并添加到工作区
            TextEditor editor = new TextEditor(resolvedPath, content.toString());
            editors.put(resolvedPath, editor);
            setActiveEditor(editor);

            notifyObservers("load", resolvedPath);
            return true;
        } catch (IOException e) {
            System.err.println("加载文件失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 保存当前活动文件
     * @return 是否成功保存
     */
    public boolean saveFile() {
        if (activeEditor == null) {
            System.err.println("没有活动文件可保存");
            return false;
        }

        return saveFileAs(activeEditor.getFilename());
    }
    
    /**
     * 另存为文件
     * @param filename 新文件名
     * @return 是否成功保存
     */
    public boolean saveFileAs(String filename) {
        if (activeEditor == null) {
            System.err.println("没有活动文件可保存");
            return false;
        }
        
        try {
            // 确保文件路径正确
            File file;
            String normalizedPrefix = TEXT_FILE_DIR.replace("/", File.separator);
            if (filename.startsWith("/") || filename.contains(":") || filename.startsWith(TEXT_FILE_DIR)
                    || filename.startsWith(normalizedPrefix)) {
                // 绝对路径或已经是完整的相对路径，直接使用
                file = new File(filename);
            } else {
                // 相对路径，保存到TextFile目录
                file = new File(TEXT_FILE_DIR, filename);
            }
            String resolvedPath = file.getPath();
            
            // 确保目录存在
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(activeEditor.getContent());
            }
            
            // 更新编辑器的文件名和修改状态
            String oldFilename = activeEditor.getFilename();
            activeEditor.setFilename(resolvedPath);
            activeEditor.setModified(false);

            // 更新编辑器映射
            editors.remove(oldFilename);
            editors.put(resolvedPath, activeEditor);
            
            notifyObservers("save", resolvedPath);
            return true;
        } catch (IOException e) {
            System.err.println("保存文件失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 简单 XML 解析器：解析元素标签、id 属性与文本内容，构建到传入的 XmlDocument。
     * 此解析器不支持注释、CDATA、自闭合标签或复杂属性解析，仅用于实验简化场景。
     */
    private void parseXmlIntoDocument(String xml, XmlDocument document) {
        if (xml == null || xml.trim().isEmpty()) return;

        // If the file begins with a '#'-style log configuration line, strip that line
        // so the XML parser sees only XML content. e.g. "# log -e append" on first line.
    String parseXml = xml;
        // detect first non-empty line
        int firstNewline = parseXml.indexOf('\n');
        if (firstNewline >= 0) {
            String firstLine = parseXml.substring(0, firstNewline).trim();
            if (firstLine.startsWith("#")) {
                // remove first line and continue parsing remaining content
                parseXml = parseXml.substring(firstNewline + 1);
            }
        }

        java.util.regex.Pattern tagPattern = java.util.regex.Pattern.compile("<(/?)(\\w+)([^>]*)>");
        java.util.regex.Pattern idPattern = java.util.regex.Pattern.compile("id=\"([^\"]+)\"");

        java.util.Stack<XmlElement> stack = new java.util.Stack<>();
        XmlElement artificialRoot = document.getRoot();
        stack.push(artificialRoot);

        java.util.regex.Matcher matcher = tagPattern.matcher(parseXml);
        int lastIndex = 0;
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();

            // 文本节点在上一个标签结束与当前标签开始之间
            if (start > lastIndex) {
                String text = parseXml.substring(lastIndex, start).trim();
                if (!text.isEmpty()) {
                    XmlElement current = stack.peek();
                    String existing = current.getText();
                    if (existing == null || existing.isEmpty()) current.setText(text);
                    else current.setText(existing + " " + text);
                }
            }

            String closing = matcher.group(1); // '/' if closing
            String tagName = matcher.group(2);
            String attrText = matcher.group(3);

            String tagSnippet = parseXml.substring(matcher.start(), matcher.end());
            if (tagSnippet.startsWith("<?")) {
                // 忽略 XML declaration
                lastIndex = end;
                continue;
            }

            if ("/".equals(closing)) {
                // closing tag
                if (stack.size() > 1) stack.pop();
            } else {
                // opening tag
                String id = null;
                java.util.regex.Matcher idm = idPattern.matcher(attrText);
                if (idm.find()) id = idm.group(1);

                if (id == null) {
                    throw new IllegalArgumentException("解析错误: 元素缺少 id 属性: " + tagName);
                }

                XmlElement el = new XmlElement(tagName, id);
                XmlElement parent = stack.peek();
                parent.addChild(el);
                // register will validate uniqueness
                document.register(el);
                stack.push(el);
            }

            lastIndex = end;
        }

        // 处理尾部文本
        if (lastIndex < xml.length()) {
            String tail = xml.substring(lastIndex).trim();
            if (!tail.isEmpty()) {
                XmlElement current = stack.peek();
                current.setText((current.getText() == null ? "" : current.getText()) + tail);
            }
        }
    }
    
    /**
     * 关闭当前活动文件
     * @return 是否成功关闭
     */
    public boolean closeFile() {
        if (activeEditor == null) {
            System.err.println("没有活动文件可关闭");
            return false;
        }

        String filename = activeEditor.getFilename();
        return closeFile(filename);
    }
    
    /**
     * 关闭指定文件
     * @param filename 文件名
     * @return 是否成功关闭
     */
    public boolean closeFile(String filename) {
        if (!editors.containsKey(filename)) {
            System.err.println("文件未打开: " + filename);
            return false;
        }

        // 先通知观察者，再移除编辑器，确保日志记录正确的文件名
        notifyObservers("close" , filename);

        // 停止计时并移除累计记录
        stopTimingFor(filename);
        accumulatedMillis.remove(filename);

        // 如果是当前活动文件，需要选择新的活动文件
        if (activeEditor != null && activeEditor.getFilename().equals(filename)) {
            editors.remove(filename);
            Editor next = editors.isEmpty() ? null : editors.values().iterator().next();
            setActiveEditor(next);
        } else {
            editors.remove(filename);
        }

        return true;
    }
    
    /**
     * 切换到指定文件
     * @param filename 文件名
     * @return 是否成功切换
     */
    public boolean switchFile(String filename) {
        if (!editors.containsKey(filename)) {
            System.err.println("文件未打开: " + filename);
            return false;
        }
        setActiveEditor(editors.get(filename));
        notifyObservers("switch" , filename);
        return true;
    }
    
    /**
     * 列出所有打开的文件
     * @return 打开的文件列表
     */
    public List<String> listFiles() {
        return new ArrayList<>(editors.keySet());
    }
    
    /**
     * 保存工作区状态
     * @return 是否成功保存
     */
    public boolean saveState() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(WORKSPACE_FILE))) {
            WorkspaceMemento memento = new WorkspaceMemento(this);
            oos.writeObject(memento);
            return true;
        } catch (IOException e) {
            System.err.println("保存工作区状态失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 恢复工作区状态
     * @return 是否成功恢复
     */
    public boolean restoreState() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(WORKSPACE_FILE))) {
            WorkspaceMemento memento = (WorkspaceMemento) ois.readObject();
            memento.restore(this);
            return true;
        } catch (FileNotFoundException e) {
            // 工作区文件不存在，正常启动
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("恢复工作区状态失败: " + e.getMessage());
            return false;
        }
    }
    
    // 观察者模式实现
    @Override
    public void registerObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(String event,String filename) {
        for (Observer observer : observers) {
            observer.update(event,filename);
        }
    }
    
    // getter和setter方法
    public Map<String, Editor> getEditors() {
        // 返回编辑器的浅拷贝，避免外部直接修改内部结构
        return new HashMap<>(editors);
    }

    public void setEditors(Map<String, Editor> editors) {
        this.editors = new HashMap<>();
        if (editors != null) this.editors.putAll(editors);
    }
    
    public Editor getActiveEditor() {
        return activeEditor;
    }
    
    public void setActiveEditor(Editor activeEditor) {
        // Stop timing previous active editor
        if (this.activeEditor != null && this.activeEditor.getFilename() != null) {
            stopTimingFor(this.activeEditor.getFilename());
        }

        this.activeEditor = activeEditor;

        // Start timing new active editor
        if (this.activeEditor != null && this.activeEditor.getFilename() != null) {
            startTimingFor(this.activeEditor);
        }
    }

    /**
     * 启动对指定编辑器的计时（内部使用）。
     */
    private void startTimingFor(Editor editor) {
        if (editor == null) return;
        String filename = editor.getFilename();
        // 初始化累计时间为0（如果不存在）
        accumulatedMillis.putIfAbsent(filename, 0L);
        activeStartMillis = System.currentTimeMillis();
    }

    /**
     * 停止对指定文件名的计时（内部使用）。
     */
    private void stopTimingFor(String filename) {
        if (filename == null || activeStartMillis == 0L) return;
        if (this.activeEditor != null && filename.equals(this.activeEditor.getFilename())) {
            long delta = System.currentTimeMillis() - activeStartMillis;
            accumulatedMillis.put(filename, accumulatedMillis.getOrDefault(filename, 0L) + delta);
            activeStartMillis = 0L;
        }
    }

    /**
     * 获取指定文件当前会话累计编辑时长（毫秒），包含正在计时的部分。
     */
    public long getEditingDurationMillis(String filename) {
        long acc = accumulatedMillis.getOrDefault(filename, 0L);
        if (activeEditor != null && activeEditor.getFilename().equals(filename) && activeStartMillis > 0) {
            acc += System.currentTimeMillis() - activeStartMillis;
        }
        return acc;
    }

    /**
     * 格式化时长为可读字符串（lab2 规定的显示规则）。
     */
    public static String formatDurationMillis(long ms) {
        long seconds = ms / 1000;
        if (seconds < 60) {
            return seconds + "秒";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + "分钟";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            long remMinutes = minutes % 60;
            return hours + "小时" + remMinutes + "分钟";
        }
        long days = hours / 24;
        long remHours = hours % 24;
        return days + "天" + remHours + "小时";
    }
    

}