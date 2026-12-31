package calculator.gui;

import calculator.core.StandardCalculatorEngine;
import javax.swing.SwingUtilities;

/** نقطة بداية البرنامج. */
public class CalculatorApp {

    public static void main(String[] args) {
        // Swing يحتاج أن تُنشأ النوافذ داخل الـ thread الخاص به
        SwingUtilities.invokeLater(() ->
                new CalculatorFrame(new StandardCalculatorEngine()).setVisible(true));
    }
}
