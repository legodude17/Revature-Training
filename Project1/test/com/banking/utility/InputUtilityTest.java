package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class InputUtilityTest {
    private PrintStream originalOut;
    private ByteArrayOutputStream out;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    private static InputUtility inputOf(String text) {
        return new InputUtility(new Scanner(text));
    }

    private String printed() {
        return out.toString();
    }

    // ---------- nextLine ----------

    @Test
    void testNextLineWithPromptReturnsWholeLine() {
        assertEquals("John Smith", inputOf("John Smith\n").nextLine("Name"));
        assertEquals("Name: ", printed());
    }

    @Test
    void testNextLineWithPromptAllowsEmptyLine() {
        assertEquals("", inputOf("\n").nextLine("Name"));
    }

    @Test
    void testNextLineWithoutPromptConsumesOneLine() {
        InputUtility in = inputOf("first\nsecond\n");
        in.nextLine();
        assertEquals("second", in.nextLine("Next"));
    }

    // ---------- nextInt ----------

    @Test
    void testNextInt() {
        assertEquals(42, inputOf("42\n").nextInt("Number"));
        assertEquals("Number: ", printed());
    }

    @Test
    void testNextIntRetriesAfterInvalidInput() {
        InputUtility in = inputOf("abc\n4.5\n7\n");
        assertEquals(7, in.nextInt("Number"));
        assertEquals(2, count(printed(), "Invalid input. Please enter an integer."));
        assertEquals(3, count(printed(), "Number: "));
    }

    @Test
    void testNextIntRejectsValueOutOfRange() {
        assertEquals(1, inputOf("99999999999\n1\n").nextInt("Number"));
        assertTrue(printed().contains("Invalid input. Please enter an integer."));
    }

    @Test
    void testNextIntDiscardsRestOfLine() {
        // The trailing text must not leak into the next prompt
        InputUtility in = inputOf("5 junk\nnext line\n");
        assertEquals(5, in.nextInt("Number"));
        assertEquals("next line", in.nextLine("Text"));
    }

    @Test
    void testNextIntOnExhaustedInput() {
        assertThrows(NoSuchElementException.class, () -> inputOf("").nextInt("Number"));
    }

    // ---------- nextBigDecimal ----------

    @Test
    void testNextBigDecimal() {
        assertEquals(0, new BigDecimal("12.5").compareTo(inputOf("12.5\n").nextBigDecimal("Amount")));
        assertEquals(0, new BigDecimal("3.0").compareTo(inputOf("3\n").nextBigDecimal("Amount")));
    }

    @Test
    void testNextBigDecimalRetriesAfterInvalidInput() {
        assertEquals(0, new BigDecimal("2.25").compareTo(inputOf("abc\n2.25\n").nextBigDecimal("Amount")));
        assertEquals(1, count(printed(), "Invalid input. Please enter a number."));
    }

    @Test
    void testNextBigDecimalDiscardsRestOfLine() {
        InputUtility in = inputOf("1.5 junk\nnext line\n");
        assertEquals(0, new BigDecimal("1.5").compareTo(in.nextBigDecimal("Amount")));
        assertEquals("next line", in.nextLine("Text"));
    }

    @Test
    void testNextBigDecimalOnExhaustedInput() {
        assertThrows(NoSuchElementException.class, () -> inputOf("").nextBigDecimal("Amount"));
    }

    // ---------- nextLong ----------

    @Test
    void testNextLong() {
        assertEquals(9_000_000_000L, inputOf("9000000000\n").nextLong("Account"));
    }

    @Test
    void testNextLongRetriesAfterInvalidInput() {
        assertEquals(123L, inputOf("abc\n1.5\n123\n").nextLong("Account"));
        assertEquals(2, count(printed(), "Invalid input. Please enter a whole number."));
    }

    @Test
    void testNextLongDiscardsRestOfLine() {
        InputUtility in = inputOf("8 junk\nnext line\n");
        assertEquals(8L, in.nextLong("Account"));
        assertEquals("next line", in.nextLine("Text"));
    }

    @Test
    void testNextLongOnExhaustedInput() {
        assertThrows(NoSuchElementException.class, () -> inputOf("").nextLong("Account"));
    }

    // ---------- nextBoolean ----------

    @Test
    void testNextBoolean() {
        assertTrue(inputOf("true\n").nextBoolean("Current?"));
        assertFalse(inputOf("false\n").nextBoolean("Current?"));
        // Scanner accepts any letter case
        assertTrue(inputOf("TRUE\n").nextBoolean("Current?"));
    }

    @Test
    void testNextBooleanRetriesAfterInvalidInput() {
        assertFalse(inputOf("yes\n1\nfalse\n").nextBoolean("Current?"));
        assertEquals(2, count(printed(), "Invalid input. Please enter 'true' or 'false'."));
    }

    @Test
    void testNextBooleanDiscardsRestOfLine() {
        InputUtility in = inputOf("true junk\nnext line\n");
        assertTrue(in.nextBoolean("Current?"));
        assertEquals("next line", in.nextLine("Text"));
    }

    @Test
    void testNextBooleanOnExhaustedInput() {
        assertThrows(NoSuchElementException.class, () -> inputOf("").nextBoolean("Current?"));
    }

    private static int count(String text, String part) {
        int n = 0;
        for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + part.length())) {
            n++;
        }
        return n;
    }
}
