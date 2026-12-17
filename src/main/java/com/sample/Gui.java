package com.sample;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

public class Gui extends JFrame {
    private final Texts texts = new Texts("/i18n/pl.json");
    private Engine engine = new Engine();

    private final JLabel questionLabel = new JLabel();
    private final JPanel optionsPanel = new JPanel();
    private final JButton nextButton = new JButton(texts.get("ui", "next"));
    private final List<AbstractButton> buttons = new ArrayList<>();
    private Question current;
    private boolean finished;

    public Gui() {
        super();
        setTitle(texts.get("ui", "title"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 460);
        setLocationRelativeTo(null);

        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        questionLabel.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        setLayout(new BorderLayout());
        add(questionLabel, BorderLayout.NORTH);
        add(optionsPanel, BorderLayout.CENTER);
        add(nextButton, BorderLayout.SOUTH);

        nextButton.addActionListener(e -> onNext());
        showNext();
    }

    private void showNext() {
        optionsPanel.removeAll();
        buttons.clear();
        current = engine.nextQuestion();

        if (current == null) {
            showResult();
            return;
        }

        questionLabel.setText("<html><body style='width:400px'><b>" + texts.get("questions", current.id) + "</b></body></html>");
        ButtonGroup group = new ButtonGroup();
        for (String opt : current.options) {
            String label = texts.get("answers", current.id + "." + opt);
            AbstractButton b = current.isMulti() ? new JCheckBox(label) : new JRadioButton(label);
            b.setActionCommand(opt);
            if (!current.isMulti()) {
                group.add(b);
            }
            buttons.add(b);
            optionsPanel.add(b);
        }
        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void onNext() {
        if (finished) {
            engine.dispose();
            engine = new Engine();
            finished = false;
            nextButton.setText(texts.get("ui", "next"));
            showNext();
            return;
        }

        List<String> chosen = new ArrayList<>();
        for (AbstractButton b : buttons) {
            if (b.isSelected()) {
                chosen.add(b.getActionCommand());
            }
        }
        if (chosen.isEmpty()) {
            JOptionPane.showMessageDialog(this, texts.get("ui", "choose"));
            return;
        }
        try {
            engine.answer(current, chosen);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
        showNext();
    }

    private void showResult() {
        finished = true;
        nextButton.setText(texts.get("ui", "restart"));
        List<String> recs = engine.recommendations();
        if (recs.isEmpty()) {
            questionLabel.setText("<html><b>" + texts.get("ui", "noresult") + "</b></html>");
        } else {
            questionLabel.setText("<html><b>" + texts.get("ui", "result") + "</b></html>");
            for (String r : recs) {
                optionsPanel.add(new JLabel(texts.get("channels", r)));
            }
        }
        optionsPanel.revalidate();
        optionsPanel.repaint();
    }
}