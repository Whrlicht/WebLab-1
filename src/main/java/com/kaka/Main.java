package com.kaka;

import com.kaka.editor.Editor;
import com.kaka.editor.TextEditor;
import com.kaka.logging.Logger;
import com.kaka.editor.XmlEditor;
import com.kaka.spellcheck.SpellError;
import com.kaka.spellcheck.SpellChecker;
import com.kaka.spellcheck.HttpSpellChecker;
import com.kaka.workspace.Workspace;
import com.kaka.editor.xml.XmlTreePrinter;
import com.kaka.editor.xml.XmlDocument;
import com.kaka.editor.xml.XmlElement;
import com.kaka.editor.xml.XmlNode;

import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.io.File;

/**
 * 主程序类，提供交互式命令行界面
 */
public class Main {
    private static Workspace workspace;
    private static Logger logger;
    private static Scanner scanner;
    
    public static void main(String[] args) {
        // 初始化工作区和日志
        workspace = new Workspace();
        logger = new Logger(workspace);
        scanner = new Scanner(System.in);
        
        // 加载工作区状态
        workspace.restoreState();
        
        // 设置日志初始状态
        // 日志状态由每个编辑器独立管理
        
        // 显示欢迎信息
        System.out.println("====================================");
        System.out.println("= 基于字符命令界面的文本编辑器      =");
        System.out.println("= 输入 'help' 查看可用命令          =");
        System.out.println("====================================");
        
        // 命令处理循环
        boolean running = true;
        while (running) {
            // 显示当前活动文件
            if (workspace.getActiveEditor() != null) {
                String filename = workspace.getActiveEditor().getFilename();
                String modified = workspace.getActiveEditor().isModified() ? "*" : "";
                System.out.printf("[%s%s]> ", filename, modified);
            } else {
                System.out.print(">[无活动文件]> ");
            }
            
            // 读取用户输入
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            
            // 解析命令
            String[] parts = input.split(" ", 2);
            String command = parts[0].toLowerCase();
            String argsStr = parts.length > 1 ? parts[1] : "";
            
            // 执行命令
            switch (command) {
                case "help":
                    showHelp();
                    break;
                case "load":
                    handleLoad(argsStr);
                    break;
                case "save":
                    handleSave(argsStr);
                    break;
                case "init":
                    handleInit(argsStr);
                    break;
                case "close":
                    handleClose(argsStr);
                    break;
                case "edit":
                    handleEdit(argsStr);
                    break;
                case "editor-list":
                    handleEditorList();
                    break;
                case "dir-tree":
                    handleDirTree(argsStr);
                    break;
                case "append":
                    handleAppend(argsStr);
                    break;
                case "xml-tree":
                    handleXmlTree(argsStr);
                    break;
                case "insert":
                    handleInsert(argsStr);
                    break;
                case "delete":
                    handleDelete(argsStr);
                    break;
                case "replace":
                    handleReplace(argsStr);
                    break;
                case "show":
                    handleShow(argsStr);
                    break;
                case "undo":
                    handleUndo();
                    break;
                case "redo":
                    handleRedo();
                    break;
                case "log-on":
                    handleLogOn(argsStr);
                    break;
                case "log-off":
                    handleLogOff(argsStr);
                    break;
                case "log-show":
                    handleLogShow(argsStr);
                    break;
                case "spell-check":
                    handleSpellCheck(argsStr);
                    break;
                case "exit":
                    running = handleExit();
                    break;
                case "insert-before":
                    handleInsertBefore(argsStr);
                    break;
                case "append-child":
                    handleAppendChild(argsStr);
                    break;
                case "edit-id":
                    handleEditId(argsStr);
                    break;
                case "edit-text":
                    handleEditText(argsStr);
                    break;
                default:
                    System.out.println("未知命令: " + command);
                    System.out.println("输入 'help' 查看可用命令");
                    break;
            }
        }
        
        // 关闭资源
        scanner.close();
    }
    
