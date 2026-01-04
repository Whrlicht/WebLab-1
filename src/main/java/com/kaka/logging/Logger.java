package com.kaka.logging;

import com.kaka.observer.Observer;
import com.kaka.workspace.Workspace;
import com.kaka.editor.Editor;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 日志类，实现观察者接口，记录命令执行日志
 */
public class Logger implements Observer {
    private boolean enabled;
    private Workspace workspace;
    private SimpleDateFormat dateFormat;
    private static final String DATE_FORMAT = "yyyyMMdd HH:mm:ss";
    private static final String LOG_DIR = "WorkSpace/Logs";
    private String sessionTimestamp;
    // 简单的已知命令列表，用于对 -e 参数进行校验并发出警告
    private static final java.util.Set<String> KNOWN_COMMANDS = new java.util.HashSet<>();

    static {
        String[] cmds = new String[]{
            "append", "insert", "delete", "replace", "undo", "redo", "save", "load",
            "insert-before", "append-child", "edit-id", "edit-text", "xml-tree", "switch",
            "spell-check", "close", "log-on", "log-off"
        };
        for (String c : cmds) KNOWN_COMMANDS.add(c);
    }
    
    /**
     * 构造函数
     * @param workspace 工作区实例
     */
    public Logger(Workspace workspace) {
        this.enabled = true; // 默认启用日志功能
        this.workspace = workspace;
        this.dateFormat = new SimpleDateFormat(DATE_FORMAT);
        this.sessionTimestamp = dateFormat.format(new Date());
        
        // 注册为工作区的观察者
        workspace.registerObserver(this);
        
        // 记录会话开始
        logSessionStart();
    }
    
    /**
     * 记录会话开始
     */
    private void logSessionStart() {
        String logMessage = "session start at " + sessionTimestamp;
        //writeToLogFile(".editor.log", logMessage);
        
        // 为所有已打开的启用了日志的文件记录会话开始
        Map<String, Editor> editors = workspace.getEditors();
        for (Map.Entry<String, Editor> entry : editors.entrySet()) {
            Editor editor = entry.getValue();
            if (editor.isLoggingEnabled()) {
                writeToLogFile("." + editor.getFilename() + ".log", logMessage);
            }
        }
    }
    
    /**
     * 实现观察者接口的update方法
     * @param command 命令
     * @param filename 文件名
     */
    @Override
    public void update(String command, String filename) {
        if (!enabled) {
            return; // 如果全局日志禁用，不记录任何日志
        }
        
        String timestamp = dateFormat.format(new Date());
    String logMessage = timestamp + " " + command + " " + filename;
        
        // 始终写入全局日志文件
        //writeToLogFile(".editor.log", logMessage);
        
        // 提取文件名并记录到对应文件的日志
        if (filename != null) {
            // 检查该文件的编辑器是否启用了日志
            Editor editor = workspace.getEditors().get(filename);
            if (editor != null && editor.isLoggingEnabled()) {
                // 从完整路径中提取简单文件名
                String simpleFilename = new File(filename).getName();
                // 解析命令名（第一个token），并检查是否被该文件配置为排除
                String cmdName = command.split("\\s+")[0];
                java.util.Set<String> excl = editor.getLogExclusions();
                if (excl != null && excl.contains(cmdName)) {
                    // 被排除，不记录
                    return;
                }
                writeToLogFile("." + simpleFilename + ".log", logMessage);
            }
        } else {
            // 对于没有明确文件名的命令（如close不带参数），检查活动文件
            Editor activeEditor = workspace.getActiveEditor();
            if (activeEditor != null && activeEditor.isLoggingEnabled()) {
                // 从完整路径中提取简单文件名
                String simpleFilename = new File(activeEditor.getFilename()).getName();
                // 解析命令名（第一个token），并检查是否被该文件配置为排除
                String cmdName = command.split("\\s+")[0];
                java.util.Set<String> excl = activeEditor.getLogExclusions();
                if (excl != null && excl.contains(cmdName)) {
                    // 被排除，不记录
                    return;
                }
                writeToLogFile("." + simpleFilename + ".log", logMessage);
            }
        }
    }
    
