package com.dictionary.presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import com.dictionary.business.IBusinessFacade;
import com.dictionary.dto.MetadataDTO;
import com.dictionary.dto.WordDTO;

public class MetadataFrame extends JFrame {

	private final IBusinessFacade businessFacade;
	private final JFrame parent;
	private final JTable table = new JTable();
	private List<MetadataDTO> current = new ArrayList<>();

	public MetadataFrame(IBusinessFacade businessFacade, JFrame parent) {
		this.businessFacade = businessFacade;
		this.parent = parent;
		initUI();
	}

	private void initUI() {
		setTitle("Metadata Management");
		setSize(900, 550);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(6, 6));

		JPanel header = new JPanel(new BorderLayout());
		JButton btnBack = new JButton("Back");
		btnBack.addActionListener(e -> {
			dispose();
			parent.setVisible(true);
		});
		JLabel lblTitle = new JLabel("Metadata Management", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
		header.add(btnBack, BorderLayout.WEST);
		header.add(lblTitle, BorderLayout.CENTER);
		add(header, BorderLayout.NORTH);

		table.setFillsViewportHeight(true);
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnViewAll = new JButton("View All");
		JButton btnAdd = new JButton("Add");
		JButton btnViewForWord = new JButton("View through Word ID");
		JButton btnUpdate = new JButton("Update Selected");
		JButton btnDelete = new JButton("Delete Selected");

		bottom.add(btnViewAll);
		bottom.add(btnAdd);
		bottom.add(btnViewForWord);
		bottom.add(btnUpdate);
		bottom.add(btnDelete);
		add(bottom, BorderLayout.SOUTH);

		btnViewAll.addActionListener(e -> listAll());
		btnAdd.addActionListener(e -> showAddDialog());
		btnViewForWord.addActionListener(e -> viewForWordDialog());
		btnUpdate.addActionListener(e -> updateSelected());
		btnDelete.addActionListener(e -> deleteSelected());

		attachContextMenu();
		listAll();
	}