    /**
     * 显示帮助信息
     */
    private static void showHelp() {
        System.out.println("可用命令:");
        System.out.println("工作区命令:");
        System.out.println("  load <file>                 - 加载文件 (支持相对路径，存放于 WorkSpace/TextFile)");
        System.out.println("  save [file|all]             - 保存文件");
        System.out.println("  init <text|xml> [with-log]  - 创建新缓冲区，使用 text 或 xml 类型，可选带首行 # log");
        System.out.println("  close [file]                - 关闭文件");
        System.out.println("  edit <file>                 - 切换活动文件");
        System.out.println("  editor-list                 - 显示文件列表（包含当前会话编辑时长）");
        System.out.println("  dir-tree [path]             - 显示目录树");
        System.out.println("  undo                        - 撤销");
        System.out.println("  redo                        - 重做");
        System.out.println("  exit                        - 退出程序");
        System.out.println("");
        System.out.println("文本编辑命令:");
        System.out.println("  append <text>               - 在当前文件末尾追加文本");
        System.out.println("  insert <line:col> <text>        - 在指定位置前插入文本");
        System.out.println("  delete <line:col> <len>               - 删除指定位置文本");
        System.out.println("  replace <line:col> <len> <text>       - 替换指定位置文本");
        System.out.println("  show [start] [end]          - 显示文本内容，可指定行范围");
        System.out.println("");
        System.out.println("XML 编辑命令 (仅 .xml 文件):");
        System.out.println("  insert-before <tag> <newId> <targetId> [\"text\"]  - 在目标元素前插入元素");
        System.out.println("  append-child <tag> <newId> <parentId> [\"text\"]   - 在父元素末尾追加子元素");
        System.out.println("  edit-id <oldId> <newId>     - 修改元素 ID");
        System.out.println("  edit-text <elementId> [\"text\"] - 修改元素文本");
        System.out.println("  delete <elementId>          - 删除元素及其子元素");
        System.out.println("  xml-tree [file]             - 显示 XML 文件的树形结构");
        System.out.println("");
        System.out.println("拼写检查:");
        System.out.println("  spell-check [file]          - 对指定文件或当前活动文件进行拼写检查");
        System.out.println("");
        System.out.println("日志命令:");
        System.out.println("  log-on <file>               - 启用指定文件的日志记录");
        System.out.println("  log-off <file>              - 禁用指定文件的日志记录");
        System.out.println("  log-show <logfile>          - 查看日志文件内容 (文件名或日志文件名)");
    }
    
    /**
     * 处理load命令
     */
    private static void handleLoad(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: load <filename>");
            return;
        }
        
