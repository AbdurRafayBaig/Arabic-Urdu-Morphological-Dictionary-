package com.dictionary.presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import com.dictionary.business.IBusinessFacade;
import com.dictionary.dto.PatternDTO;
import com.dictionary.dto.RootDTO;
import com.dictionary.dto.WordDTO;

public class WordsFrame extends JFrame {

	private final IBusinessFacade businessFacade;
	private final JFrame parent;

	private final JTable table = new JTable();
	private final DefaultTableModel model;
	private List<WordDTO> currentWords = new ArrayList<WordDTO>();

	public WordsFrame(IBusinessFacade businessFacade, JFrame parent) {
		this.businessFacade = businessFacade;
		this.parent = parent;

		model = new DefaultTableModel(
				new String[] { "#", "Arabic", "Base", "Urdu Meaning", "Part of Speech", "Root Letters" }, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table.setModel(model);

		initUI();
		attachPopupMenu();
		loadAllWords();
	}

	private void initUI() {
		setTitle("Word Management");
		setSize(950, 580);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(8, 8));

		JPanel header = new JPanel(new BorderLayout());
		JButton btnBack = new JButton("Back");
		btnBack.addActionListener(e -> {
			dispose();
			if (parent != null)
				parent.setVisible(true);
		});
		JLabel title = new JLabel("Word Management", SwingConstants.CENTER);
		title.setFont(new Font("Arial", Font.BOLD, 22));
		JButton btnLogout = new JButton("Logout");
		btnLogout.addActionListener(e -> UiNavigation.logout(businessFacade, this));
		header.add(btnBack, BorderLayout.WEST);
	    header.add(title, BorderLayout.CENTER);
	    header.add(btnLogout, BorderLayout.EAST);
		header.add(btnBack, BorderLayout.WEST);
		header.add(title, BorderLayout.CENTER);
		add(header, BorderLayout.NORTH);

		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 4));
		JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
		JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));

		JButton btnViewAll = new JButton("View All");
		JButton btnAdd = new JButton("Add");
		JButton btnUpdate = new JButton("Update Word");
		JButton btnDelete = new JButton("Delete Word");
		JButton btnGetById = new JButton("Get by ID");
		JButton btnListByRoot = new JButton("List by Root ID");

		JButton btnSearchExact = new JButton("Search (Exact/Substring)");
		JButton btnSearchRegex = new JButton("Search (Regex)");
		JButton btnSearchMeaning = new JButton("Reverse Search (Meaning)");

		JButton btnLemma = new JButton("Lemmatize");
		JButton btnSegment = new JButton("Segment Text");
		JButton btnBrowseByRoot = new JButton("Browse by Root");
		JButton btnBrowseByLemma = new JButton("Browse by Lemma");
		JButton btnBrowseByPattern = new JButton("Browse by Pattern");
		JButton btnGenerateFromPattern = new JButton("Generate from Root + Pattern");

		row1.add(btnViewAll);
		row1.add(btnAdd);
		row1.add(btnUpdate);
		row1.add(btnDelete);
		row1.add(btnGetById);
		row1.add(btnListByRoot);
		row1.add(btnSearchExact);

		row2.add(btnSearchRegex);
		row2.add(btnSearchMeaning);
		row2.add(btnLemma);
		row2.add(btnSegment);
		row2.add(btnBrowseByRoot);
		row2.add(btnBrowseByLemma);
		row2.add(btnBrowseByPattern);
		row2.add(btnGenerateFromPattern);

		bottom.add(row1);
		bottom.add(row2);

		add(bottom, BorderLayout.SOUTH);

		btnViewAll.addActionListener(e -> loadAllWords());
		btnAdd.addActionListener(e -> showAddDialog());
		btnUpdate.addActionListener(e -> updateSelectedWord());
		btnDelete.addActionListener(e -> deleteSelectedWord());
		btnGetById.addActionListener(e -> getByIdDialog());
		btnListByRoot.addActionListener(e -> listByRootDialog());
		btnSearchExact.addActionListener(e -> searchExactOrSubstringDialog());
		btnSearchRegex.addActionListener(e -> searchRegexDialog());
		btnSearchMeaning.addActionListener(e -> reverseSearchByMeaningDialog());
		btnLemma.addActionListener(e -> lemmatizeSelectedWord());
		btnSegment.addActionListener(e -> segmentSelectedWord());
		btnBrowseByRoot.addActionListener(e -> browseByRootDialog());
		btnBrowseByLemma.addActionListener(e -> browseByLemmaDialog());
		btnBrowseByPattern.addActionListener(e -> browseByPatternDialog());
		btnGenerateFromPattern.addActionListener(e -> generateFromPatternDialog());
	}

	private void attachPopupMenu() {
		final JPopupMenu popup = new JPopupMenu();

		JMenuItem miViewAll = new JMenuItem("View All Words");
		JMenuItem miAdd = new JMenuItem("Add Word");
		JMenuItem miUpdate = new JMenuItem("Update Word");
		JMenuItem miDelete = new JMenuItem("Delete Word");
		JMenuItem miSuggestRoot = new JMenuItem("Suggest / Attach Root");
		JMenuItem miLemma = new JMenuItem("Lemmatize");
		JMenuItem miSegment = new JMenuItem("Segment");
		JMenuItem miBrowseByRoot = new JMenuItem("Browse by Root");
		JMenuItem miBrowseByLemma = new JMenuItem("Browse by Lemma");
		JMenuItem miBrowseByPattern = new JMenuItem("Browse by Pattern");
		JMenuItem miGenerateFromPattern = new JMenuItem("Generate from Root + Pattern");

		popup.add(miViewAll);
		popup.add(miAdd);
		popup.add(miUpdate);
		popup.add(miDelete);
		popup.addSeparator();
		popup.add(miSuggestRoot);
		popup.add(miLemma);
		popup.add(miSegment);
		popup.add(miBrowseByRoot);
		popup.add(miBrowseByLemma);
		popup.add(miBrowseByPattern);
		popup.add(miGenerateFromPattern);

		miViewAll.addActionListener(e -> loadAllWords());
		miAdd.addActionListener(e -> showAddDialog());
		miUpdate.addActionListener(e -> updateSelectedWord());
		miDelete.addActionListener(e -> deleteSelectedWord());
		miSuggestRoot.addActionListener(e -> suggestRootForSelectedWord());
		miLemma.addActionListener(e -> lemmatizeSelectedWord());
		miSegment.addActionListener(e -> segmentSelectedWord());
		miBrowseByRoot.addActionListener(e -> browseByRootDialog());
		miBrowseByLemma.addActionListener(e -> browseByLemmaDialog());
		miBrowseByPattern.addActionListener(e -> browseByPatternDialog());
		miGenerateFromPattern.addActionListener(e -> generateFromPatternDialog());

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

	private void refreshTable(List<WordDTO> words) {
		currentWords = (words == null) ? new ArrayList<WordDTO>() : words;
		model.setRowCount(0);

		for (int i = 0; i < currentWords.size(); i++) {
			WordDTO w = currentWords.get(i);
			String rootLetters = resolveRootLetters(w.getRootId());
			model.addRow(new Object[] { Integer.valueOf(i + 1), w.getArabicForm(), w.getBaseForm(), w.getUrduMeaning(),
					w.getPartOfSpeech(), rootLetters });
		}
	}

	private String resolveRootLetters(int rootId) {
		if (rootId <= 0)
			return "";
		try {
			RootDTO r = businessFacade.getRootById(rootId);
			return (r != null && r.getRootLetters() != null) ? r.getRootLetters() : "";
		} catch (Exception ex) {
			return "";
		}
	}

	private WordDTO getSelectedWord() {
		int viewRow = table.getSelectedRow();
		if (viewRow < 0 || viewRow >= currentWords.size()) {
			JOptionPane.showMessageDialog(this, "First select a row ");
			return null;
		}
		int modelRow = table.convertRowIndexToModel(viewRow);
		if (modelRow < 0 || modelRow >= currentWords.size()) {
			return null;
		}
		return currentWords.get(modelRow);
	}

	private void loadAllWords() {
		List<WordDTO> list = businessFacade.getAllWords();
		refreshTable(list);
	}

	private void getByIdDialog() {
		String s = JOptionPane.showInputDialog(this, "Enter Word ID:");
		if (s == null)
			return;
		try {
			int id = Integer.parseInt(s.trim());
			WordDTO w = businessFacade.getWordById(id);
			if (w == null) {
				JOptionPane.showMessageDialog(this, "Word not found.");
			} else {
				List<WordDTO> single = new ArrayList<WordDTO>();
				single.add(w);
				refreshTable(single);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Invalid ID.");
		}
	}

	private void listByRootDialog() {
		String s = JOptionPane.showInputDialog(this, "Enter Root ID:");
		if (s == null)
			return;
		try {
			int rootId = Integer.parseInt(s.trim());
			List<WordDTO> list = businessFacade.getWordsByRootId(rootId);
			refreshTable(list);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Invalid Root ID.");
		}
	}

	private void browseByRootDialog() {
		String s = JOptionPane.showInputDialog(this, "Enter root letters (e.g., ع ل م):");
		if (s == null || s.trim().isEmpty()) {
			return;
		}
		String root = s.trim();
		List<WordDTO> list = businessFacade.browseByRoot(root);
		if (list == null || list.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No words found for root: " + root);
		}
		refreshTable(list);
	}

	private void browseByLemmaDialog() {
		String s = JOptionPane.showInputDialog(this, "Enter lemma / base form (e.g., علم):");
		if (s == null || s.trim().isEmpty()) {
			return;
		}
		String lemma = s.trim();
		List<WordDTO> list = businessFacade.browseByLemma(lemma);
		if (list == null || list.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No words found for lemma: " + lemma);
		}
		refreshTable(list);
	}

	private void browseByPatternDialog() {
		String s = JOptionPane.showInputDialog(this, "Enter pattern (وزن), e.g. مفعول:");
		if (s == null || s.trim().isEmpty()) {
			return;
		}
		String pattern = s.trim();
		List<WordDTO> list = businessFacade.browseByPattern(pattern);
		if (list == null || list.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No words found for pattern: " + pattern);
		}
		refreshTable(list);
	}

	private void showAddDialog() {
		final JDialog dialog = new JDialog(this, "Add Word", true);
		dialog.setSize(450, 320);
		dialog.setLocationRelativeTo(this);
		dialog.setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));

		final JTextField txtArabic = new JTextField();
		final JTextField txtBase = new JTextField();
		final JTextField txtUrdu = new JTextField();
		final JTextField txtPOS = new JTextField();
		final JTextField txtRootLetters = new JTextField();

		form.add(new JLabel("Arabic Form:"));
		form.add(txtArabic);
		form.add(new JLabel("Base Form:"));
		form.add(txtBase);
		form.add(new JLabel("Urdu Meaning:"));
		form.add(txtUrdu);
		form.add(new JLabel("Part of Speech:"));
		form.add(txtPOS);
		form.add(new JLabel("Root Letters:"));
		form.add(txtRootLetters);

		dialog.add(form, BorderLayout.CENTER);

		JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
		JButton btnSuggestRoot = new JButton("Suggest Root");
		JButton btnAdd = new JButton("Add");
		JButton btnCancel = new JButton("Cancel");

		buttonsPanel.add(btnSuggestRoot);
		buttonsPanel.add(btnAdd);
		buttonsPanel.add(btnCancel);
		dialog.add(buttonsPanel, BorderLayout.SOUTH);

		btnSuggestRoot.addActionListener(e -> {
			String arabic = txtArabic.getText().trim();
			if (arabic.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Arabic Form pehle likho.");
				return;
			}
			List<String> suggestions = businessFacade.suggestRoots(arabic);
			if (suggestions == null || suggestions.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "No root suggestions found.");
				return;
			}
			JComboBox<String> combo = new JComboBox<String>(suggestions.toArray(new String[0]));
			int opt = JOptionPane.showConfirmDialog(dialog, combo, "Select suggested root:",
					JOptionPane.OK_CANCEL_OPTION);
			if (opt == JOptionPane.OK_OPTION && combo.getSelectedItem() != null) {
				txtRootLetters.setText(combo.getSelectedItem().toString());
			}
		});

		btnAdd.addActionListener(e -> {
			try {
				WordDTO w = new WordDTO();
				String ar = txtArabic.getText().trim();
				String base = txtBase.getText().trim();
				String ur = txtUrdu.getText().trim();
				String pos = txtPOS.getText().trim();
				String rootLetters = txtRootLetters.getText().trim();

				if (ar.isEmpty() || ur.isEmpty()) {
					JOptionPane.showMessageDialog(dialog, "Arabic and Urdu meaning required ");
					return;
				}

				w.setArabicForm(ar);
				w.setBaseForm(base.isEmpty() ? ar : base);
				w.setUrduMeaning(ur);
				w.setPartOfSpeech(pos);

				int rootId = 0;
				if (!rootLetters.isEmpty()) {
					rootId = findOrCreateRootId(rootLetters);
				}
				w.setRootId(rootId);

				boolean ok = businessFacade.addWord(w);
				JOptionPane.showMessageDialog(dialog, ok ? "Word added." : "Failed to add word.");
				if (ok) {
					loadAllWords();
					dialog.dispose();
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
			}
		});

		btnCancel.addActionListener(e -> dialog.dispose());

		dialog.setVisible(true);
	}

	private void updateSelectedWord() {
		final WordDTO w = getSelectedWord();
		if (w == null)
			return;

		final JDialog dialog = new JDialog(this, "Update Word", true);
		dialog.setSize(450, 250);
		dialog.setLocationRelativeTo(this);
		dialog.setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));

		form.add(new JLabel("Arabic Form:"));
		form.add(new JLabel(w.getArabicForm()));

		final JTextField txtUrdu = new JTextField(w.getUrduMeaning());
		final JTextField txtPOS = new JTextField(w.getPartOfSpeech());

		form.add(new JLabel("Urdu Meaning:"));
		form.add(txtUrdu);
		form.add(new JLabel("Part of Speech:"));
		form.add(txtPOS);

		dialog.add(form, BorderLayout.CENTER);

		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
		JButton btnUpdate = new JButton("Update");
		JButton btnCancel = new JButton("Cancel");
		bottom.add(btnUpdate);
		bottom.add(btnCancel);
		dialog.add(bottom, BorderLayout.SOUTH);

		btnUpdate.addActionListener(e -> {
			String ur = txtUrdu.getText().trim();
			String pos = txtPOS.getText().trim();
			if (ur.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Urdu meaning it's not empty.");
				return;
			}
			w.setUrduMeaning(ur);
			w.setPartOfSpeech(pos);

			boolean ok = businessFacade.updateWord(w);
			JOptionPane.showMessageDialog(dialog, ok ? "Word updated." : "Failed to update word.");
			if (ok) {
				loadAllWords();
				dialog.dispose();
			}
		});

		btnCancel.addActionListener(e -> dialog.dispose());

		dialog.setVisible(true);
	}

	private void deleteSelectedWord() {
		WordDTO w = getSelectedWord();
		if (w == null)
			return;

		int res = JOptionPane.showConfirmDialog(this, "Delete word: " + w.getArabicForm() + " ?", "Confirm Delete",
				JOptionPane.YES_NO_OPTION);
		if (res != JOptionPane.YES_OPTION)
			return;

		boolean ok = businessFacade.deleteWord(w.getId());
		JOptionPane.showMessageDialog(this, ok ? "Word deleted." : "Failed to delete word.");
		if (ok) {
			loadAllWords();
		}
	}

	private void suggestRootForSelectedWord() {
		WordDTO w = getSelectedWord();
		if (w == null)
			return;

		String arabic = w.getArabicForm();
		List<String> suggestions = businessFacade.suggestRoots(arabic);
		if (suggestions == null || suggestions.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No root suggestions found.");
			return;
		}

		JComboBox<String> combo = new JComboBox<String>(suggestions.toArray(new String[0]));
		int opt = JOptionPane.showConfirmDialog(this, combo, "Select suggested root for \"" + arabic + "\"",
				JOptionPane.OK_CANCEL_OPTION);
		if (opt != JOptionPane.OK_OPTION || combo.getSelectedItem() == null) {
			return;
		}

		String rootLetters = combo.getSelectedItem().toString();
		int rootId = findOrCreateRootId(rootLetters);
		if (rootId <= 0) {
			JOptionPane.showMessageDialog(this, "Could not attach root.");
			return;
		}

		w.setRootId(rootId);
		boolean ok = businessFacade.updateWord(w);
		JOptionPane.showMessageDialog(this, ok ? "Root attached to word." : "Failed to update word.");
		if (ok) {
			loadAllWords();
		}
	}

	private void lemmatizeSelectedWord() {
		WordDTO w = getSelectedWord();
		if (w == null)
			return;

		String arabic = w.getArabicForm();
		try {
			String lemma = businessFacade.lemmatizeWord(arabic);
			JOptionPane.showMessageDialog(this, "Arabic: " + arabic + "\nLemma: " + lemma, "Lemmatization Result",
					JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error in lemmatization: " + ex.getMessage());
		}
	}

	private void segmentSelectedWord() {
		WordDTO w = getSelectedWord();
		if (w == null)
			return;

		String arabic = w.getArabicForm();
		try {
			List<String> segments = businessFacade.segmentArabicText(arabic);
			if (segments == null || segments.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No segments returned.");
				return;
			}
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < segments.size(); i++) {
				if (i > 0)
					sb.append(" + ");
				sb.append(segments.get(i));
			}
			JOptionPane.showMessageDialog(this, "Arabic: " + arabic + "\nSegments: " + sb.toString(),
					"Segmentation Result", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error in segmentation: " + ex.getMessage());
		}
	}

	private void searchExactOrSubstringDialog() {
		String q = JOptionPane.showInputDialog(this, "Enter Arabic word:");
		if (q == null || q.trim().isEmpty())
			return;

		boolean exact = false;
		boolean prefix = false;
		boolean suffix = false;

		List<WordDTO> list = businessFacade.searchExactOrSubstring(q.trim(), exact, prefix, suffix);

		refreshTable(list);
	}

	private void searchRegexDialog() {
		String pattern = JOptionPane.showInputDialog(this, "Enter regex pattern:");
		if (pattern == null || pattern.trim().isEmpty())
			return;
		List<WordDTO> list = businessFacade.searchRegex(pattern.trim());
		refreshTable(list);
	}

	private void reverseSearchByMeaningDialog() {
		String meaning = JOptionPane.showInputDialog(this, "Enter meaning (Urdu / English):");
		if (meaning == null || meaning.trim().isEmpty())
			return;

		List<WordDTO> list = businessFacade.reverseSearchByMeaning(meaning.trim());

		refreshTable(list);
	}

	private int findOrCreateRootId(String rootLetters) {
		rootLetters = rootLetters.trim();
		if (rootLetters.isEmpty())
			return 0;

		try {
			List<RootDTO> roots = businessFacade.getAllRoots();
			for (int i = 0; i < roots.size(); i++) {
				RootDTO r = roots.get(i);
				if (rootLetters.equals(r.getRootLetters())) {
					return r.getId();
				}
			}
			RootDTO newRoot = new RootDTO(0, rootLetters);
			boolean ok = businessFacade.addRoot(newRoot);
			if (!ok)
				return 0;

			roots = businessFacade.getAllRoots();
			for (int i = 0; i < roots.size(); i++) {
				RootDTO r = roots.get(i);
				if (rootLetters.equals(r.getRootLetters())) {
					return r.getId();
				}
			}
		} catch (Exception ex) {
		}
		return 0;
	}

	private void generateFromPatternDialog() {
		List<PatternDTO> patterns = businessFacade.getAllPatternsWithId();
		if (patterns == null || patterns.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No patterns found in database.");
			return;
		}

		final JDialog dialog = new JDialog(this, "Generate Word from Root + Pattern", true);
		dialog.setSize(500, 320);
		dialog.setLocationRelativeTo(this);
		dialog.setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));

		final JTextField txtRootLetters = new JTextField();
		WordDTO selected = null;
		try {
			selected = getSelectedWord();
		} catch (Exception ignore) {
		}
		if (selected != null && selected.getRootId() > 0) {
			String root = resolveRootLetters(selected.getRootId());
			if (root != null)
				txtRootLetters.setText(root);
		}

		final JComboBox<PatternDTO> comboPattern = new JComboBox<PatternDTO>(patterns.toArray(new PatternDTO[0]));

		final JTextField txtArabicGenerated = new JTextField();
		txtArabicGenerated.setEditable(false);

		final JTextField txtUrduMeaning = new JTextField();
		final JTextField txtPOS = new JTextField();

		form.add(new JLabel("Root Letters:"));
		form.add(txtRootLetters);
		form.add(new JLabel("Pattern:"));
		form.add(comboPattern);
		form.add(new JLabel("Generated Arabic:"));
		form.add(txtArabicGenerated);
		form.add(new JLabel("Urdu Meaning:"));
		form.add(txtUrduMeaning);
		form.add(new JLabel("Part of Speech:"));
		form.add(txtPOS);

		dialog.add(form, BorderLayout.CENTER);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
		JButton btnGenerate = new JButton("Generate");
		JButton btnAdd = new JButton("Add to Dictionary");
		JButton btnCancel = new JButton("Cancel");

		btnAdd.setEnabled(false);

		buttons.add(btnGenerate);
		buttons.add(btnAdd);
		buttons.add(btnCancel);

		dialog.add(buttons, BorderLayout.SOUTH);

		btnGenerate.addActionListener(e -> {
			String rootLetters = txtRootLetters.getText().trim();
			if (rootLetters.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Enter root letters first.");
				return;
			}
			PatternDTO p = (PatternDTO) comboPattern.getSelectedItem();
			if (p == null || p.getTemplate() == null || p.getTemplate().trim().isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Select a pattern.");
				return;
			}
			List<String> gen = businessFacade.generateWordsFromRootAndPattern(rootLetters, p.getTemplate());
			if (gen == null || gen.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "No word generated for this root + pattern.");
				txtArabicGenerated.setText("");
				btnAdd.setEnabled(false);
				return;
			}
			String generated = gen.get(0);
			txtArabicGenerated.setText(generated);

			boolean exists = businessFacade.isWordExists(generated);
			if (exists) {
				JOptionPane.showMessageDialog(dialog, "This word already exists in the dictionary.");
				btnAdd.setEnabled(false);
			} else {
				JOptionPane.showMessageDialog(dialog, "Word does not exist. You can add it.");
				btnAdd.setEnabled(true);
			}
		});

		btnAdd.addActionListener(e -> {
			String generated = txtArabicGenerated.getText().trim();
			String urdu = txtUrduMeaning.getText().trim();
			String pos = txtPOS.getText().trim();
			String rootLetters = txtRootLetters.getText().trim();

			if (generated.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "First generate a word.");
				return;
			}
			if (urdu.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "Urdu meaning is required.");
				return;
			}

			PatternDTO p = (PatternDTO) comboPattern.getSelectedItem();
			if (p == null || p.getId() <= 0) {
				JOptionPane.showMessageDialog(dialog, "Invalid pattern.");
				return;
			}

			int rootId = 0;
			if (!rootLetters.isEmpty()) {
				rootId = findOrCreateRootId(rootLetters);
			}

			WordDTO w = new WordDTO();
			w.setArabicForm(generated);
			w.setBaseForm(generated);
			w.setUrduMeaning(urdu);
			w.setPartOfSpeech(pos);
			w.setRootId(rootId);

			boolean ok = businessFacade.addWordWithPattern(w, p.getId());
			JOptionPane.showMessageDialog(dialog, ok ? "Word added to dictionary." : "Failed to add word.");
			if (ok) {
				loadAllWords();
				dialog.dispose();
			}
		});

		btnCancel.addActionListener(e -> dialog.dispose());

		dialog.setVisible(true);
	}
}