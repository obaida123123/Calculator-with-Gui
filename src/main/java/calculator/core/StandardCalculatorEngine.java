package calculator.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** محرك الحساب الفعلي. يحسب من اليسار لليمين مثل الآلة العادية. */
public class StandardCalculatorEngine implements CalculatorEngine {

    private static final int MAX_DIGITS = 16;
    private static final MathContext PRECISION = new MathContext(MAX_DIGITS, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = new BigDecimal(100);

    // الرقم الظاهر: نص input أثناء الكتابة (حتى نقدر نعرض "5.")، وإلا value
    private boolean typing;
    private String input;
    private BigDecimal value;

    // العملية الحالية: left operator right، و hasRight تعني أن الرقم الظاهر هو الطرف الأيمن
    private BigDecimal left;
    private CalculatorKey operator;
    private boolean hasRight;

    // بعد "=": نحفظ آخر عملية حتى نعيدها إذا تكرر "="
    private boolean finished;
    private CalculatorKey lastOperator;
    private BigDecimal lastRight;

    private String expression;
    private boolean error;

    public StandardCalculatorEngine() {
        clear();
    }

    @Override
    public String getDisplay() {
        if (error) {
            return "Error";
        }
        return typing ? input : format(value);
    }

    @Override
    public String getExpression() {
        return expression;
    }

    @Override
    public boolean hasError() {
        return error;
    }

    @Override
    public void press(CalculatorKey key) {
        if (key == null) {
            return;
        }
        // بعد الخطأ لا يعمل إلا الأرقام و CLEAR
        if (error && !isDigit(key) && key != CalculatorKey.CLEAR) {
            return;
        }
        try {
            handle(key);
        } catch (ArithmeticException e) {
            // رقم أكبر أو أصغر من قدرة BigDecimal
            error = true;
        }
    }

    private void handle(CalculatorKey key) {
        switch (key) {
            case ADD, SUBTRACT, MULTIPLY, DIVIDE -> pressOperator(key);
            case EQUALS -> pressEquals();
            case DECIMAL_POINT -> pressDecimalPoint();
            case PERCENT -> changeNumber(current().divide(HUNDRED, PRECISION));
            case TOGGLE_SIGN -> pressToggleSign();
            case BACKSPACE -> pressBackspace();
            case CLEAR_ENTRY -> pressClearEntry();
            case CLEAR -> clear();
            default -> pressDigit(key);
        }
    }

    // ---------- الكتابة ----------

    private void pressDigit(CalculatorKey key) {
        startTyping();
        if (countDigits() >= MAX_DIGITS) {
            return;
        }
        String digit = key.name().substring(1); // اسم الزر D7 يعطي "7"
        if (input.equals("0")) {
            input = digit;
        } else {
            input += digit;
        }
    }

    private void pressDecimalPoint() {
        startTyping();
        if (!input.contains(".")) {
            input += ".";
        }
    }

    /** يجهّز input لاستقبال رقم أو فاصلة. */
    private void startTyping() {
        if (error || finished) {
            clear();
        }
        if (!typing) {
            startFromZero();
        }
    }

    private void startFromZero() {
        input = "0";
        typing = true;
        hasRight = operator != null;
    }

    /** عدد الأرقام المكتوبة، بدون الصفر الذي قبل الفاصلة في مثل "0.5". */
    private int countDigits() {
        String digits = input.replace("-", "").replace(".", "");
        return digits.startsWith("0") ? digits.length() - 1 : digits.length();
    }

    private void pressBackspace() {
        if (!typing) {
            return; // النتائج لا تُمسح رقماً رقماً
        }
        input = input.substring(0, input.length() - 1);
        if (input.isEmpty() || input.equals("-") || input.equals("-0")) {
            input = "0";
        }
    }

    private void pressClearEntry() {
        if (finished) {
            clear();
        } else {
            startFromZero();
        }
    }

    private void pressToggleSign() {
        if (!typing) {
            changeNumber(value.negate());
        } else if (input.startsWith("-")) {
            input = input.substring(1);
        } else if (!input.equals("0")) {
            input = "-" + input;
        }
    }

    // ---------- الحساب ----------

    private void pressOperator(CalculatorKey newOperator) {
        if (operator == null) {
            left = current();
        } else if (hasRight) {
            calculate(left, operator, current());
            if (error) {
                return;
            }
            left = value;
        }
        // إذا لم يُكتب طرف أيمن، فالعملية الجديدة تحل محل القديمة
        operator = newOperator;
        hasRight = false;
        finished = false;
        showNumber(left);
        expression = format(left) + " " + symbol(operator);
    }

    private void pressEquals() {
        if (operator != null) {
            // مثل "5 + =": الرقم الظاهر هو الطرف الأيمن، فتصير 5 + 5
            lastOperator = operator;
            lastRight = current();
            calculate(left, lastOperator, lastRight);
        } else if (lastOperator != null) {
            calculate(current(), lastOperator, lastRight);
        } else {
            showNumber(current());
            expression = format(value) + " =";
        }
        operator = null;
        hasRight = false;
        finished = true;
    }

    /** يحسب a operator b، ويعرض النتيجة والعملية كاملة. */
    private void calculate(BigDecimal a, CalculatorKey op, BigDecimal b) {
        expression = format(a) + " " + symbol(op) + " " + format(b) + " =";
        if (op == CalculatorKey.DIVIDE && b.signum() == 0) {
            error = true;
            return;
        }
        showNumber(switch (op) {
            case ADD -> a.add(b, PRECISION);
            case SUBTRACT -> a.subtract(b, PRECISION);
            case MULTIPLY -> a.multiply(b, PRECISION);
            case DIVIDE -> a.divide(b, PRECISION);
            default -> throw new IllegalArgumentException("Not an operator: " + op);
        });
    }

    // ---------- أدوات مساعدة ----------

    private void clear() {
        typing = false;
        input = "0";
        value = BigDecimal.ZERO;
        left = BigDecimal.ZERO;
        operator = null;
        hasRight = false;
        finished = false;
        lastOperator = null;
        lastRight = null;
        expression = "";
        error = false;
    }

    /** الرقم الظاهر حالياً كرقم. */
    private BigDecimal current() {
        return typing ? new BigDecimal(input).stripTrailingZeros() : value;
    }

    private void showNumber(BigDecimal number) {
        value = number.stripTrailingZeros();
        typing = false;
    }

    /** يبدّل الرقم الظاهر برقم محسوب منه، مثل النسبة المئوية. */
    private void changeNumber(BigDecimal number) {
        showNumber(number);
        if (operator != null) {
            hasRight = true;
        } else if (finished) {
            expression = ""; // العملية القديمة لم تعد تطابق الرقم الظاهر
        }
    }

    /**
     * يحوّل الرقم إلى نص. الرقم هنا بدون أصفار زائدة.
     * toString يستعمل الشكل العلمي للأرقام الأصغر من 0.000001، وأيضاً لأرقام
     * عادية مثل 100 (تصير "1E+2")، فنستعمل toPlainString إذا كان الجزء الصحيح 16 رقماً أو أقل.
     */
    private static String format(BigDecimal number) {
        if (number.signum() == 0) {
            return "0";
        }
        long integerDigits = (long) number.precision() - number.scale(); // long حتى لا يحصل overflow
        boolean plainInteger = number.scale() < 0 && integerDigits <= MAX_DIGITS;
        return plainInteger ? number.toPlainString() : number.toString();
    }

    private static boolean isDigit(CalculatorKey key) {
        return key.compareTo(CalculatorKey.D0) >= 0 && key.compareTo(CalculatorKey.D9) <= 0;
    }

    private static String symbol(CalculatorKey op) {
        return switch (op) {
            case ADD -> "+";
            case SUBTRACT -> "-";
            case MULTIPLY -> "×";
            case DIVIDE -> "÷";
            default -> throw new IllegalArgumentException("Not an operator: " + op);
        };
    }
}
