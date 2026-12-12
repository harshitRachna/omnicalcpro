import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.math.MathContext;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Main {

    enum Operation { ADD, SUBTRACT, MULTIPLY, DIVIDE }

    static class CalculatorState {
        String displayValue = "0";
        BigDecimal accumulator = null;
        Operation pendingOperation = null;
        boolean isEnteringNewNumber = true;
        boolean showClear = false;
        Operation lastOperation = null;
        BigDecimal lastOperand = null;
        boolean isError = false;
    }

    private static CalculatorState state = new CalculatorState();
    private static JLabel displayLabel;
    private static JButton[] operatorButtons = new JButton[4];
    private static Operation[] operations = { Operation.DIVIDE, Operation.MULTIPLY, Operation.SUBTRACT, Operation.ADD };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        JFrame frame = new JFrame("OmniCalc Pro - Scientific Tablet Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(380, 620);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Color.BLACK);
        frame.setLayout(new BorderLayout());

        // Display panel
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBackground(Color.BLACK);
        displayPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));

        displayLabel = new JLabel("0", SwingConstants.RIGHT);
        displayLabel.setForeground(Color.WHITE);
        displayLabel.setFont(new Font("SF Pro Text", Font.PLAIN, 56));
        displayPanel.add(displayLabel, BorderLayout.SOUTH);

        frame.add(displayPanel, BorderLayout.NORTH);

        // Buttons Grid
        JPanel gridPanel = new JPanel(new GridLayout(5, 4, 12, 12));
        gridPanel.setBackground(Color.BLACK);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 24, 16));

        // Colors
        Color functionBg = new Color(0xA5, 0xA5, 0xA5);
        Color functionText = Color.BLACK;

        Color operatorBg = new Color(0xFF, 0x9F, 0x0A);
        Color operatorText = Color.WHITE;

        Color numberBg = new Color(0x33, 0x33, 0x33);
        Color numberText = Color.WHITE;

        // Row 1
        JButton btnClear = createButton(state.showClear ? "C" : "AC", functionBg, functionText);
        JButton btnToggleSign = createButton("⁺/₋", functionBg, functionText);
        JButton btnPercent = createButton("%", functionBg, functionText);
        JButton btnDivide = createButton("÷", operatorBg, operatorText);
        operatorButtons[0] = btnDivide;

        gridPanel.add(btnClear);
        gridPanel.add(btnToggleSign);
        gridPanel.add(btnPercent);
        gridPanel.add(btnDivide);

        // Row 2
        JButton btn7 = createButton("7", numberBg, numberText);
        JButton btn8 = createButton("8", numberBg, numberText);
        JButton btn9 = createButton("9", numberBg, numberText);
        JButton btnMultiply = createButton("×", operatorBg, operatorText);
        operatorButtons[1] = btnMultiply;

        gridPanel.add(btn7);
        gridPanel.add(btn8);
        gridPanel.add(btn9);
        gridPanel.add(btnMultiply);

        // Row 3
        JButton btn4 = createButton("4", numberBg, numberText);
        JButton btn5 = createButton("5", numberBg, numberText);
        JButton btn6 = createButton("6", numberBg, numberText);
        JButton btnSubtract = createButton("−", operatorBg, operatorText);
        operatorButtons[2] = btnSubtract;

        gridPanel.add(btn4);
        gridPanel.add(btn5);
        gridPanel.add(btn6);
        gridPanel.add(btnSubtract);

        // Row 4
        JButton btn1 = createButton("1", numberBg, numberText);
        JButton btn2 = createButton("2", numberBg, numberText);
        JButton btn3 = createButton("3", numberBg, numberText);
        JButton btnAdd = createButton("+", operatorBg, operatorText);
        operatorButtons[3] = btnAdd;

        gridPanel.add(btn1);
        gridPanel.add(btn2);
        gridPanel.add(btn3);
        gridPanel.add(btnAdd);

        // Row 5: 0, ., =
        JButton btn0 = createButton("0", numberBg, numberText);
        JButton btnDot = createButton(".", numberBg, numberText);
        JButton btnEquals = createButton("=", operatorBg, operatorText);

        gridPanel.add(btn0);
        gridPanel.add(new JLabel()); // Spacer for grid alignment
        gridPanel.add(btnDot);
        gridPanel.add(btnEquals);

        frame.add(gridPanel, BorderLayout.CENTER);

        // Event Listeners
        Runnable updateUI = () -> {
            displayLabel.setText(state.displayValue);
            btnClear.setText(state.showClear ? "C" : "AC");
            int len = state.displayValue.length();
            if (len <= 6) displayLabel.setFont(new Font("SF Pro Text", Font.PLAIN, 56));
            else if (len <= 8) displayLabel.setFont(new Font("SF Pro Text", Font.PLAIN, 46));
            else displayLabel.setFont(new Font("SF Pro Text", Font.PLAIN, 36));
        };

        btn7.addActionListener(e -> { inputDigit('7'); updateUI.run(); });
        btn8.addActionListener(e -> { inputDigit('8'); updateUI.run(); });
        btn9.addActionListener(e -> { inputDigit('9'); updateUI.run(); });
        btn4.addActionListener(e -> { inputDigit('4'); updateUI.run(); });
        btn5.addActionListener(e -> { inputDigit('5'); updateUI.run(); });
        btn6.addActionListener(e -> { inputDigit('6'); updateUI.run(); });
        btn1.addActionListener(e -> { inputDigit('1'); updateUI.run(); });
        btn2.addActionListener(e -> { inputDigit('2'); updateUI.run(); });
        btn3.addActionListener(e -> { inputDigit('3'); updateUI.run(); });
        btn0.addActionListener(e -> { inputDigit('0'); updateUI.run(); });
        btnDot.addActionListener(e -> { inputDecimal(); updateUI.run(); });

        btnClear.addActionListener(e -> { inputClear(); updateUI.run(); });
        btnToggleSign.addActionListener(e -> { toggleSign(); updateUI.run(); });
        btnPercent.addActionListener(e -> { inputPercentage(); updateUI.run(); });

        btnDivide.addActionListener(e -> { inputOperation(Operation.DIVIDE); updateUI.run(); });
        btnMultiply.addActionListener(e -> { inputOperation(Operation.MULTIPLY); updateUI.run(); });
        btnSubtract.addActionListener(e -> { inputOperation(Operation.SUBTRACT); updateUI.run(); });
        btnAdd.addActionListener(e -> { inputOperation(Operation.ADD); updateUI.run(); });
        btnEquals.addActionListener(e -> { inputEquals(); updateUI.run(); });

        frame.setVisible(true);
        System.out.println("iOS iPhone Calculator Application launched successfully!");
    }

    private static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else {
                    g2.setColor(bg);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 60, 60));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setForeground(fg);
        btn.setFont(new Font("SF Pro Text", Font.BOLD, 24));
        return btn;
    }

    private static void inputDigit(char digit) {
        if (state.isError) {
            state = new CalculatorState();
            state.displayValue = String.valueOf(digit);
            state.isEnteringNewNumber = false;
            state.showClear = true;
            return;
        }

        String currentDisplay = state.isEnteringNewNumber ? "" : state.displayValue.replace(",", "");
        if (currentDisplay.replace(".", "").replace("-", "").length() >= 9) return;

        String newDisplay = currentDisplay.equals("0") ? String.valueOf(digit) : currentDisplay + digit;
        state.displayValue = formatNumber(newDisplay);
        state.isEnteringNewNumber = false;
        state.showClear = true;
    }

    private static void inputDecimal() {
        if (state.isError) {
            state = new CalculatorState();
            state.displayValue = "0.";
            state.isEnteringNewNumber = false;
            state.showClear = true;
            return;
        }
        String raw = state.isEnteringNewNumber ? "0" : state.displayValue.replace(",", "");
        if (!raw.contains(".")) {
            state.displayValue = formatNumber(raw + ".");
            state.isEnteringNewNumber = false;
            state.showClear = true;
        }
    }

    private static void inputOperation(Operation op) {
        if (state.isError) return;
        BigDecimal currentVal = parseDisplay(state.displayValue);

        if (state.accumulator != null && state.pendingOperation != null && !state.isEnteringNewNumber) {
            BigDecimal res = calculate(state.accumulator, currentVal, state.pendingOperation);
            if (res == null) {
                state.displayValue = "Error";
                state.isError = true;
                state.accumulator = null;
                state.pendingOperation = null;
            } else {
                state.displayValue = formatNumber(res);
                state.accumulator = res;
                state.pendingOperation = op;
                state.isEnteringNewNumber = true;
            }
        } else {
            state.accumulator = currentVal;
            state.pendingOperation = op;
            state.isEnteringNewNumber = true;
        }
    }

    private static void inputEquals() {
        if (state.isError) return;
        BigDecimal currentVal = parseDisplay(state.displayValue);

        if (state.pendingOperation != null && state.accumulator != null) {
            Operation op = state.pendingOperation;
            BigDecimal res = calculate(state.accumulator, currentVal, op);
            if (res == null) {
                state.displayValue = "Error";
                state.isError = true;
            } else {
                state.displayValue = formatNumber(res);
                state.accumulator = null;
                state.pendingOperation = null;
                state.isEnteringNewNumber = true;
                state.lastOperation = op;
                state.lastOperand = currentVal;
            }
        } else if (state.lastOperation != null && state.lastOperand != null) {
            BigDecimal res = calculate(currentVal, state.lastOperand, state.lastOperation);
            if (res == null) {
                state.displayValue = "Error";
                state.isError = true;
            } else {
                state.displayValue = formatNumber(res);
                state.isEnteringNewNumber = true;
            }
        }
    }

    private static void inputClear() {
        if (state.showClear && !state.isError) {
            state.displayValue = "0";
            state.isEnteringNewNumber = true;
            state.showClear = false;
        } else {
            state = new CalculatorState();
        }
    }

    private static void toggleSign() {
        if (state.isError || state.displayValue.equals("0")) return;
        BigDecimal current = parseDisplay(state.displayValue);
        state.displayValue = formatNumber(current.negate());
    }

    private static void inputPercentage() {
        if (state.isError) return;
        BigDecimal current = parseDisplay(state.displayValue);
        BigDecimal res = (state.accumulator != null && state.pendingOperation != null)
                ? state.accumulator.multiply(current).divide(new BigDecimal(100), MathContext.DECIMAL64)
                : current.divide(new BigDecimal(100), MathContext.DECIMAL64);
        state.displayValue = formatNumber(res);
    }

    private static BigDecimal parseDisplay(String str) {
        try {
            return new BigDecimal(str.replace(",", ""));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private static BigDecimal calculate(BigDecimal op1, BigDecimal op2, Operation op) {
        try {
            switch (op) {
                case ADD: return op1.add(op2);
                case SUBTRACT: return op1.subtract(op2);
                case MULTIPLY: return op1.multiply(op2);
                case DIVIDE:
                    if (op2.compareTo(BigDecimal.ZERO) == 0) return null;
                    return op1.divide(op2, MathContext.DECIMAL64);
                default: return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static String formatNumber(BigDecimal bd) {
        return formatNumber(bd.stripTrailingZeros().toPlainString());
    }

    private static String formatNumber(String str) {
        if (str.equals("Error") || str.isEmpty()) return str;
        boolean hasDot = str.endsWith(".");
        String[] parts = str.split("\\.");
        String intPart = parts[0].replace(",", "");
        String decPart = parts.length > 1 ? parts[1] : null;

        String formattedInt;
        try {
            BigDecimal bd = new BigDecimal(intPart.isEmpty() ? "0" : intPart);
            DecimalFormat df = new DecimalFormat("#,##0", new DecimalFormatSymbols(Locale.US));
            formattedInt = df.format(bd);
        } catch (Exception e) {
            formattedInt = intPart;
        }

        if (hasDot) return formattedInt + ".";
        if (decPart != null) return formattedInt + "." + decPart;
        return formattedInt;
    }
}
