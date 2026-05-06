package br.com.fisica;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public class App {
    private static final double GRAVITY = 9.8;
    private static final Color PAGE_BACKGROUND = new Color(245, 247, 250);
    private static final Color CARD_BORDER = new Color(218, 225, 233);
    private static final Color TITLE_COLOR = new Color(27, 38, 59);
    private static final Color BODY_COLOR = new Color(38, 50, 67);
    private static final Color MUTED_COLOR = new Color(79, 91, 110);
    private static final Color VALUE_COLOR = new Color(12, 92, 90);
    private static final Color MOVE_COLOR = new Color(176, 78, 31);
    private static final DecimalFormat FORMAT =
            new DecimalFormat("0.###", DecimalFormatSymbols.getInstance(Locale.US));

    private final JTextField massField = new JTextField("10");
    private final JTextField forceField = new JTextField("120");
    private final JTextField angleField = new JTextField("30");
    private final JTextField dynamicFrictionField = new JTextField("0.2");
    private final JTextField staticFrictionField = new JTextField("0.4");

    private final JLabel frictionResult = valueLabel("-");
    private final JLabel accelerationResult = valueLabel("-");
    private final JLabel movementResult = valueLabel("-");
    private final JLabel normalResult = valueLabel("-");
    private final JLabel staticNetForceResult = valueLabel("-");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Fall back to the default Swing theme if the system look and feel fails.
                }
                new App().show();
            }
        });
    }

    private void show() {
        JFrame frame = new JFrame("Calculadora de Atrito - Fisica");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(980, 600));
        frame.setContentPane(createContent());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createContent() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));
        root.setBackground(PAGE_BACKGROUND);

        JLabel title = new JLabel("Calculadora de Atrito");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TITLE_COLOR);

        JLabel subtitle = new JLabel("Informe os dados do bloco para calcular forca de atrito, aceleracao e movimento.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED_COLOR);

        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 18);
        main.add(createInputPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 0);
        main.add(createResultPanel(), gbc);

        root.add(header, BorderLayout.NORTH);
        root.add(main, BorderLayout.CENTER);
        return root;
    }

    private JPanel createInputPanel() {
        JPanel panel = cardPanel("Entradas");
        panel.setLayout(new BorderLayout(0, 18));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = baseConstraints();

        addInput(form, gbc, 0, "Massa (kg)", massField, "0 < m <= 100");
        addInput(form, gbc, 1, "Forca (N)", forceField, "0 < F <= 500");
        addInput(form, gbc, 2, "Angulo (graus)", angleField, "-90 < angulo < 90");
        addInput(form, gbc, 3, "Atrito dinamico (Md)", dynamicFrictionField, "0 < Md <= 1");
        addInput(form, gbc, 4, "Atrito estatico (Me)", staticFrictionField, "0 < Me <= 1 e Me > Md");

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(6, 0, 0, 0));

        JButton calculateButton = buildButton("Calcular", true);
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                calculate();
            }
        });

        JButton resetButton = buildButton("Resetar", false);
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                resetForm();
            }
        });

        GridBagConstraints buttonGbc = new GridBagConstraints();
        buttonGbc.gridx = 0;
        buttonGbc.gridy = 0;
        buttonGbc.weightx = 1;
        buttonGbc.fill = GridBagConstraints.HORIZONTAL;
        buttonGbc.insets = new Insets(0, 0, 0, 8);
        actions.add(calculateButton, buttonGbc);

        buttonGbc.gridx = 1;
        buttonGbc.insets = new Insets(0, 8, 0, 0);
        actions.add(resetButton, buttonGbc);

        panel.add(form, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = cardPanel("Resultados");
        panel.setLayout(new BorderLayout(0, 18));

        JPanel results = new JPanel();
        results.setOpaque(false);
        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));

        results.add(resultRow("Forca de atrito", frictionResult));
        results.add(Box.createVerticalStrut(10));
        results.add(resultRow("Aceleracao", accelerationResult));
        results.add(Box.createVerticalStrut(10));
        results.add(resultRow("O bloco se move?", movementResult));
        results.add(Box.createVerticalStrut(10));
        results.add(resultRow("Normal", normalResult));
        results.add(Box.createVerticalStrut(10));
        results.add(resultRow("Forca resultante estatica", staticNetForceResult));

        JLabel note = new JLabel(
                "<html>Criterio usado: se Fx for maior que Me x N, o bloco se move. Caso contrario, fica estatico.</html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        note.setForeground(MUTED_COLOR);
        note.setBorder(new EmptyBorder(10, 0, 0, 0));

        panel.add(results, BorderLayout.CENTER);
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel resultRow(String label, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(232, 237, 243)),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.setForeground(BODY_COLOR);

        row.add(text, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private JPanel cardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(TITLE_COLOR);

        JPanel wrapper = new JPanel(new BorderLayout(0, 18));
        wrapper.setOpaque(false);
        wrapper.add(label, BorderLayout.NORTH);
        panel.setLayout(new BorderLayout());
        panel.add(wrapper, BorderLayout.NORTH);
        return panel;
    }

    private void addInput(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field, String hint) {
        JPanel labelPanel = new JPanel(new BorderLayout(0, 3));
        labelPanel.setOpaque(false);

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        title.setForeground(BODY_COLOR);

        JLabel subtitle = new JLabel(hint);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED_COLOR);

        labelPanel.add(title, BorderLayout.NORTH);
        labelPanel.add(subtitle, BorderLayout.SOUTH);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setHorizontalAlignment(SwingConstants.RIGHT);
        field.setPreferredSize(new Dimension(190, 36));

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.55;
        gbc.insets = new Insets(0, 0, 14, 16);
        panel.add(labelPanel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(field, gbc);
    }

    private GridBagConstraints baseConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        return gbc;
    }

    private JButton buildButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", primary ? Font.BOLD : Font.PLAIN, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 40));
        if (primary) {
            button.setBackground(new Color(28, 110, 160));
            button.setForeground(Color.WHITE);
        }
        return button;
    }

    private static JLabel valueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(VALUE_COLOR);
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    private void calculate() {
        try {
            double mass = parseValue(massField, "Massa");
            double force = parseValue(forceField, "Forca");
            double angle = parseValue(angleField, "Angulo");
            double dynamicFriction = parseValue(dynamicFrictionField, "Atrito dinamico");
            double staticFriction = parseValue(staticFrictionField, "Atrito estatico");

            validateInputs(mass, force, angle, dynamicFriction, staticFriction);

            double radians = Math.toRadians(angle);
            double fx = force * Math.cos(radians);
            double fy = force * Math.sin(radians);
            double normal = mass * GRAVITY - fy;

            if (normal <= 0) {
                throw new IllegalArgumentException("A normal ficou menor ou igual a zero. Nesse caso, o bloco sairia do chao.");
            }

            double maximumStaticFriction = staticFriction * normal;
            double staticNetForce = fx - maximumStaticFriction;
            boolean moves = staticNetForce > 0;

            double frictionForce;
            double acceleration;
            if (moves) {
                frictionForce = dynamicFriction * normal;
                acceleration = (fx - frictionForce) / mass;
            } else {
                frictionForce = fx;
                acceleration = 0;
            }

            frictionResult.setText(format(frictionForce) + " N");
            accelerationResult.setText(format(acceleration) + " m/s2");
            movementResult.setText(moves ? "Sim" : "Nao");
            movementResult.setForeground(moves ? MOVE_COLOR : VALUE_COLOR);
            normalResult.setText(format(normal) + " N");
            staticNetForceResult.setText(format(staticNetForce) + " N");
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    null,
                    exception.getMessage(),
                    "Entrada invalida",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private double parseValue(JTextField field, String fieldName) {
        String rawValue = field.getText().trim().replace(',', '.');
        if (rawValue.isEmpty()) {
            throw new IllegalArgumentException("Preencha o campo " + fieldName + ".");
        }

        try {
            return Double.parseDouble(rawValue);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Digite um numero valido em " + fieldName + ".");
        }
    }

    private void validateInputs(double mass, double force, double angle, double dynamicFriction, double staticFriction) {
        if (mass <= 0 || mass > 100) {
            throw new IllegalArgumentException("A massa deve obedecer: 0 < m <= 100 kg.");
        }
        if (force <= 0 || force > 500) {
            throw new IllegalArgumentException("A forca deve obedecer: 0 < F <= 500 N.");
        }
        if (angle <= -90 || angle >= 90) {
            throw new IllegalArgumentException("O angulo deve obedecer: -90 < angulo < 90.");
        }
        if (dynamicFriction <= 0 || dynamicFriction > 1) {
            throw new IllegalArgumentException("O atrito dinamico deve obedecer: 0 < Md <= 1.");
        }
        if (staticFriction <= 0 || staticFriction > 1) {
            throw new IllegalArgumentException("O atrito estatico deve obedecer: 0 < Me <= 1.");
        }
        if (staticFriction <= dynamicFriction) {
            throw new IllegalArgumentException("O atrito estatico precisa ser maior que o atrito dinamico: Me > Md.");
        }
    }

    private String format(double value) {
        return FORMAT.format(value);
    }

    private void resetForm() {
        massField.setText("");
        forceField.setText("");
        angleField.setText("");
        dynamicFrictionField.setText("");
        staticFrictionField.setText("");

        frictionResult.setText("-");
        accelerationResult.setText("-");
        movementResult.setText("-");
        movementResult.setForeground(VALUE_COLOR);
        normalResult.setText("-");
        staticNetForceResult.setText("-");
        massField.requestFocusInWindow();
    }
}