	private void attachContextMenu() {
		final JPopupMenu popup = new JPopupMenu();
		JMenuItem miViewAll = new JMenuItem("View All");
		JMenuItem miAdd = new JMenuItem("Add");
		JMenuItem miUpdate = new JMenuItem("Update Selected");
		JMenuItem miDelete = new JMenuItem("Delete Selected");

		popup.add(miViewAll);
		popup.add(miAdd);
		popup.add(miUpdate);
		popup.add(miDelete);

		miViewAll.addActionListener(e -> listAll());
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

			@Override
			public void mousePressed(MouseEvent e) {
				if (e.isPopupTrigger())
					showPopup(e);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if (e.isPopupTrigger())
					showPopup(e);
			}
		});
	}

	private void listAll() {
		current = businessFacade.getAllMetadata();
		if (current == null)
			current = new ArrayList<>();

		java.util.List<WordDTO> words = businessFacade.getAllWords();

		DefaultTableModel model = new DefaultTableModel(
				new String[] { "#", "Word (Arabic)", "Gender", "Number", "Case", "Verb Form", "Tense", "Transitivity" },
				0) {
			@Override
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};

		int serial = 1;
		for (MetadataDTO m : current) {
			String wordArabic = "";
			if (words != null) {
				for (WordDTO w : words) {
					if (w.getId() == m.getWordId()) {
						wordArabic = w.getArabicForm();
						break;
					}
				}
			}
			model.addRow(new Object[] { serial++, wordArabic, m.getGender(), m.getNumber(), m.getGrammaticalCase(),
					m.getVerbForm(), m.getTense(), m.getTransitivity() });
		}
		table.setModel(model);
	}

	private MetadataDTO getSelectedOrError() {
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
		java.util.List<WordDTO> words = businessFacade.getAllWords();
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
		JTextField gender = new JTextField();
		JTextField number = new JTextField();
		JTextField caseType = new JTextField();
		JTextField verbForm = new JTextField();
		JTextField tense = new JTextField();
		JTextField trans = new JTextField();

		Object[] fields = { "Word:", wordCombo, "Gender:", gender, "Number:", number, "Case:", caseType, "Verb Form:",
				verbForm, "Tense:", tense, "Transitivity:", trans };

		int opt = JOptionPane.showConfirmDialog(this, fields, "Add Metadata", JOptionPane.OK_CANCEL_OPTION);
		if (opt != JOptionPane.OK_OPTION)
			return;

		int index = wordCombo.getSelectedIndex();
		if (index < 0)
			return;
		int wordId = words.get(index).getId();

		MetadataDTO m = new MetadataDTO();
		m.setWordId(wordId);
		m.setGender(gender.getText().trim());
		m.setNumber(number.getText().trim());
		m.setGrammaticalCase(caseType.getText().trim());
		m.setVerbForm(verbForm.getText().trim());
		m.setTense(tense.getText().trim());
		m.setTransitivity(trans.getText().trim());

		boolean ok = businessFacade.addMetadata(m);
		JOptionPane.showMessageDialog(this, ok ? "Metadata added." : "Failed.");
		if (ok)
			listAll();
	}

	private void viewForWordDialog() {
		String s = JOptionPane.showInputDialog(this, "Enter Word ID:");
		if (s == null || s.trim().isEmpty())
			return;

		try {
			int wordId = Integer.parseInt(s.trim());

			current = businessFacade.getMetadataByWordId(wordId);
			if (current == null)
				current = new ArrayList<>();

			java.util.List<WordDTO> words = businessFacade.getAllWords();
			String wordArabic = "";
			if (words != null) {
				for (WordDTO w : words) {
					if (w.getId() == wordId) {
						wordArabic = w.getArabicForm();
						break;
					}
				}
			}

			DefaultTableModel model = new DefaultTableModel(new Object[] { "#", "Word (Arabic)", "Gender", "Number",
					"Case", "Verb Form", "Tense", "Transitivity" }, 0) {
				@Override
				public boolean isCellEditable(int r, int c) {
					return false;
				}
			};

			int serial = 1;
			for (MetadataDTO m : current) {
				model.addRow(new Object[] { serial++, wordArabic, m.getGender(), m.getNumber(), m.getGrammaticalCase(),
						m.getVerbForm(), m.getTense(), m.getTransitivity() });
			}
			table.setModel(model);

		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, "Invalid ID.");
		}
	}

	private void updateSelected() {
		MetadataDTO m = getSelectedOrError();
		if (m == null)
			return;

		JTextField gender = new JTextField(m.getGender());
		JTextField number = new JTextField(m.getNumber());
		JTextField caseType = new JTextField(m.getGrammaticalCase());
		JTextField verbForm = new JTextField(m.getVerbForm());
		JTextField tense = new JTextField(m.getTense());
		JTextField trans = new JTextField(m.getTransitivity());

		Object[] fields = { "Gender:", gender, "Number:", number, "Case:", caseType, "Verb Form:", verbForm, "Tense:",
				tense, "Transitivity:", trans };

		int opt = JOptionPane.showConfirmDialog(this, fields, "Update Metadata", JOptionPane.OK_CANCEL_OPTION);
		if (opt != JOptionPane.OK_OPTION)
			return;

		m.setGender(gender.getText().trim());
		m.setNumber(number.getText().trim());
		m.setGrammaticalCase(caseType.getText().trim());
		m.setVerbForm(verbForm.getText().trim());
		m.setTense(tense.getText().trim());
		m.setTransitivity(trans.getText().trim());

		boolean ok = businessFacade.updateMetadata(m);
		JOptionPane.showMessageDialog(this, ok ? "Updated." : "Failed.");
		if (ok)
			listAll();
	}

	private void deleteSelected() {
		MetadataDTO m = getSelectedOrError();
		if (m == null)
			return;

		int res = JOptionPane.showConfirmDialog(this, "Delete metadata for this word?", "Confirm",
				JOptionPane.YES_NO_OPTION);
		if (res != JOptionPane.YES_OPTION)
			return;

		boolean ok = businessFacade.deleteMetadata(m.getWordId());
		JOptionPane.showMessageDialog(this, ok ? "Deleted." : "Failed.");
		if (ok)
			listAll();
	}
}