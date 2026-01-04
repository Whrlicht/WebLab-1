package com.kaka.spellcheck;

import java.io.Serializable;

/**
 * 表示一次拼写错误的模型
 */
public class SpellError implements Serializable {
    private final int line;
    private final int column;
    private final String word;
    private final String suggestion;

    public SpellError(int line, int column, String word, String suggestion) {
        this.line = line;
        this.column = column;
        this.word = word;
        this.suggestion = suggestion;
    }

    public int getLine() { return line; }
    public int getColumn() { return column; }
    public String getWord() { return word; }
    public String getSuggestion() { return suggestion; }

    @Override
    public String toString() {
        return "SpellError{" +
                "line=" + line +
                ", column=" + column +
                ", word='" + word + '\'' +
                ", suggestion='" + suggestion + '\'' +
                '}';
    }
}
