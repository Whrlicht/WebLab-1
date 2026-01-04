// package com.kaka.spellcheck;

// import org.junit.Test;
// import static org.junit.Assert.*;

// import java.nio.file.Files;
// import java.nio.file.Paths;
// import java.util.List;

// public class SpellCheckerIT {
//     @Test
//     public void languagetoolDetectsSimpleMisspelling() throws Exception {
//         String path = "WorkSpace/TextFile/WorkSpace/TextFile/WorkSpace/TextFile/test2";
//         String content = new String(Files.readAllBytes(Paths.get(path)));
//         LanguagetoolSpellChecker checker = new LanguagetoolSpellChecker();
//         List<SpellError> errors = checker.check(content);
//         // Print for manual inspection
//         for (SpellError e : errors) {
//             System.out.println(e);
//         }
//         assertFalse("Expected at least one spelling error for test2", errors.isEmpty());
//     }
// }
