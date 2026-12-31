package calculator.gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** نقطة بداية البرنامج. النافذة فارغة الآن، والواجهة الكاملة تأتي في feat/gui. */
public class CalculatorApp {

    public static void main(String[] args) {
        // Swing يحتاج أن تُنشأ النوافذ داخل الـ thread الخاص به
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Calculator");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(320, 480);
            frame.setLocationRelativeTo(null); // وسط الشاشة
            frame.setVisible(true);
        });
    }
}
