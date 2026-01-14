package com.dictionary.presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.dictionary.business.IBusinessFacade;

public class DictionaryConsoleUI extends JFrame {

	private final IBusinessFacade businessFacade;

	public DictionaryConsoleUI(IBusinessFacade businessFacade) {
		this.businessFacade = businessFacade;
		initUI();
	}

	private void initUI() {
		setTitle("Arabic Urdu Dictionary System");
		setSize(600, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		// ====== HEADER PANEL WITH TITLE + LOGOUT ======
		JPanel header = new JPanel(new BorderLayout());

		JLabel lblTitle = new JLabel("Arabic Urdu Dictionary System", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
		lblTitle.setForeground(new Color(0, 90, 0));

		JButton btnLogout = new JButton("Logout");
		btnLogout.addActionListener(e -> UiNavigation.logout(businessFacade, this));

		header.add(lblTitle, BorderLayout.CENTER);
		header.add(btnLogout, BorderLayout.EAST);

		add(header, BorderLayout.NORTH);
		JPanel center = new JPanel(new GridLayout(4, 2, 12, 12));
		JButton btnWords = new JButton("Manage Words");
		JButton btnRoots = new JButton("Manage Roots");
		JButton btnMetadata = new JButton("Manage Metadata");
		JButton btnPreps = new JButton("Manage Prepositions");
		JButton btnExamples = new JButton("Manage Examples");
		JButton btnSentence = new JButton("Sentence Analyzer");
		JButton btnGlossary = new JButton("Text Glossary");
		JButton btnExit = new JButton("Exit");

		center.add(btnWords);
		center.add(btnRoots);
		center.add(btnMetadata);
		center.add(btnPreps);
		center.add(btnExamples);
		center.add(btnSentence);
		center.add(btnGlossary);
		center.add(btnExit);

		add(center, BorderLayout.CENTER);

		btnWords.addActionListener(e -> {
			setVisible(false);
			new WordsFrame(businessFacade, this).setVisible(true);
		});

		btnRoots.addActionListener(e -> {
			setVisible(false);
			new RootsFrame(businessFacade, this).setVisible(true);
		});

		btnMetadata.addActionListener(e -> {
			setVisible(false);
			new MetadataFrame(businessFacade, this).setVisible(true);
		});

		btnPreps.addActionListener(e -> {
			setVisible(false);
			new PrepositionsFrame(businessFacade, this).setVisible(true);
		});

		btnExamples.addActionListener(e -> {
			setVisible(false);
			new ExamplesFrame(businessFacade, this).setVisible(true);
		});

		btnSentence.addActionListener(e -> {
			new SentenceAnalyzerFrame(businessFacade, this).setVisible(true);
		});

		btnGlossary.addActionListener(e -> {
			new GlossaryByRootFrame(businessFacade, this).setVisible(true);
		});

		btnExit.addActionListener(e -> System.exit(0));
	}
}