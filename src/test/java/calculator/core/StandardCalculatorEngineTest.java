package calculator.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * كل اختبار يكتب الأزرار كنص، مثل "2 + 3 =".
 * الأزرار الخاصة: n = تغيير الإشارة، < = BACKSPACE، e = CLEAR_ENTRY، c = CLEAR
 */
class StandardCalculatorEngineTest {

    private final CalculatorEngine engine = new StandardCalculatorEngine();

    @Test
    void startsAtZero() {
        assertState("0", "");
        assertFalse(engine.hasError());
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "2 + 3 =,           5",
        "2 - 5 =,           -3",
        "4 × 5 =,           20",
        "10 ÷ 4 =,          2.5",
        "2 + 3 × 4 =,       20",   // من اليسار لليمين
        "0.1 + 0.2 =,       0.3",  // BigDecimal وليس double
        "1.50 + 1.50 =,     3",    // بدون أصفار زائدة
        "50 + 50 =,         100",  // وليس 1E+2
        "1 ÷ 3 =,           0.3333333333333333",
        "2 ÷ 3 =,           0.6666666666666667",
        "5 n + 2 =,         -3",
    })
    void calculates(String keys, String display) {
        press(keys);
        assertEquals(display, engine.getDisplay());
    }

    @ParameterizedTest(name = "{0} -> {1} | {2}")
    @CsvSource({
        "12 +,              12,     12 +",
        "2 + 3,             3,      2 +",
        "2 + 3 ×,           5,      5 ×",
        "5 × 3 =,           15,     5 × 3 =",
        "8 ÷ 2 - 1 =,       3,      4 - 1 =",
        "5 + × 2 =,         10,     5 × 2 =",   // العملية الأخيرة تحل محل الأولى
        "2 + 3 = 7,         7,      ''",        // رقم بعد = يبدأ من جديد
        "2 + 3 = .5,        0.5,    ''",
        "2 + 3 = 7 =,       7,      7 =",       // ولا يعيد العملية القديمة
        "2 + 3 = × 4 =,     20,     5 × 4 =",   // عملية بعد = تكمّل من النتيجة
        "2 + 3 = =,         8,      5 + 3 =",
        "2 + 3 = = =,       11,     8 + 3 =",
        "5 + =,             10,     5 + 5 =",
        "7 =,               7,      7 =",
    })
    void showsExpression(String keys, String display, String expression) {
        press(keys);
        assertState(display, expression);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "007,               7",
        "5.,                5.",
        "1.2.3,             1.23",
        ".5,                0.5",
        "1.50,              1.50",
        "12345678901234567, 1234567890123456",      // 16 رقماً فقط
        "0.12345678901234567, 0.1234567890123456",
        "123 <,             12",
        "5 <,               0",
        "5 n <,             0",
        "1. <,              1",
        "2 + 3 = <,         5",     // BACKSPACE على نتيجة لا يعمل شيئاً
        "12 + <,            12",
        "5 n,               -5",
        "5 n n,             5",
        "0 n,               0",
        "2 + 3 = n,         -5",
    })
    void editsNumber(String keys, String display) {
        press(keys);
        assertEquals(display, engine.getDisplay());
    }

    @ParameterizedTest(name = "{0} -> {1} | {2}")
    @CsvSource({
        "50 %,              0.5,    ''",
        "200 + 10 % =,      200.1,  200 + 0.1 =",
        "2 + 3 = %,         0.05,   ''",
        "5 + 3 e,           0,      5 +",
        "5 + 3 e 4 =,       9,      5 + 4 =",
        "2 + 3 = e,         0,      ''",
        "5 + 3 c,           0,      ''",
        "5 + 3 c 4 =,       4,      4 =",
    })
    void percentAndClear(String keys, String display, String expression) {
        press(keys);
        assertState(display, expression);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "9999999999999998 + 1 =,             9999999999999999",
        "9999999999999999 + 1 =,             1E+16",
        "10000000000 × 10000000000 =,        1E+20",
        "12000000000 × 10000000000 =,        1.2E+20",
        "1 ÷ 1000000 =,                      0.000001",
        "1 ÷ 10000000 =,                     1E-7",
        "1 ÷ 10000000000 ÷ 10000000000 =,    1E-20",
    })
    void usesScientificFormat(String keys, String display) {
        press(keys);
        assertEquals(display, engine.getDisplay());
    }

    @ParameterizedTest
    @CsvSource({"5 ÷ 0 =", "0 ÷ 0 =", "5 ÷ 0 +", "5 ÷ 0.0 ="})
    void divisionByZeroIsError(String keys) {
        press(keys);
        assertError();

        press("+ - × ÷ = % n < e .");
        assertError();

        press("7");
        assertFalse(engine.hasError());
        assertState("7", "");
    }

    @Test
    void clearLeavesError() {
        press("5 ÷ 0 = c");
        assertFalse(engine.hasError());
        assertState("0", "");
    }

    @Test
    void tooLargeOrTooSmallIsErrorNotException() {
        for (String start : new String[] {"c 10", "c 0.1"}) {
            press(start);
            for (int i = 0; i < 40; i++) {
                press("× ="); // تربيع الرقم كل مرة
            }
            assertError();
        }
    }

    @Test
    void decimalPointIgnoresDeviceLanguage() {
        Locale original = Locale.getDefault();
        try {
            for (String language : new String[] {"ar-EG", "de-DE"}) {
                Locale.setDefault(Locale.forLanguageTag(language));
                press("c 1 ÷ 4 =");
                assertState("0.25", "1 ÷ 4 =");
            }
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void randomKeysNeverThrow() {
        CalculatorKey[] keys = CalculatorKey.values();
        Random random = new Random(42); // رقم ثابت حتى تتكرر نفس النتيجة
        engine.press(null);
        for (int i = 0; i < 200_000; i++) {
            engine.press(keys[random.nextInt(keys.length)]);
            String display = engine.getDisplay();
            assertTrue(display.length() <= 30, () -> "Too long: " + display);
            assertEquals(engine.hasError(), display.equals("Error"));
        }
    }

    // ---------- أدوات مساعدة ----------

    private void assertState(String display, String expression) {
        assertEquals(display, engine.getDisplay());
        assertEquals(expression, engine.getExpression());
    }

    private void assertError() {
        assertTrue(engine.hasError());
        assertEquals("Error", engine.getDisplay());
    }

    private void press(String keys) {
        for (char c : keys.replace(" ", "").toCharArray()) {
            engine.press(toKey(c));
        }
    }

    private static CalculatorKey toKey(char c) {
        return switch (c) {
            case '.' -> CalculatorKey.DECIMAL_POINT;
            case '+' -> CalculatorKey.ADD;
            case '-' -> CalculatorKey.SUBTRACT;
            case '×' -> CalculatorKey.MULTIPLY;
            case '÷' -> CalculatorKey.DIVIDE;
            case '=' -> CalculatorKey.EQUALS;
            case '%' -> CalculatorKey.PERCENT;
            case 'n' -> CalculatorKey.TOGGLE_SIGN;
            case '<' -> CalculatorKey.BACKSPACE;
            case 'e' -> CalculatorKey.CLEAR_ENTRY;
            case 'c' -> CalculatorKey.CLEAR;
            default -> CalculatorKey.valueOf("D" + c);
        };
    }
}
