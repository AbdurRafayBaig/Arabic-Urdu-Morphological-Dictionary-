package com.dictionary.presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import com.dictionary.business.IBusinessFacade;
import com.dictionary.dto.ExampleDTO;
import com.dictionary.dto.WordDTO;

public class ExamplesFrame extends JFrame {

    private final IBusinessFacade businessFacade;
    private final JFrame parent;
    private final JTable table = new JTable();
    private List<ExampleDTO> current = new ArrayList<>();

    public ExamplesFrame(IBusinessFacade businessFacade, JFrame parent) {
        this.businessFacade = businessFacade;
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setTitle("Example Management");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        JPanel header = new JPanel(new BorderLayout());
        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(e -> {
            dispose();
            parent.setVisible(true);
        });
        JLabel lblTitle = new JLabel("Example Management", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        header.add(btnBack, BorderLayout.WEST);
        header.add(lblTitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnViewForWord = new JButton("View for Word ID");
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update Selected");
        JButton btnDelete = new JButton("Delete Selected");
        bottom.add(btnViewForWord);
        bottom.add(btnAdd);
        bottom.add(btnUpdate);
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        btnViewForWord.addActionListener(e -> viewForWordDialog());
        btnAdd.addActionListener(e -> showAddDialog());
        btnUpdate.addActionListener(e -> updateSelected());
        btnDelete.addActionListener(e -> deleteSelected());

        attachContextMenu();
    }

    private void attachContextMenu() {
        final JPopupMenu popup = new JPopupMenu();
        JMenuItem miView = new JMenuItem("View for Word ID");
        JMenuItem miAdd = new JMenuItem("Add");
        JMenuItem miUpdate = new JMenuItem("Update Selected");
        JMenuItem miDelete = new JMenuItem("Delete Selected");

        popup.add(miView);
        popup.add(miAdd);
        popup.add(miUpdate);
        popup.add(miDelete);

        miView.addActionListener(e -> viewForWordDialog());
        miAdd.addActionListener(e -> showAddDialog());
        miUpdate.addActionListener(e -> updateSelected());
        miDelete.addActionListener(e -> deleteSelected());

        table.addMouseListener(new MouseAdapter() {
            private void showPopup(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0 && row < table.getRowCount()) {
                    table.setRowSelectionInterval(row, row);
                }
                popup.show(e.getComponent(), e.getX(), e.getY());
            }

            @Override public void mousePressed(MouseEvent e){ if (e.isPopupTrigger()) showPopup(e); }
            @Override public void mouseReleased(MouseEvent e){ if (e.isPopupTrigger()) showPopup(e); }
        });
    }

    private void viewForWordDialog() {
        String s = JOptionPane.showInputDialog(this, "Enter Word ID:");
        if (s == null || s.trim().isEmpty()) return;
        try {
            int wordId = Integer.parseInt(s.trim());
            current = businessFacade.getExamplesByWordId(wordId);
            if (current == null) current = new ArrayList<>();

            List<WordDTO> words = businessFacade.getAllWords();
            String wordArabic = "";
            if (words != null) {
                for (WordDTO w : words) {
                    if (w.getId() == wordId) {
                        wordArabic = w.getArabicForm();
                        break;
                    }
                }
            }

            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"#", "Word (Arabic)", "Sentence", "Source", "Reference"}, 0) {
                @Override public boolean isCellEditable(int r,int c){ return false; }
            };
            int serial = 1;
            for (ExampleDTO ex : current) {
                model.addRow(new Object[]{
                        serial++, wordArabic,
                        ex.getSentence(), ex.getSource(), ex.getReference()
                });
            }
            table.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid ID.");
        }
    }

    private ExampleDTO getSelectedOrError() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= current.size()) {
            JOptionPane.showMessageDialog(this, "Invalid selection.");
            return null;
        }
        return current.get(modelRow);
    }

    private void showAddDialog() {
        List<WordDTO> words = businessFacade.getAllWords();
        if (words == null || words.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No words available. Add words first.");
            return;
        }

        String[] labels = new String[words.size()];
        for (int i = 0; i < words.size(); i++) {
            WordDTO w = words.get(i);
            labels[i] = w.getId() + " - " + w.getArabicForm();
        }

        JComboBox<String> wordCombo = new JComboBox<>(labels);
        JTextField sentence = new JTextField();
        JTextField source = new JTextField();
        JTextField reference = new JTextField();

        Object[] fields = {
                "Word:", wordCombo,
                "Sentence (Arabic):", sentence,
                "Source:", source,
                "Reference:", reference
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Example",
                JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        int index = wordCombo.getSelectedIndex();
        if (index < 0) return;
        int wordId = words.get(index).getId();

        ExampleDTO ex = new ExampleDTO();
        ex.setWordId(wordId);
        ex.setSentence(sentence.getText().trim());
        ex.setSource(source.getText().trim());
        ex.setReference(reference.getText().trim());

        boolean ok = businessFacade.addExample(ex);
        JOptionPane.showMessageDialog(this, ok ? "Example added." : "Failed.");
    }

    private void updateSelected() {
        ExampleDTO ex = getSelectedOrError();
        if (ex == null) return;

        JTextField sentence = new JTextField(ex.getSentence());
        JTextField source = new JTextField(ex.getSource());
        JTextField reference = new JTextField(ex.getReference());

        Object[] fields = {
                "Sentence (Arabic):", sentence,
                "Source:", source,
                "Reference:", reference
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Update Example",
                JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        ex.setSentence(sentence.getText().trim());
        ex.setSource(source.getText().trim());
        ex.setReference(reference.getText().trim());

        boolean ok = businessFacade.updateExample(ex);
        JOptionPane.showMessageDialog(this, ok ? "Updated." : "Failed.");
    }

    private void deleteSelected() {
        ExampleDTO ex = getSelectedOrError();
        if (ex == null) return;

        int res = JOptionPane.showConfirmDialog(this,
                "Delete example?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION) return;

        boolean ok = businessFacade.deleteExample(ex.getId());
        JOptionPane.showMessageDialog(this, ok ? "Deleted." : "Failed.");
    }
}