    // 已移除未使用的 extractFilenameFromEvent 帮助方法，保留简单且可读的日志实现
    
    /**
     * 写入日志文件
     * @param filename 日志文件名
     * @param message 日志消息
     */
    private void writeToLogFile(String filename, String message) {
        try {
            // 确保日志目录存在
            File logDir = new File(LOG_DIR);
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            
            // 构建完整的日志文件路径
            // 如果不是日志文件名格式（以.开头），则转换为日志文件名格式
            String logFilename;
            if (filename.startsWith(".")) {
                logFilename = filename;
            } else {
                logFilename = "." + filename + ".log";
            }
            
            File logFile = new File(logDir, logFilename);
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
                writer.write(message);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("警告: 日志写入失败 (" + filename + "): " + e.getMessage());
            // 仅提示警告，不中断程序正常运行
        }
    }
    
    /**
     * 启用日志记录
     */
    public void enable() {
        this.enabled = true;
        System.out.println("全局日志记录已启用");
    }
    
    /**
     * 禁用日志记录
     */
    public void disable() {
        this.enabled = false;
        System.out.println("全局日志记录已禁用");
    }
    
    /**
     * 启用特定文件的日志记录
     * @param filename 文件名
     */
    public void enableFileLogging(String filename) {
            Editor editor = findEditorByFilename(filename);
        if (editor != null) {
            editor.setLoggingEnabled(true);
            System.out.println("文件 " + filename + " 的日志记录已启用");
            // 记录日志启用事件
            // 校验是否存在未识别的排除命令并警告
            java.util.Set<String> excl = editor.getLogExclusions();
            if (excl != null) {
                for (String e : excl) {
                    if (!KNOWN_COMMANDS.contains(e)) {
                        String warn = "警告: 未识别的排除命令: " + e + " (文件: " + filename + ")";
                        System.err.println(warn);
                        // 同时写入该文件的日志以便审计
                        writeToLogFile("." + new File(editor.getFilename()).getName() + ".log", warn);
                    }
                }
            }
            update("log-on",editor.getFilename());
        } else {
            System.err.println("错误: 文件 " + filename + " 未打开");
        }
    }
    
    /**
     * 禁用特定文件的日志记录
     * @param filename 文件名
     */
    public void disableFileLogging(String filename) {
            Editor editor = findEditorByFilename(filename);
        if (editor != null) {
            editor.setLoggingEnabled(false);
            System.out.println("文件 " + filename + " 的日志记录已禁用");
            // 记录日志禁用事件
            update("log-off",filename);
        } else {
            System.err.println("错误: 文件 " + filename + " 未打开");
        }
    }
    
    /**
     * 通过文件名查找编辑器，支持简单文件名和完整路径
     * @param filename 文件名
     * @return 找到的编辑器或null
     */
    private Editor findEditorByFilename(String filename) {
        // 先尝试直接匹配
        Editor editor = workspace.getEditors().get(filename);
        if (editor != null) {
            return editor;
        }
        
        // 如果直接匹配失败，尝试通过文件名查找
        for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
            File file = new File(entry.getKey());
            if (file.getName().equals(filename)) {
                return entry.getValue();
            }
        }
        
        return null;
    }
    
    /**
     * 查看日志记录
     * @param filename 日志文件名或普通文件名
     */
    public void showLog(String filename) {
        // 确保文件名是有效的日志文件名
        String logFilename;
        if (filename.startsWith(".")) {
            // 如果已经是日志文件名（以.开头），直接使用
            logFilename = filename;
        } else {
            // 否则转换为对应的日志文件名
            logFilename = "." + filename + ".log";
        }
        
        // 检查日志文件是否存在
        File logFile = new File(LOG_DIR, logFilename);
        if (!logFile.exists()) {
            System.err.println("日志文件不存在: " + logFilename);
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
            String line;
            System.out.println("=== 日志内容 (" + logFilename + ") ===");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            System.out.println("=== 日志结束 ===");
        } catch (FileNotFoundException e) {
            System.err.println("日志文件不存在: " + logFilename);
        } catch (IOException e) {
            System.err.println("读取日志文件失败: " + e.getMessage());
        }
    }
    
    // getter和setter方法
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}