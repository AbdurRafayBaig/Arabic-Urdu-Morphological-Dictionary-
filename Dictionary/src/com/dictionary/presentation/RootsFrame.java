package com.dictionary.presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import com.dictionary.business.IBusinessFacade;
import com.dictionary.dto.RootDTO;

public class RootsFrame extends JFrame {

    private final IBusinessFacade businessFacade;
    private final JFrame parent;
    private final JTable table = new JTable();
    private List<RootDTO> currentRoots = new ArrayList<>();

    public RootsFrame(IBusinessFacade businessFacade, JFrame parent) {
        this.businessFacade = businessFacade;
        this.parent = parent;
        initUI();
    }

    private void initUI() {
        setTitle("Root Management");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        JPanel header = new JPanel(new BorderLayout());
        JButton btnBack = new JButton("Back");
        btnBack.addActionListener(e -> {
            dispose();
            parent.setVisible(true);
        });
        JLabel lblTitle = new JLabel("Root Management", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        header.add(btnBack, BorderLayout.WEST);
        header.add(lblTitle, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnViewAll = new JButton("View All");
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update Selected");
        JButton btnDelete = new JButton("Delete Selected");
        bottom.add(btnViewAll);
        bottom.add(btnAdd);
        bottom.add(btnUpdate);
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        btnViewAll.addActionListener(e -> listRoots());
        btnAdd.addActionListener(e -> showAddDialog());
        btnUpdate.addActionListener(e -> updateSelected());
        btnDelete.addActionListener(e -> deleteSelected());

        attachContextMenu();
        listRoots();
    }

    private void attachContextMenu() {
        final JPopupMenu popup = new JPopupMenu();
        JMenuItem miViewAll = new JMenuItem("View All Roots");
        JMenuItem miAdd = new JMenuItem("Add Root");
        JMenuItem miUpdate = new JMenuItem("Update Root");
        JMenuItem miDelete = new JMenuItem("Delete Root");

        popup.add(miViewAll);
        popup.add(miAdd);
        popup.add(miUpdate);
        popup.add(miDelete);

        miViewAll.addActionListener(e -> listRoots());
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

    private void listRoots() {
        currentRoots = businessFacade.getAllRoots();
        if (currentRoots == null) currentRoots = new ArrayList<>();

        DefaultTableModel model = new DefaultTableModel(new String[]{"#", "Root Letters"}, 0) {
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        int serial = 1;
        for (RootDTO r : currentRoots) {
            model.addRow(new Object[]{serial++, r.getRootLetters()});
        }
        table.setModel(model);
    }

    private RootDTO getSelectedOrError() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= currentRoots.size()) {
            JOptionPane.showMessageDialog(this, "Invalid selection.");
            return null;
        }
        return currentRoots.get(modelRow);
    }

    private void showAddDialog() {
        String letters = JOptionPane.showInputDialog(this, "Enter root letters (Arabic):");
        if (letters == null || letters.trim().isEmpty()) return;

        RootDTO dto = new RootDTO();
        dto.setRootLetters(letters.trim());

        boolean ok = businessFacade.addRoot(dto);
        JOptionPane.showMessageDialog(this, ok ? "Root added." : "Failed.");
        if (ok) listRoots();
    }

    private void updateSelected() {
        RootDTO selected = getSelectedOrError();
        if (selected == null) return;

        String letters = JOptionPane.showInputDialog(this,
                "New root letters:", selected.getRootLetters());
        if (letters == null || letters.trim().isEmpty()) return;

        selected.setRootLetters(letters.trim());
        boolean ok = businessFacade.updateRoot(selected);
        JOptionPane.showMessageDialog(this, ok ? "Updated." : "Failed.");
        if (ok) listRoots();
    }

    private void deleteSelected() {
        RootDTO selected = getSelectedOrError();
        if (selected == null) return;

        int res = JOptionPane.showConfirmDialog(this,
                "Delete root: " + selected.getRootLetters() + " ?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION) return;

        boolean ok = businessFacade.deleteRoot(selected.getId());
        JOptionPane.showMessageDialog(this, ok ? "Deleted." : "Failed.");
        if (ok) listRoots();
    }
}