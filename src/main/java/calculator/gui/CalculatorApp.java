package calculator.gui;

import calculator.core.CalculatorEngine;
import javax.swing.SwingUtilities;

/** نقطة بداية البرنامج. */
public class CalculatorApp {

    public static void main(String[] args) {
        // Swing يحتاج أن تُنشأ النوافذ داخل الـ thread الخاص به
        SwingUtilities.invokeLater(() -> {
            // محرك وهمي مؤقت، نستبدله بـ StandardCalculatorEngine عند الربط
            CalculatorEngine engine = new FakeCalculatorEngine();
            new CalculatorFrame(engine).setVisible(true);
        });
    }
}