        if (workspace.loadFile(argsStr)) {
            System.out.println("文件已加载: " + argsStr);
        } else {
            System.out.println("加载文件失败: " + argsStr);
        }
    }
    
    
    
    /**
     * 处理close命令 - 添加保存提示
     */
    private static void handleClose(String argsStr) {
    Editor editorToClose;
        String filename = ""; // 初始化filename变量
        
        if (argsStr.isEmpty()) {
            // 关闭当前活动文件
            editorToClose = workspace.getActiveEditor();
            if (editorToClose == null) {
                System.out.println("没有活动文件可关闭");
                return;
            }
            filename = editorToClose.getFilename();
        } else {
            // 关闭指定文件
            Editor targetEditor = null;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(argsStr)) {
                targetEditor = workspace.getEditors().get(argsStr);
                filename = argsStr;
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(argsStr);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor == null) {
                System.out.println("文件未打开: " + argsStr);
                return;
            }
            
            editorToClose = targetEditor;
        }
        
        // 检查文件是否已修改
        if (editorToClose.isModified()) {
            System.out.print("文件已修改，是否保存? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();
            
            if (response.equals("y")) {
                // 保存文件
                Editor temp = workspace.getActiveEditor();
                workspace.setActiveEditor(editorToClose);
                workspace.saveFile();
                workspace.setActiveEditor(temp);
            }
        }
        
        // 关闭文件
        boolean success = workspace.closeFile(filename);
        if (success) {
            System.out.println("文件已关闭: " + filename);
        } else {
            System.out.println("关闭文件失败: " + filename);
        }
    }
    
    /**
     * 处理append命令
     */
    private static void handleAppend(String argsStr) {
        Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法追加内容");
            return;
        }
        if (editor instanceof TextEditor) {
            ((TextEditor) editor).append(argsStr);
            // 记录日志
            workspace.notifyObservers("append \"" + argsStr + "\"",editor.getFilename());
            System.out.println("内容已追加");
        } else {
            System.out.println("当前活动文件不是文本编辑器，无法追加");
        }
    }
    
    /**
     * 处理insert命令
     */
    private static void handleInsert(String argsStr) {
    Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法插入内容");
            return;
        }
        
        try {
            // 解析行号和列号 <line:col>
            String[] parts = argsStr.split(" ", 2);
            String[] position = parts[0].split(":");
            int line = Integer.parseInt(position[0]);
            int col = Integer.parseInt(position[1]);
            String text = parts.length > 1 ? parts[1] : "";
            
            if (editor instanceof TextEditor) {
                ((TextEditor) editor).insert(line, col, text);
                // 记录日志
                workspace.notifyObservers("insert " + line + ":" + col + " \"" + text + "\"",editor.getFilename());
                System.out.println("内容已插入到位置 " + line + ":" + col);
            } else {
                System.out.println("当前活动文件不是文本编辑器，无法插入");
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("用法: insert <line:col> \"text\"");
        } catch (IllegalArgumentException e) {
            System.out.println("错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理delete命令
     */
    private static void handleDelete(String argsStr) {
    Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法删除内容");
            return;
        }
        
        try {
            if (editor instanceof XmlEditor) {
                // XML editor: treat argsStr as elementId
                String elementId = argsStr == null ? "" : argsStr.trim();
                if (elementId.isEmpty()) {
                    System.out.println("用法: delete <elementId>");
                    return;
                }
                ((XmlEditor) editor).deleteElement(elementId);
                workspace.notifyObservers("delete " + elementId, editor.getFilename());
                System.out.println("已删除元素: " + elementId);
                return;
            }

            // 文本编辑器：解析行号列号和长度 <line:col> <len>
            String[] parts = argsStr.split(" ", 2);
            String[] position = parts[0].split(":");
            int line = Integer.parseInt(position[0]);
            int col = Integer.parseInt(position[1]);
            int len = Integer.parseInt(parts[1]);

            if (editor instanceof TextEditor) {
                ((TextEditor) editor).delete(line, col, len);
                // 记录日志
                workspace.notifyObservers("delete " + line + ":" + col + " " + len, editor.getFilename());
                System.out.println("从位置 " + line + ":" + col + " 删除了 " + len + " 个字符");
            } else {
                System.out.println("当前活动文件不是文本编辑器，无法删除");
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("用法: delete <line:col> <len>   (文本文件)\n或: delete <elementId>   (XML 文件)");
        } catch (IllegalArgumentException e) {
            System.out.println("错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理replace命令
     */
    private static void handleReplace(String argsStr) {
    Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法替换内容");
            return;
        }
        
        try {
            // 解析行号列号、长度和文本 <line:col> <len> "text"
            String[] parts = argsStr.split(" ", 3);
            String[] position = parts[0].split(":");
            int line = Integer.parseInt(position[0]);
            int col = Integer.parseInt(position[1]);
            int len = Integer.parseInt(parts[1]);
            String text = parts.length > 2 ? parts[2] : "";
            
            if (editor instanceof TextEditor) {
                ((TextEditor) editor).replace(line, col, len, text);
                // 记录日志
                workspace.notifyObservers("replace " + line + ":" + col + " " + len + " \"" + text + "\"",editor.getFilename());
                System.out.println("从位置 " + line + ":" + col + " 替换了 " + len + " 个字符");
            } else {
                System.out.println("当前活动文件不是文本编辑器，无法替换");
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("用法: replace <line:col> <len> \"text\"");
        } catch (IllegalArgumentException e) {
            System.out.println("错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理show命令
     */
    private static void handleShow(String argsStr) {
    Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法显示内容");
            return;
        }
        
        if (argsStr == null || argsStr.isEmpty()) {
            // 显示所有内容
            if (editor instanceof TextEditor) {
                System.out.println(((TextEditor) editor).showAll());
            } else {
                System.out.println("当前活动文件不是文本编辑器，无法显示内容");
            }
        } else {
            try {
                // 解析行号范围 [start:end]
                String[] parts = argsStr.split(":");
                int startLine = Integer.parseInt(parts[0]);
                int endLine = parts.length > 1 ? Integer.parseInt(parts[1]) : startLine;
                
                if (editor instanceof TextEditor) {
                    System.out.println(((TextEditor) editor).show(startLine, endLine));
                } else {
                    System.out.println("当前活动文件不是文本编辑器，无法显示内容");
                }
            } catch (NumberFormatException e) {
                System.out.println("用法: show [start:end]");
            } catch (IllegalArgumentException e) {
                System.out.println("错误: " + e.getMessage());
            }
        }
    }
    
    /**
     * 处理undo命令
     */
    private static void handleUndo() {
    Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法撤销操作");
            return;
        }
        if (editor instanceof TextEditor) {
            if (((TextEditor) editor).undo()) {
                System.out.println("操作已撤销");
            } else {
                System.out.println("没有可撤销的操作");
            }
        } else if (editor instanceof XmlEditor) {
            if (((XmlEditor) editor).undo()) {
                System.out.println("操作已撤销");
            } else {
                System.out.println("没有可撤销的操作");
            }
        } else {
            System.out.println("当前活动文件不支持撤销");
        }
    }
    
    /**
     * 处理redo命令
     */
    private static void handleRedo() {
    Editor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法重做操作");
            return;
        }
        if (editor instanceof TextEditor) {
            if (((TextEditor) editor).redo()) {
                System.out.println("操作已重做");
            } else {
                System.out.println("没有可重做的操作");
            }
        } else if (editor instanceof XmlEditor) {
            if (((XmlEditor) editor).redo()) {
                System.out.println("操作已重做");
            } else {
                System.out.println("没有可重做的操作");
            }
        } else {
            System.out.println("当前活动文件不支持重做");
        }
    }
    
    /**
     * 处理log-on命令
     */
    private static void handleLogOn(String argsStr) {
    String filename;
    Editor editor;
        
        if (argsStr.isEmpty()) {
            // 没有指定文件，使用当前活动文件
            editor = workspace.getActiveEditor();
            if (editor == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            filename = editor.getFilename();
        } else {
            // 指定了文件
            filename = argsStr.trim();
            Editor targetEditor = null;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(filename)) {
                targetEditor = workspace.getEditors().get(filename);
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor == null) {
                System.out.println("错误: 文件未打开: " + argsStr);
                return;
            }
            
            editor = targetEditor;
        }
        
        // 启用日志
        editor.setLoggingEnabled(true);
        System.out.println("日志已启用: " + filename);
        
        // 触发日志事件
        workspace.notifyObservers("log-on", filename);
    }
    
    /**
     * 处理log-off命令
     */
    private static void handleLogOff(String argsStr) {
    String filename;
    Editor editor;
        
        if (argsStr.isEmpty()) {
            // 没有指定文件，使用当前活动文件
            editor = workspace.getActiveEditor();
            if (editor == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            filename = editor.getFilename();
        } else {
            // 指定了文件
            filename = argsStr.trim();
            Editor targetEditor = null;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(filename)) {
                targetEditor = workspace.getEditors().get(filename);
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor == null) {
                System.out.println("错误: 文件未打开: " + argsStr);
                return;
            }
            
            editor = targetEditor;
        }
        
        // 关闭日志
        editor.setLoggingEnabled(false);
        System.out.println("日志已关闭: " + filename);
        
        // 触发日志事件
        workspace.notifyObservers("log-off" , filename);
    }
    
    /**
     * 处理log-show命令
     */
    private static void handleLogShow(String argsStr) {
        String filename;
        
        if (argsStr.isEmpty()) {
            // 没有指定文件，使用当前活动文件
            Editor editor = workspace.getActiveEditor();
            if (editor == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            filename = editor.getFilename();
        } else {
            // 指定了文件
            filename = argsStr.trim();
        }
        
        // 提取简单文件名或使用完整路径
        File file = new File(filename);
        String simpleFilename = file.getName();
        
        // 直接显示日志，不检查文件是否打开
        logger.showLog(simpleFilename);
    }
    
    /**
     * 处理init命令 - 创建新缓冲区
     */
    private static void handleInit(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: init <file> [with-log]");
            return;
        }
        
        try {
            String[] parts = argsStr.split(" ");
            boolean explicitXmlType = parts[0].equalsIgnoreCase("xml");
            String filename;
            boolean withLog = false;

            if (explicitXmlType) {
                if (parts.length < 2) {
                    System.out.println("用法: init xml <filename> [with-log]");
                    return;
                }
                filename = parts[1];
                withLog = parts.length > 2 && parts[2].equals("with-log");
            } else {
                filename = parts[0];
                withLog = parts.length > 1 && parts[1].equals("with-log");
            }

            // 确保文件路径与其他命令一致（保存到TextFile目录）
            File file;
            if (filename.startsWith("/") || filename.contains(":")) {
                // 绝对路径，直接使用
                file = new File(filename);
            } else if (filename.startsWith("WorkSpace/TextFile")) {
                // 已经是完整的相对路径，直接使用
                file = new File(filename);
            } else {
                // 相对路径，保存到TextFile目录
                file = new File("WorkSpace/TextFile", filename);
                filename = file.getPath(); // 更新为完整路径
            }

            // 如果是 XML 文件，创建 XmlEditor 并初始化根结构
            if (filename.toLowerCase().endsWith(".xml") || explicitXmlType) {
                XmlEditor xmlEditor = new XmlEditor(filename);
                // XmlDocument already has a root with id="root"
                if (withLog) {
                    xmlEditor.setLoggingEnabled(true);
                }
                workspace.getEditors().put(filename, xmlEditor);
                workspace.setActiveEditor(xmlEditor);
                System.out.println("已创建新 XML 缓冲区: " + filename);
                if (withLog) System.out.println("已启用日志功能");
            } else {
                // 创建文本编辑器
                TextEditor editor = new TextEditor(filename);
                // 如果需要，添加# log标记并启用日志
                if (withLog) {
                    editor.append("# log");
                    editor.append(""); // 添加空行
                    editor.setLoggingEnabled(true); // 直接启用日志功能
                }

                // 添加到工作区
                workspace.getEditors().put(filename, editor);
                workspace.setActiveEditor(editor);

                System.out.println("已创建新缓冲区: " + filename);
                if (withLog) System.out.println("已启用日志功能");
            }
        } catch (Exception e) {
            System.out.println("创建缓冲区失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理edit命令 - 切换活动文件
     */
    private static void handleEdit(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: edit <file>");
            return;
        }
        
        Editor targetEditor = null;
        String filename = argsStr.trim();
        
        // 检查是否直接匹配完整路径
        if (workspace.getEditors().containsKey(filename)) {
            targetEditor = workspace.getEditors().get(filename);
        } else {
            // 检查是否匹配简单文件名
            File simpleFile = new File(filename);
            String simpleFilename = simpleFile.getName();
            
            for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                String fullPath = entry.getKey();
                File fullFile = new File(fullPath);
                if (fullFile.getName().equals(simpleFilename)) {
                    targetEditor = entry.getValue();
                    filename = fullPath;
                    break;
                }
            }
        }
        
        if (targetEditor != null) {
            workspace.setActiveEditor(targetEditor);
            System.out.println("已切换到文件: " + filename);
        } else {
            System.out.println("文件未打开: " + argsStr);
        }
    }
    
    /**
     * 处理editor-list命令 - 显示文件列表（含时长统计）
     */
    private static void handleEditorList() {
        if (workspace.getEditors().isEmpty()) {
            System.out.println("没有打开的文件");
            return;
        }
        
        System.out.println("打开的文件:");
        Map<String, Editor> allEditors = workspace.getEditors();
        if (allEditors == null || allEditors.isEmpty()) {
            System.out.println("（无）");
            return;
        }
        
        for (Map.Entry<String, Editor> entry : allEditors.entrySet()) {
            String filename = entry.getKey();
            Editor editor = entry.getValue();
            
            if (editor == null) continue;
            
            // 活动文件标记
            String active = (workspace.getActiveEditor() == editor) ? "* " : "  ";
            // 修改状态标记
            String modified = editor.isModified() ? " [modified]" : "";
            // 获取编辑时长并格式化
            long durationMillis = workspace.getEditingDurationMillis(filename);
            String duration = Workspace.formatDurationMillis(durationMillis);
            
            System.out.printf("%s%s%s (%s)\n", active, filename, modified, duration);
        }
    }
    
    /**
     * 处理dir-tree命令 - 显示目录树
     */
    private static void handleDirTree(String argsStr) {
        String path = argsStr.isEmpty() ? "WorkSpace" : argsStr;
        try {
            printDirTree(new File(path), 0);
        } catch (Exception e) {
            System.out.println("显示目录树失败: " + e.getMessage());
        }
    }

    /**
     * 处理xml-tree命令 - 打印 XML 树形结构
     */
    private static void handleXmlTree(String argsStr) {
        String filename = argsStr == null ? "" : argsStr.trim();
        XmlEditor xmlEditor = null;

        if (filename.isEmpty()) {
            Editor active = workspace.getActiveEditor();
            if (active == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            if (!(active instanceof XmlEditor)) {
                System.out.println("当前活动文件不是 XML 编辑器");
                return;
            }
            xmlEditor = (XmlEditor) active;
        } else {
            Editor target = null;
            if (workspace.getEditors().containsKey(filename)) {
                target = workspace.getEditors().get(filename);
            } else {
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                    File full = new File(entry.getKey());
                    if (full.getName().equals(simpleFilename)) {
                        target = entry.getValue();
                        filename = entry.getKey();
                        break;
                    }
                }
            }

            if (target == null) {
                System.out.println("文件未打开: " + argsStr);
                return;
            }
            if (!(target instanceof XmlEditor)) {
                System.out.println("指定的文件不是 XML 编辑器: " + filename);
                return;
            }
            xmlEditor = (XmlEditor) target;
        }

        // 打印 XML 树：忽略文档的人工根，逐个打印真实顶层元素
        XmlTreePrinter printer = new XmlTreePrinter();
        XmlDocument doc = xmlEditor.getDocument();
        XmlElement root = doc.getRoot();
        java.util.List<XmlNode> children = root.getChildren();
        if (children.isEmpty()) {
            System.out.println("(empty)");
            return;
        }

        for (int i = 0; i < children.size(); i++) {
            boolean last = (i == children.size() - 1);
            printer.print(children.get(i), "", last);
        }
    }

    /**
     * 处理 spell-check 命令 - 对指定文件或当前活动文件进行拼写检查
     */
    private static void handleSpellCheck(String argsStr) {
        String filename = argsStr == null ? "" : argsStr.trim();
        Editor target = null;

        if (filename.isEmpty()) {
            target = workspace.getActiveEditor();
            if (target == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
        } else {
            if (workspace.getEditors().containsKey(filename)) {
                target = workspace.getEditors().get(filename);
            } else {
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                    File full = new File(entry.getKey());
                    if (full.getName().equals(simpleFilename)) {
                        target = entry.getValue();
                        filename = entry.getKey();
                        break;
                    }
                }
            }

            if (target == null) {
                System.out.println("文件未打开: " + argsStr);
                return;
            }
        }

        // 如果是 XML 编辑器，只提取文本节点（避免把标签/属性当作可检查文本）
        String content;
        if (target instanceof XmlEditor) {
            XmlEditor xe = (XmlEditor) target;
            XmlDocument doc = xe.getDocument();
            StringBuilder sb = new StringBuilder();
            // 递归遍历文档以提取所有文本节点
            java.util.function.Consumer<XmlElement> collect = new java.util.function.Consumer<XmlElement>() {
                @Override
                public void accept(XmlElement e) {
                    if (e.getText() != null && !e.getText().isEmpty()) {
                        sb.append(e.getText()).append('\n');
                    }
                    for (XmlNode child : e.getChildren()) {
                        if (child instanceof XmlElement) accept((XmlElement) child);
                    }
                }
            };
            XmlElement root = doc.getRoot();
            for (XmlNode child : root.getChildren()) {
                if (child instanceof XmlElement) collect.accept((XmlElement) child);
            }
            content = sb.toString();
        } else {
            content = target.getContent();
        }

        // Use the HTTP-based SpellChecker implementation directly
        SpellChecker checker = new HttpSpellChecker();
        java.util.List<SpellError> errors = checker.check(content);
        if (errors == null || errors.isEmpty()) {
            System.out.println("未发现拼写错误");
            return;
        }

        System.out.println("拼写检查结果：");
        for (SpellError e : errors) {
            String sug = e.getSuggestion();
            if (sug == null || sug.isEmpty()) sug = "(no suggestion)";
            System.out.printf("第%d行，第%d列: \"%s\" -> 建议: %s\n",
                    e.getLine(), e.getColumn(), e.getWord(), sug);
        }
    }
    
    /**
     * 递归打印目录树 - 修复版
     */
    private static void printDirTree(File file, int level) {
        // 基本情况：如果文件不存在，直接返回
        if (!file.exists()) {
            System.out.println("文件不存在: " + file.getPath());
            return;
        }
        
        // 打印当前文件/目录
        String prefix = level == 0 ? "" : "├── ";
        String indent = repeatString("│   ", level);
        
        System.out.println(indent + prefix + file.getName());
        
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null && files.length > 0) {
                for (int i = 0; i < files.length; i++) {
                    // 递归处理子文件/目录
                    printDirTree(files[i], level + 1);
                }
            }
        }
    }

    // 辅助方法：重复字符串
    private static String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    /**
     * 更新handleSave方法以支持save all命令和简单文件名保存
     */
    private static void handleSave(String argsStr) {
        boolean success = false;
        
        if (argsStr.isEmpty()) {
            // 保存当前活动文件
            success = workspace.saveFile();
        } else if (argsStr.equals("all")) {
            // 保存所有文件
            int savedCount = 0;
            for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                Editor temp = workspace.getActiveEditor();
                workspace.setActiveEditor(entry.getValue());
                if (workspace.saveFile()) {
                    savedCount++;
                }
                workspace.setActiveEditor(temp);
            }
            System.out.println("已保存 " + savedCount + " 个文件");
            return;
        } else {
            // 保存指定文件
            Editor targetEditor = null;
            String filename = argsStr;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(filename)) {
                targetEditor = workspace.getEditors().get(filename);
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, Editor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor != null) {
                Editor temp = workspace.getActiveEditor();
                workspace.setActiveEditor(targetEditor);
                success = workspace.saveFile();
                workspace.setActiveEditor(temp);
            } else {
                System.out.println("文件未打开: " + argsStr);
                return;
            }
        }
        
        if (success) {
            System.out.println("文件保存成功");
        } else {
            System.out.println("文件保存失败");
        }
    }

    private static void handleInsertBefore(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: insert-before <tag> <newId> <targetId> [\"text\"]");
            return;
        }
        String[] p = argsStr.split(" ", 4);
        if (p.length < 3) {
            System.out.println("用法: insert-before <tag> <newId> <targetId> [\"text\"]");
            return;
        }
        String tag = p[0], newId = p[1], targetId = p[2];
        String text = (p.length == 4) ? stripQuotes(p[3]) : null;

        XmlEditor xe = requireXmlEditor();
        if (xe == null) return;

        try {
            xe.insertBefore(tag, newId, targetId, text);
            workspace.notifyObservers("insert-before " + tag + " " + newId + " " + targetId, xe.getFilename());
            System.out.println("已在目标元素前插入 <" + tag + " id=\"" + newId + "\">");
        } catch (IllegalArgumentException ex) {
            System.out.println("错误: " + ex.getMessage());
        }
    }

    private static void handleAppendChild(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: append-child <tag> <newId> <parentId> [\"text\"]");
            return;
        }
        String[] p = argsStr.split(" ", 4);
        if (p.length < 3) {
            System.out.println("用法: append-child <tag> <newId> <parentId> [\"text\"]");
            return;
        }
        String tag = p[0], newId = p[1], parentId = p[2];
        String text = (p.length == 4) ? stripQuotes(p[3]) : null;

        XmlEditor xe = requireXmlEditor();
        if (xe == null) return;

        try {
            xe.appendChild(tag, newId, parentId, text);
            workspace.notifyObservers("append-child " + tag + " " + newId + " " + parentId, xe.getFilename());
            System.out.println("已追加子元素 <" + tag + " id=\"" + newId + "\">");
        } catch (IllegalArgumentException ex) {
            System.out.println("错误: " + ex.getMessage());
        }
    }

    private static void handleEditId(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: edit-id <oldId> <newId>");
            return;
        }
        String[] p = argsStr.split(" ", 2);
        if (p.length != 2) {
            System.out.println("用法: edit-id <oldId> <newId>");
            return;
        }
        XmlEditor xe = requireXmlEditor();
        if (xe == null) return;

        try {
            xe.editId(p[0], p[1]);
            workspace.notifyObservers("edit-id " + p[0] + " -> " + p[1], xe.getFilename());
            System.out.println("ID 已重命名: " + p[0] + " → " + p[1]);
        } catch (IllegalArgumentException ex) {
            System.out.println("错误: " + ex.getMessage());
        }
    }

    private static void handleEditText(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: edit-text <elementId> [\"text\"]");
            return;
        }
        String[] p = argsStr.split(" ", 2);
        String elementId = p[0];
        String text = (p.length == 2) ? stripQuotes(p[1]) : null;

        XmlEditor xe = requireXmlEditor();
        if (xe == null) return;

        try {
            xe.editText(elementId, text);
            workspace.notifyObservers("edit-text " + elementId, xe.getFilename());
            System.out.println("元素文本已更新");
        } catch (IllegalArgumentException ex) {
            System.out.println("错误: " + ex.getMessage());
        }
    }

    /* -------------------- 工具方法 -------------------- */

    /**
     * 去掉用户输入的首尾双引号（如果存在）
     */
    private static String stripQuotes(String s) {
        if (s != null && s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    /**
     * 确保当前活动编辑器是 XmlEditor，否则打印错误并返回 null
     */
    private static XmlEditor requireXmlEditor() {
        Editor ed = workspace.getActiveEditor();
        if (ed == null) {
            System.out.println("错误: 没有活动文件");
            return null;
        }
        if (!(ed instanceof XmlEditor)) {
            System.out.println("错误: 当前活动文件不是 XML 编辑器");
            return null;
        }
        return (XmlEditor) ed;
    }
    
    /**
     * 处理exit命令
     */
    private static boolean handleExit() {
        // 检查未保存的文件
        List<Editor> unsavedEditors = new ArrayList<>();
        for (Editor editor : workspace.getEditors().values()) {
            if (editor.isModified()) {
                unsavedEditors.add(editor);
            }
        }
        
        // 提示保存未保存的文件
        if (!unsavedEditors.isEmpty()) {
            System.out.println("有未保存的文件:");
            for (Editor editor : unsavedEditors) {
                System.out.println("  - " + editor.getFilename());
            }
            
            System.out.print("是否保存所有未保存的文件? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();
            
            if (response.equals("y")) {
                // 保存所有未保存的文件
                for (Editor editor : unsavedEditors) {
                    Editor temp = workspace.getActiveEditor();
                    workspace.setActiveEditor(editor);
                    workspace.saveFile();
                    workspace.setActiveEditor(temp);
                }
                System.out.println("所有文件已保存");
            }
        }
        
    // 在退出前停止对当前活动文件的计时（以便累计最后一段时长），然后保存工作区状态
    workspace.setActiveEditor(null);
    // 保存工作区状态
    workspace.saveState();
        
        // 显示退出信息
        System.out.println("====================================");
        System.out.println("= 感谢使用文本编辑器，再见！        =");
        System.out.println("====================================");
        
        return false;  // 退出循环
    }
}