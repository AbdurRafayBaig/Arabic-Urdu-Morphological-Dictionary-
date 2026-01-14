package com.dictionary.presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import com.dictionary.business.IBusinessFacade;
import com.dictionary.dto.PrepositionMappingDTO;
import com.dictionary.dto.WordDTO;

public class PrepositionsFrame extends JFrame {

    private final IBusinessFacade businessFacade;
    private final JFrame parent;
    private final JTable table = new JTable();
    private List<PrepositionMappingDTO> current = new ArrayList<>();

    public PrepositionsFrame(IBusinessFacade businessFacade, JFrame parent) {
        this.businessFacade = businessFacade;
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setTitle("Preposition Management");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        JPanel header = new JPanel(new BorderLayout());
        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(e -> {
            dispose();
            parent.setVisible(true);
        });
        JLabel lblTitle = new JLabel("Preposition Management", SwingConstants.CENTER);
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
            current = businessFacade.getMappingsByWordId(wordId);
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
                    new String[]{"#", "Word (Arabic)", "Preposition", "Urdu Meaning"}, 0) {
                @Override public boolean isCellEditable(int r,int c){ return false; }
            };
            int serial = 1;
            for (PrepositionMappingDTO m : current) {
                model.addRow(new Object[]{serial++, wordArabic, m.getPreposition(), m.getUrduMeaning()});
            }
            table.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid ID.");
        }
    }

    private PrepositionMappingDTO getSelectedOrError() {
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
        JTextField prepField = new JTextField();
        JTextField urduField = new JTextField();

        Object[] fields = {
                "Word:", wordCombo,
                "Preposition (Arabic):", prepField,
                "Urdu Meaning:", urduField
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Add Preposition Mapping",
                JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        int index = wordCombo.getSelectedIndex();
        if (index < 0) return;
        int wordId = words.get(index).getId();

        PrepositionMappingDTO m = new PrepositionMappingDTO();
        m.setWordId(wordId);
        m.setPreposition(prepField.getText().trim());
        m.setUrduMeaning(urduField.getText().trim());

        boolean ok = businessFacade.addPrepositionMapping(m);
        JOptionPane.showMessageDialog(this, ok ? "Mapping added." : "Failed.");
    }

    private void updateSelected() {
        PrepositionMappingDTO m = getSelectedOrError();
        if (m == null) return;

        JTextField prepField = new JTextField(m.getPreposition());
        JTextField urduField = new JTextField(m.getUrduMeaning());

        Object[] fields = {
                "Preposition (Arabic):", prepField,
                "Urdu Meaning:", urduField
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Update Mapping",
                JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        m.setPreposition(prepField.getText().trim());
        m.setUrduMeaning(urduField.getText().trim());

        boolean ok = businessFacade.updatePrepositionMapping(m);
        JOptionPane.showMessageDialog(this, ok ? "Updated." : "Failed.");
    }

    private void deleteSelected() {
        PrepositionMappingDTO m = getSelectedOrError();
        if (m == null) return;

        int res = JOptionPane.showConfirmDialog(this,
                "Delete mapping?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION) return;

        boolean ok = businessFacade.deletePrepositionMapping(m.getId());
        JOptionPane.showMessageDialog(this, ok ? "Deleted." : "Failed.");
    }
}