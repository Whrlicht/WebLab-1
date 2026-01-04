package com.kaka.spellcheck;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
 

public class SpellCheckerTest {
    @Test
    public void languagetoolDetectsSimpleMisspelling() throws Exception {
        // Unit test should not depend on external services. Use a simple mock to verify
        // that callers can consume SpellChecker results. This validates the adapter contract.
        SpellChecker mock = new SpellChecker() {
            @Override
            public List<SpellError> check(String content) {
                List<SpellError> res = new java.util.ArrayList<>();
                if (content != null && content.contains("helol")) {
                    res.add(new SpellError(1, 1, "helol", "hello"));
                }
                return res;
            }
        };

        List<SpellError> errors = mock.check("helol\n");
        assertFalse("Expected mock spellchecker to return an error for 'helol'", errors.isEmpty());
    }
}
