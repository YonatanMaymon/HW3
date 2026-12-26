package il.ac.tau.cs.software1.riddle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/*
 * More checks for Part B (Questions 7 - 10), in addition to RiddlesTest.
 *
 * The "rules" tests read the source files, and check that only the allowed parts were changed.
 * They ignore comments and whitespace. They pass before you solve the riddles, and they should
 * keep passing afterwards. They are only an approximation of the rules in the assignment.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class RiddlesExtraTest {

    private static final String PACKAGE = "il.ac.tau.cs.software1.riddle.";
    private static final Path SOURCES = Path.of("src/il/ac/tau/cs/software1/riddle");

    // Runs the main method of the given class, and returns the lines that it printed
    // (see the explanation in RiddlesTest)
    private static List<String> linesPrintedBy(String className, String... args) throws Throwable {
        Class<?> program;
        try {
            program = Class.forName(PACKAGE + className);
        } catch (ClassNotFoundException e) {
            return fail("Riddle " + className.charAt(0) + " does not compile yet");
        }
        PrintStream console = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        System.setOut(new PrintStream(printed));
        try {
            program.getMethod("main", String[].class).invoke(null, (Object) args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        } finally {
            System.out.flush();
            System.setOut(console);
        }
        return printed.toString().lines().toList();
    }

    // The code of a source file, without comments
    private static String codeOf(String file) throws IOException {
        return Files.readString(SOURCES.resolve(file))
                .replaceAll("(?s)/\\*.*?\\*/", " ")
                .replaceAll("//[^\\r\\n]*", " ");
    }

    private static String withoutSpaces(String code) {
        return code.replaceAll("\\s+", "");
    }

    // Compares a file that must not be changed with the hash code of the original
    private static void assertUnchanged(int originalHash, String file) throws IOException {
        assertEquals(originalHash, withoutSpaces(codeOf(file)).hashCode(),
                "riddle/" + file + " was changed, and this is forbidden");
    }

    // ------------------------------------------------------------ Question 7

    @Test
    void q7_otherNumbers() throws Throwable {
        for (String number : List.of("0", "-1", "-37", "2147483647", "-2147483648")) {
            assertEquals(List.of("B", "A1", number, "A2"), linesPrintedBy("a.B", number));
        }
    }

    @Test
    void q7_rules() throws IOException {
        assertUnchanged(-1600113849, "a/B.java");
        String code = withoutSpaces(codeOf("a/A.java"));
        assertTrue(code.startsWith("packageil.ac.tau.cs.software1.riddle.a;"
                + "publicclassA{privateBb;publicA(Bb){this.b=b;}publicvoidprintA(){"),
                "a/A.java was changed outside of printA()");
    }

    // ------------------------------------------------------------ Question 8

    @Test
    void q8_otherStrings() throws Throwable {
        assertEquals(List.of("1", "***", "2", "***", "3"), linesPrintedBy("b.C", "1", "2", "3"));
        assertEquals(List.of("same", "***", "same", "***", "same"),
                linesPrintedBy("b.C", "same", "same", "same"));
        assertEquals(List.of("two words", "***", "", "***", "end"),
                linesPrintedBy("b.C", "two words", "", "end"));
    }

    @Test
    void q8_rules() throws IOException {
        assertUnchanged(537462405, "b/B.java");
        assertUnchanged(-1555965115, "b/C.java");
        String code = withoutSpaces(codeOf("b/A.java"));
        String message = "b/A.java was changed outside of the three methods";
        assertTrue(code.startsWith("packageil.ac.tau.cs.software1.riddle.b;"
                + "publicclassA{privateBb;publicA(Bb){this.b=b;}publicstaticvoidprintA(Bb){"), message);
        assertTrue(code.contains("}publicvoidprintA2(){"), message);
        assertTrue(code.contains("}publicstaticvoidprintA3(Aa){"), message);
    }

    // ------------------------------------------------------------ Question 9

    @Test
    void q9_rules() throws IOException {
        assertUnchanged(-1220182580, "c/B.java");
        String code = codeOf("c/A.java");
        assertTrue(Pattern.compile("\\bk\\s*=\\s*1\\s*;").matcher(code).find(),
                "the value of the field k was changed");

        // The names and the bodies of the constructor and the methods, in their order in the file
        List<String> methods = new ArrayList<>();
        Matcher matcher = Pattern.compile("(\\w+)\\s*\\([^()]*\\)\\s*\\{([^{}]*)\\}").matcher(code);
        while (matcher.find()) {
            methods.add(matcher.group(1) + ": " + withoutSpaces(matcher.group(2)));
        }
        assertEquals(List.of(
                "A: this.l=l;",
                "getK: returnk;",
                "getL: returnl;",
                "getFirst: System.out.println(\"001\");return1;",
                "getFirst: System.out.println(\"002\");return-10;",
                "getSecond: System.out.println(\"003\");return1;",
                "getSecond: System.out.println(\"004\");returnl+i;",
                "getThird: System.out.println(\"005\");returnl;",
                "getThird: System.out.println(\"006\");returnk;",
                "getForth: System.out.println(\"007\");returngetForth(0);",
                "getForth: System.out.println(\"008\");returnl+i;"),
                methods, "only signatures and field declarations may be changed in c/A.java");
    }

    // ----------------------------------------------------------- Question 10

    @Test
    void q10_rules() throws IOException {
        assertUnchanged(-1277019680, "d/B.java");
        String code = withoutSpaces(codeOf("d/A.java"));

        // Every argument is I, j, k or l, possibly after the name of a class or of an object
        Matcher matcher = Pattern.compile("setI\\(([^()]*)\\)").matcher(code);
        int calls = 0;
        while (matcher.find()) {
            calls++;
            assertTrue(matcher.group(1).matches("([A-Za-z]\\w*\\.)?[Ijkl]"),
                    "a forbidden argument: setI(" + matcher.group(1) + ")");
        }
        assertEquals(4, calls, "the number of calls to setI");
        assertEquals(-1201176810, code.replaceAll("setI\\([^()]*\\)", "setI()").hashCode(),
                "d/A.java was changed outside of the arguments of setI");
    }
}
