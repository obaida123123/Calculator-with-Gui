package calculator.gui;

import calculator.core.CalculatorEngine;
import calculator.core.CalculatorKey;

/**
 * محرك وهمي مؤقت لتجربة الواجهة فقط: يكتب الأرقام ولا يحسب شيئاً.
 * نحذفه عندما يجهز StandardCalculatorEngine.
 */
class FakeCalculatorEngine implements CalculatorEngine {

    private String display = "0";

    @Override
    public String getDisplay() {
        return display;
    }

    @Override
    public String getExpression() {
        return "";
    }

    @Override
    public boolean hasError() {
        return false;
    }

    @Override
    public void press(CalculatorKey key) {
        if (key.ordinal() <= CalculatorKey.D9.ordinal()) {
            // ترتيب D0..D9 في الـ enum يساوي قيمة الرقم نفسه
            String digit = String.valueOf(key.ordinal());
            display = display.equals("0") ? digit : display + digit;
        } else if (key == CalculatorKey.DECIMAL_POINT && !display.contains(".")) {
            display = display + ".";
        } else if (key == CalculatorKey.BACKSPACE) {
            display = display.length() > 1 ? display.substring(0, display.length() - 1) : "0";
        } else if (key == CalculatorKey.CLEAR || key == CalculatorKey.CLEAR_ENTRY) {
            display = "0";
        }
    }
}
