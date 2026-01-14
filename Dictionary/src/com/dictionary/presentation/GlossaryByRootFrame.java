package com.dictionary.presentation;

import com.dictionary.business.IBusinessFacade;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;

public class GlossaryByRootFrame extends JFrame {

    private final IBusinessFacade businessFacade;
    private final JFrame parent;
    private JTextArea textArea;
    private JTable table;
    private DefaultTableModel model;

    public GlossaryByRootFrame(IBusinessFacade businessFacade, JFrame parent) {
        this.businessFacade = businessFacade;
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setTitle("Text Glossary by Root");
        setSize(900, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JLabel header = new JLabel("Generate Glossary Grouped by Root (From Input Text Only)", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(18f));
        add(header, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(textArea.getFont().deriveFont(15f));
        JScrollPane textScroll = new JScrollPane(textArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("Paste Arabic Text"));

        model = new DefaultTableModel(new String[] { "Root", "Words" }, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder(" Glossary "));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, textScroll, tableScroll);
        splitPane.setResizeWeight(0.4);
        add(splitPane, BorderLayout.CENTER);

        JButton generateButton = new JButton("Generate Glossary");
        JButton closeButton = new JButton("Close");

        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomButtons.add(closeButton);
        bottomButtons.add(generateButton);

        add(bottomButtons, BorderLayout.SOUTH);

        generateButton.addActionListener(e -> generateGlossary());
        closeButton.addActionListener(e -> dispose());
    }

    private void generateGlossary() {
        String text = textArea.getText();
        if (text == null || text.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter some Arabic text first ");
            return;
        }
        try {
            Map<String, List<String>> glossary = businessFacade.buildGlossaryByRoot(text);
            model.setRowCount(0);
            if (glossary == null || glossary.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No roots with more than one word were found in the provided text.");
                return;
            }
            for (Map.Entry<String, List<String>> entry : glossary.entrySet()) {
                String root = entry.getKey();
                List<String> wordsList = entry.getValue();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < wordsList.size(); i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(wordsList.get(i));
                }
                model.addRow(new Object[] { root, sb.toString() });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error while generating glossary: " + ex.getMessage());
        }
    }
}