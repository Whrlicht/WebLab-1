package com.kaka.editor;

/**
 * 编辑器通用接口，用于统一文本与 XML 编辑器的共通操作
 */
public interface Editor {
    String getFilename();
    void setFilename(String filename);

    String getContent();

    boolean isModified();
    void setModified(boolean modified);

    boolean isLoggingEnabled();
    void setLoggingEnabled(boolean enabled);

    /**
     * 获取该文件的日志排除命令集合（来自文件首行 `# log -e ...` 配置）
     */
    java.util.Set<String> getLogExclusions();

    /**
     * 设置该文件的日志排除命令集合
     */
    void setLogExclusions(java.util.Set<String> exclusions);
}
