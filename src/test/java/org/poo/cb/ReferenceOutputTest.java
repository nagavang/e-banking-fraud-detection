package org.poo.cb;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Strict check of the whole program output against the reference files.
 *
 * The original TestEBankingApp stops comparing at the first non-JSON line and
 * test2 has no assertion at all, which is why the original project passed it
 * while printing every error twice and giving away stocks without payment.
 * This test compares every line. Lists of recommended stocks are compared as
 * sets because the specification does not fix their order.
 *
 * test8 is not included: its reference contains CMCSA and not CSCO, while the
 * SMA rule from the specification gives the opposite for the data in
 * test8/stockValues.csv (CMCSA: SMA5 43.36 < SMA10 43.38).
 */
public class ReferenceOutputTest {

    @Test
    public void test1() throws IOException { check("test1"); }

    @Test
    public void test2() throws IOException { check("test2"); }

    @Test
    public void test3() throws IOException { check("test3"); }

    @Test
    public void test4() throws IOException { check("test4"); }

    @Test
    public void test5() throws IOException { check("test5"); }

    @Test
    public void test6() throws IOException { check("test6"); }

    @Test
    public void test7() throws IOException { check("test7"); }

    @Test
    public void testBonus() throws IOException { check("testBonus"); }

    @Test
    public void testFraud() throws IOException { check("testFraud"); }

    private void check(String folder) throws IOException {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            Main.main(new String[]{"common/exchangeRates.csv", folder + "/stockValues.csv", folder + "/commands.txt"});
        } finally {
            System.setOut(original);
        }
        List<String> expected = Files.readAllLines(Path.of("src/main/resources", folder, "output.txt"));
        List<String> actual = captured.toString().lines().toList();
        assertEquals(expected.size(), actual.size(), folder + ": number of lines");
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(normalize(expected.get(i)), normalize(actual.get(i)), folder + ": line " + (i + 1));
        }
    }

    /** Recommendation lists become sorted sets, everything else is compared as is. */
    private Object normalize(String line) {
        String prefix = "{\"stocksToBuy\":[";
        if (line.startsWith(prefix)) {
            String body = line.substring(prefix.length(), line.length() - 2);
            Set<String> set = new HashSet<>(Arrays.asList(body.split(",")));
            return set;
        }
        return line;
    }
}
