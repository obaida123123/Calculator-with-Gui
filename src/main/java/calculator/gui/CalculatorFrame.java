package calculator.gui;

import calculator.core.CalculatorEngine;
import calculator.core.CalculatorKey;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/** نافذة الآلة الحاسبة. لا تحسب شيئاً: ترسل الأزرار للمحرك وتعرض ما يرجع منه. */
public class CalculatorFrame extends JFrame {

    private static final Color BACKGROUND = new Color(32, 33, 36);
    private static final Color DIGIT_COLOR = new Color(60, 64, 67);
    private static final Color FUNCTION_COLOR = new Color(45, 47, 50);
    private static final Color EQUALS_COLOR = new Color(26, 95, 180);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color EXPRESSION_COLOR = new Color(189, 193, 198);
    private static final Color ERROR_COLOR = new Color(255, 138, 128);

    private static final int DISPLAY_FONT = 44;
    private static final int EXPRESSION_FONT = 16;
    private static final int MIN_FONT = 9;
    private static final int TEXT_MARGIN = 12;

    private final CalculatorEngine engine;
    private final JLabel expressionLabel = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel displayLabel = new JLabel("0", SwingConstants.RIGHT);

    public CalculatorFrame(CalculatorEngine engine) {
        super("Calculator");
        this.engine = engine;

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(createScreen(), BorderLayout.NORTH);
        content.add(createButtons(), BorderLayout.CENTER);
        setContentPane(content);
        addKeyboardShortcuts();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(300, 460));
        setSize(340, 540);
        setLocationRelativeTo(null); // وسط الشاشة
        refresh();
    }

    /** الشاشة: سطر العملية الصغير، وتحته الرقم الكبير. */
    private JPanel createScreen() {
        expressionLabel.setForeground(EXPRESSION_COLOR);
        expressionLabel.setPreferredSize(new Dimension(0, 24));
        // هامش على اليمين حتى لا ينقص طرف آخر رقم
        expressionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, TEXT_MARGIN));
        displayLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, TEXT_MARGIN));
        displayLabel.setPreferredSize(new Dimension(0, 60)); // ارتفاع ثابت حتى لو صغر الخط

        JPanel screen = new JPanel(new BorderLayout());
        screen.setOpaque(false);
        screen.add(expressionLabel, BorderLayout.NORTH);
        screen.add(displayLabel, BorderLayout.CENTER);

        // عند تغيير حجم النافذة نحسب حجم الخط من جديد
        displayLabel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                fitFonts();
            }
        });
        return screen;
    }

    private JPanel createButtons() {
        JPanel grid = new JPanel(new GridLayout(5, 4, 6, 6));
        grid.setOpaque(false);

        addButton(grid, "%", CalculatorKey.PERCENT, FUNCTION_COLOR);
        addButton(grid, "CE", CalculatorKey.CLEAR_ENTRY, FUNCTION_COLOR);
        addButton(grid, "C", CalculatorKey.CLEAR, FUNCTION_COLOR);
        addButton(grid, "DEL", CalculatorKey.BACKSPACE, FUNCTION_COLOR);

        addButton(grid, "7", CalculatorKey.D7, DIGIT_COLOR);
        addButton(grid, "8", CalculatorKey.D8, DIGIT_COLOR);
        addButton(grid, "9", CalculatorKey.D9, DIGIT_COLOR);
        addButton(grid, "÷", CalculatorKey.DIVIDE, FUNCTION_COLOR);

        addButton(grid, "4", CalculatorKey.D4, DIGIT_COLOR);
        addButton(grid, "5", CalculatorKey.D5, DIGIT_COLOR);
        addButton(grid, "6", CalculatorKey.D6, DIGIT_COLOR);
        addButton(grid, "×", CalculatorKey.MULTIPLY, FUNCTION_COLOR);

        addButton(grid, "1", CalculatorKey.D1, DIGIT_COLOR);
        addButton(grid, "2", CalculatorKey.D2, DIGIT_COLOR);
        addButton(grid, "3", CalculatorKey.D3, DIGIT_COLOR);
        addButton(grid, "-", CalculatorKey.SUBTRACT, FUNCTION_COLOR);

        addButton(grid, "±", CalculatorKey.TOGGLE_SIGN, DIGIT_COLOR);
        addButton(grid, "0", CalculatorKey.D0, DIGIT_COLOR);
        addButton(grid, ".", CalculatorKey.DECIMAL_POINT, DIGIT_COLOR);
        addButton(grid, "+", CalculatorKey.ADD, FUNCTION_COLOR);

        // زر "=" بعرض النافذة تحت باقي الأزرار
        JPanel equalsRow = new JPanel(new BorderLayout());
        equalsRow.setOpaque(false);
        equalsRow.setPreferredSize(new Dimension(0, 56));
        addButton(equalsRow, "=", CalculatorKey.EQUALS, EQUALS_COLOR);

        JPanel buttons = new JPanel(new BorderLayout(0, 6));
        buttons.setOpaque(false);
        buttons.add(grid, BorderLayout.CENTER);
        buttons.add(equalsRow, BorderLayout.SOUTH);
        return buttons;
    }

    private void addButton(JPanel panel, String text, CalculatorKey key, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 20));
        button.setForeground(TEXT_COLOR);
        button.setBackground(color);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setMargin(new Insets(0, 0, 0, 0)); // حتى يظهر نص الزر كاملاً
        // بدون focus، حتى لا يضغط Enter أو Space آخر زر نقرنا عليه
        button.setFocusable(false);
        button.addActionListener(e -> press(key));
        panel.add(button);
    }

    private void addKeyboardShortcuts() {
        for (int digit = 0; digit <= 9; digit++) {
            bindCharacter((char) ('0' + digit), CalculatorKey.values()[digit]);
        }
        bindCharacter('.', CalculatorKey.DECIMAL_POINT);
        bindCharacter(',', CalculatorKey.DECIMAL_POINT);
        bindCharacter('+', CalculatorKey.ADD);
        bindCharacter('-', CalculatorKey.SUBTRACT);
        bindCharacter('*', CalculatorKey.MULTIPLY);
        bindCharacter('/', CalculatorKey.DIVIDE);
        bindCharacter('%', CalculatorKey.PERCENT);
        bindCharacter('=', CalculatorKey.EQUALS);

        bind(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), CalculatorKey.EQUALS);
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), CalculatorKey.BACKSPACE);
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), CalculatorKey.CLEAR_ENTRY);
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), CalculatorKey.CLEAR);
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), CalculatorKey.TOGGLE_SIGN);
    }

    private void bindCharacter(char character, CalculatorKey key) {
        bind(KeyStroke.getKeyStroke(character), key);
    }

    /** يربط زر كيبورد بزر من الآلة، ويشتغل طالما النافذة هي المفتوحة أمامنا. */
    private void bind(KeyStroke stroke, CalculatorKey key) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, key);
        getRootPane().getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                press(key);
            }
        });
    }

    private void press(CalculatorKey key) {
        engine.press(key);
        refresh();
    }

    /** يعرض حالة المحرك الحالية على الشاشة. */
    private void refresh() {
        String expression = engine.getExpression();
        // فراغ بدل النص الفارغ، حتى لا يختفي السطر وتتحرك الشاشة
        expressionLabel.setText(expression.isEmpty() ? " " : expression);
        displayLabel.setText(engine.getDisplay());
        displayLabel.setForeground(engine.hasError() ? ERROR_COLOR : TEXT_COLOR);
        fitFonts();
    }

    private void fitFonts() {
        fitFont(expressionLabel, EXPRESSION_FONT);
        fitFont(displayLabel, DISPLAY_FONT);
    }

    /** يبدأ من أكبر حجم خط، ويصغّره حتى يظهر النص كاملاً. */
    private void fitFont(JLabel label, int maxSize) {
        int available = label.getWidth() - 2 * TEXT_MARGIN;
        int size = maxSize;
        Font font = new Font(Font.SANS_SERIF, Font.PLAIN, size);
        while (size > MIN_FONT && label.getFontMetrics(font).stringWidth(label.getText()) > available) {
            size--;
            font = font.deriveFont((float) size);
        }
        label.setFont(font);
    }
}
