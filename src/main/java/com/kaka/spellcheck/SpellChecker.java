package com.kaka.spellcheck;

import java.util.List;

/**
 * SpellChecker 接口：为编辑器提供拼写检查功能的抽象
 */
public interface SpellChecker {
    /**
     * 对给定文本进行拼写检查，返回发现的拼写错误列表（可能为空）
     * @param content 完整文本内容
     * @return SpellError 列表
     */
    List<SpellError> check(String content);
}
