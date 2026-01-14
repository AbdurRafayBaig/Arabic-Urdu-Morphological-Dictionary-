package com.dictionary.presentation;

import com.dictionary.business.IBusinessFacade;
import com.dictionary.dto.RootDTO;
import com.dictionary.dto.WordDTO;

import javax.swing.*;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class SentenceAnalyzerFrame extends JFrame {

	private final IBusinessFacade businessFacade;
	private final JFrame parent;

	private JTextPane sentencePane;
	private JButton analyzeButton;
	private JButton addMissingButton;
	private JLabel legendLabel;

	private Style normalStyle;
	private Style presentStyle;
	private Style missingStyle;

	private final List<String> tokens = new ArrayList<String>();
	private final List<String> lemmas = new ArrayList<String>();
	private final List<Boolean> presentFlags = new ArrayList<Boolean>();
	private final List<String> missingLemmas = new ArrayList<String>();

	public SentenceAnalyzerFrame(IBusinessFacade businessFacade, JFrame parent) {
		this.businessFacade = businessFacade;
		this.parent = parent;
		initFrame();
	}

	private void initFrame() {
		setTitle("Sentence Analyzer");
		setSize(900, 500);
		setLocationRelativeTo(parent);
		setLayout(new BorderLayout(8, 8));
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JLabel header = new JLabel("Sentence → Lemmas → Dictionary Status", SwingConstants.CENTER);
		header.setFont(header.getFont().deriveFont(18f));
		add(header, BorderLayout.NORTH);

		JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
		sentencePane = new JTextPane();
		sentencePane.setFont(sentencePane.getFont().deriveFont(16f));
		JScrollPane scroll = new JScrollPane(sentencePane);
		scroll.setBorder(BorderFactory.createTitledBorder("Paste Arabic Sentence"));
		centerPanel.add(scroll, BorderLayout.CENTER);
		add(centerPanel, BorderLayout.CENTER);

		StyledDocument doc = sentencePane.getStyledDocument();
		normalStyle = doc.addStyle("normal", null);
		StyleConstants.setForeground(normalStyle, Color.BLACK);

		presentStyle = doc.addStyle("present", null);
		StyleConstants.setForeground(presentStyle, new Color(0, 130, 0));

		missingStyle = doc.addStyle("missing", null);
		StyleConstants.setForeground(missingStyle, Color.RED);

		analyzeButton = new JButton("Analyze Sentence");
		addMissingButton = new JButton("Add Missing Words");
		addMissingButton.setEnabled(false);

		JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttonsRow.add(analyzeButton);
		buttonsRow.add(addMissingButton);

		legendLabel = new JLabel("Green = available in dictionary,   Red = missing word");
		JPanel legendRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
		legendRow.add(legendLabel);

		JPanel southPanel = new JPanel(new GridLayout(2, 1));
		southPanel.add(buttonsRow);
		southPanel.add(legendRow);
		add(southPanel, BorderLayout.SOUTH);

		analyzeButton.addActionListener(e -> analyzeAndCheck());
		addMissingButton.addActionListener(e -> addMissingWords());
	}

	private void analyzeAndCheck() {
		String sentence = sentencePane.getText();
		if (sentence == null || sentence.trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Enter an Arabic sentence first.");
			return;
		}

		try {
			tokens.clear();
			lemmas.clear();
			presentFlags.clear();
			missingLemmas.clear();
			addMissingButton.setEnabled(false);

			List<String> extracted = businessFacade.extractWordsFromSentence(sentence);
			if (extracted == null || extracted.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No Arabic tokens were detected in the sentence.");
				return;
			}

			List<String> lemmaList = businessFacade.lemmatizeWords(extracted);
			if (lemmaList == null || lemmaList.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No lemmas were produced for this sentence.");
				return;
			}

			int limit = Math.min(extracted.size(), lemmaList.size());
			for (int i = 0; i < limit; i++) {
				String token = extracted.get(i);
				String lemma = lemmaList.get(i);
				if (token == null || lemma == null) {
					continue;
				}
				String t = token.trim();
				String l = lemma.trim();
				if (t.isEmpty() || l.isEmpty()) {
					continue;
				}
				tokens.add(t);
				lemmas.add(l);
			}

			if (tokens.isEmpty()) {
				JOptionPane.showMessageDialog(this, "No usable tokens after processing.");
				return;
			}

			for (int i = 0; i < lemmas.size(); i++) {
				String lemma = lemmas.get(i);
				boolean present = businessFacade.isLemmaPresent(lemma);
				presentFlags.add(Boolean.valueOf(present));
				if (!present && !missingLemmas.contains(lemma)) {
					missingLemmas.add(lemma);
				}
			}

			renderSentence(presentFlags);

			if (missingLemmas.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Every lemma is already available in the dictionary.");
				addMissingButton.setEnabled(false);
			} else {
				addMissingButton.setEnabled(true);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error during analysis: " + ex.getMessage());
		}
	}

	private void addMissingWords() {
		if (missingLemmas.isEmpty()) {
			JOptionPane.showMessageDialog(this, "There are no missing lemmas to add.");
			addMissingButton.setEnabled(false);
			return;
		}

		List<String> toHandle = new ArrayList<String>(missingLemmas);
		for (int i = 0; i < toHandle.size(); i++) {
			String lemma = toHandle.get(i);
			if (lemma == null || lemma.trim().isEmpty()) {
				continue;
			}
			boolean added = showAddWordDialog(lemma);
			if (added) {
				missingLemmas.remove(lemma);
				for (int j = 0; j < lemmas.size(); j++) {
					if (lemma.equals(lemmas.get(j))) {
						presentFlags.set(j, Boolean.TRUE);
					}
				}
				renderSentence(presentFlags);
			} else {
				break;
			}
		}

		if (missingLemmas.isEmpty()) {
			JOptionPane.showMessageDialog(this, "All missing lemmas have been added to the dictionary.");
			addMissingButton.setEnabled(false);
		}
	}

	private void renderSentence(List<Boolean> flags) {
		try {
			StyledDocument doc = sentencePane.getStyledDocument();
			doc.remove(0, doc.getLength());

			for (int i = 0; i < tokens.size(); i++) {
				String token = tokens.get(i);
				Style style = normalStyle;
				if (flags != null && i < flags.size()) {
					boolean present = flags.get(i).booleanValue();
					style = present ? presentStyle : missingStyle;
				}
				doc.insertString(doc.getLength(), token, style);
				if (i < tokens.size() - 1) {
					doc.insertString(doc.getLength(), " ", normalStyle);
				}
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error while rendering sentence: " + ex.getMessage());
		}
	}

	private boolean showAddWordDialog(String lemma) {
		JDialog dialog = new JDialog(this, "Add Word for Lemma: " + lemma, true);
		dialog.setSize(480, 340);
		dialog.setLocationRelativeTo(this);
		dialog.setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));

		JTextField arabicField = new JTextField(lemma);
		JTextField baseField = new JTextField(lemma);
		JTextField urduField = new JTextField();
		JTextField posField = new JTextField();
		JTextField rootField = new JTextField();
		JButton suggestButton = new JButton("Suggest Root");

		form.add(new JLabel("Arabic Form:"));
		form.add(arabicField);
		form.add(new JLabel("Base Form (Lemma):"));
		form.add(baseField);
		form.add(new JLabel("Urdu Meaning:"));
		form.add(urduField);
		form.add(new JLabel("Part of Speech:"));
		form.add(posField);
		form.add(new JLabel("Root Letters:"));
		form.add(rootField);
		form.add(new JLabel());
		form.add(suggestButton);

		dialog.add(form, BorderLayout.CENTER);

		JButton saveButton = new JButton("Save");
		JButton cancelButton = new JButton("Cancel");

		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		bottom.add(cancelButton);
		bottom.add(saveButton);
		dialog.add(bottom, BorderLayout.SOUTH);

		final boolean[] result = new boolean[] { false };

		cancelButton.addActionListener(e -> dialog.dispose());

		// ==== SUGGEST ROOT (matches this WordBO) ====
		suggestButton.addActionListener(e -> {
			try {
				String base = baseField.getText().trim();
				String arabic = arabicField.getText().trim();
				String input = !base.isEmpty() ? base : arabic;

				if (input.isEmpty()) {
					JOptionPane.showMessageDialog(dialog, "Enter Arabic or base form first.");
					return;
				}
				if (!isArabicScript(input)) {
					JOptionPane.showMessageDialog(dialog, "Root suggestion expects Arabic text.");
					return;
				}

				// THIS IS THE CORRECT CALL FOR THIS PROJECT
				List<String> suggestions = businessFacade.suggestRoots(input);
				if (suggestions == null || suggestions.isEmpty()) {
					JOptionPane.showMessageDialog(dialog, "No root suggestions found.");
					return;
				}

				String[] options = suggestions.toArray(new String[0]);

				String selected = (String) JOptionPane.showInputDialog(dialog, "Select a suggested root:",
						"Root Suggestions", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

				if (selected != null && !selected.trim().isEmpty()) {
					rootField.setText(selected.trim());
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(dialog, "Error while suggesting root: " + ex.getMessage());
			}
		});
		// ============================================

		saveButton.addActionListener(e -> {
			String arabic = arabicField.getText().trim();
			String base = baseField.getText().trim();
			String urdu = urduField.getText().trim();
			String pos = posField.getText().trim();
			String rootLetters = rootField.getText().trim();

			if (arabic.isEmpty() || base.isEmpty() || urdu.isEmpty() || pos.isEmpty() || rootLetters.isEmpty()) {
				JOptionPane.showMessageDialog(dialog, "All fields are required.");
				return;
			}

			if (!isArabicScript(arabic) || !isArabicScript(base) || !isArabicScript(rootLetters)) {
				JOptionPane.showMessageDialog(dialog, "Arabic, base form and root letters must be Arabic script.");
				return;
			}

			if (!isUrduScript(urdu)) {
				JOptionPane.showMessageDialog(dialog, "Urdu meaning must use Urdu script.");
				return;
			}

			if (!isLatinText(pos)) {
				JOptionPane.showMessageDialog(dialog, "Part of speech must be written in English.");
				return;
			}

			int rootId = findRootId(rootLetters);
			if (rootId <= 0) {
				JOptionPane.showMessageDialog(dialog, "Root not found. Add the root first in Root Management.");
				return;
			}

			try {
				WordDTO dto = new WordDTO(0, arabic, base, urdu, pos, rootId);
				boolean ok = businessFacade.addWord(dto);
				if (!ok) {
					JOptionPane.showMessageDialog(dialog, "Unable to add word. Please check your data.");
					return;
				}
				result[0] = true;
				dialog.dispose();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(dialog, "Error while adding word: " + ex.getMessage());
			}
		});

		dialog.setVisible(true);
		return result[0];
	}

	private int findRootId(String letters) {
		try {
			List<RootDTO> roots = businessFacade.getAllRoots();
			if (roots == null || roots.isEmpty()) {
				return 0;
			}
			for (int i = 0; i < roots.size(); i++) {
				RootDTO r = roots.get(i);
				if (r.getRootLetters() != null && r.getRootLetters().equals(letters)) {
					return r.getId();
				}
			}
		} catch (Exception ex) {
			return 0;
		}
		return 0;
	}

	private boolean isArabicScript(String text) {
		if (text == null) {
			return false;
		}
		String t = text.trim();
		if (t.isEmpty()) {
			return false;
		}
		return t.matches("^[\\u0600-\\u06FF\\s]+$");
	}

	private boolean isUrduScript(String text) {
		return isArabicScript(text);
	}

	private boolean isLatinText(String text) {
		if (text == null) {
			return false;
		}
		String t = text.trim();
		if (t.isEmpty()) {
			return false;
		}
		return t.matches("^[a-zA-Z\\s]+$");
	}
}