package za.uniclean;

import org.junit.jupiter.api.Test;
import za.uniclean.util.Csv;
import za.uniclean.util.Passwords;
import za.uniclean.util.Validation;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {
    @Test
    void passwordsAreSaltedAndChecked() {
        String a = Passwords.hash("Storekeeper123");
        String b = Passwords.hash("Storekeeper123");
        assertNotEquals(a, b, "each hash has its own salt");
        assertTrue(Passwords.matches("Storekeeper123", a));
        assertFalse(Passwords.matches("storekeeper123", a));
        assertFalse(Passwords.matches("anything", "not-a-hash"));
        assertNotNull(Passwords.problem("short1"));
        assertNotNull(Passwords.problem("lettersonly"));
        assertNull(Passwords.problem("letters123"));
    }

    @Test
    void csvHandlesQuotesCommasAndExcelFiles() {
        List<List<String>> rows = Csv.parse("﻿name,unit\r\n\"Soap, liquid\",\"5 \"\"L\"\"\"\n\nMop,each");
        assertEquals(List.of(List.of("name", "unit"), List.of("Soap, liquid", "5 \"L\""), List.of("Mop", "each")), rows);
        List<Map<String, String>> recs = Csv.records("Employee No,First Name\nCL-1,Ann\nCL-2");
        assertEquals("CL-1", recs.get(0).get("employee_no"));
        assertEquals("", recs.get(1).get("first_name"));
        assertEquals("'=SUM(A1),-5,\"a,b\",,3\r\n", Csv.line("=SUM(A1)", "-5", "a,b", null, 3));
    }

    @Test
    void validationGivesReadableMessages() {
        assertEquals("Bleach", Validation.required("  Bleach ", "Name", 20));
        assertEquals("Name is required.", assertThrows(Validation.class, () -> Validation.required(" ", "Name", 20)).getMessage());
        assertEquals("Quantity must be at least 1.", assertThrows(Validation.class, () -> Validation.whole("0", "Quantity", 1)).getMessage());
        assertThrows(Validation.class, () -> Validation.whole("two", "Quantity", 1));
        assertEquals("a@b.co", Validation.email(" A@B.co ", true));
        assertThrows(Validation.class, () -> Validation.email("nope", false));
        assertNull(Validation.phone(""));
        assertThrows(Validation.class, () -> Validation.phone("call me"));
    }
}
