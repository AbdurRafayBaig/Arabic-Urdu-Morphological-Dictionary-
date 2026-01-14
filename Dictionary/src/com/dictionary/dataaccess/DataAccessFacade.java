// com/dictionary/dataaccess/DataAccessFacade.java
package com.dictionary.dataaccess;

import java.util.List;

import com.dictionary.dto.ExampleDTO;
import com.dictionary.dto.LoginProfileDTO;
import com.dictionary.dto.MetadataDTO;
import com.dictionary.dto.PrepositionMappingDTO;
import com.dictionary.dto.RootDTO;
import com.dictionary.dto.WordDTO;

public class DataAccessFacade implements IDataAccessFacade {

	private final IWordDAO wordDAO;
	private final IRootDAO rootDAO;
	private final IMetadataDAO metadataDAO;
	private final IExampleDAO exampleDAO;
	private final IPrepositionMappingDAO mappingDAO;
	private final ILoginProfileDAO loginProfileDAO;

	// Default constructor
	public DataAccessFacade() {
		this.wordDAO = new WordDAO();
		this.rootDAO = new RootDAO();
		this.metadataDAO = new MetadataDAO();
		this.exampleDAO = new ExampleDAO();
		this.mappingDAO = new PrepositionMappingDAO();
		this.loginProfileDAO = new LoginProfileDAO();
	}

	// Parameterized constructor (optional)
	public DataAccessFacade(IWordDAO wordDAO, IRootDAO rootDAO, IMetadataDAO metadataDAO, IExampleDAO exampleDAO,
			IPrepositionMappingDAO mappingDAO, ILoginProfileDAO loginProfileDAO) {
		this.wordDAO = new WordDAO();
		this.rootDAO = new RootDAO();
		this.metadataDAO = new MetadataDAO();
		this.exampleDAO = new ExampleDAO();
		this.mappingDAO = new PrepositionMappingDAO();
		this.loginProfileDAO = new LoginProfileDAO();
	}

	// ---- Words ----
	@Override
	public boolean addWord(WordDTO word) {
		return wordDAO.addWord(word);
	}

	@Override
	public List<WordDTO> getAllWords() {
		return wordDAO.getAllWords();
	}

	@Override
	public WordDTO getWordById(int id) {
		return wordDAO.getWordById(id);
	}

	@Override
	public List<WordDTO> searchWord(String keyword) {
		return wordDAO.searchWord(keyword);
	}

	@Override
	public List<WordDTO> getWordsByRootId(int rootId) {
		return wordDAO.getWordsByRootId(rootId);
	}

	@Override
	public List<WordDTO> searchByUrdu(String keyword) {
		return wordDAO.searchByUrdu(keyword);
	}

	@Override
	public boolean updateWord(WordDTO word) {
		return wordDAO.updateWord(word);
	}

	@Override
	public boolean deleteWord(int id) {
		return wordDAO.deleteWord(id);
	}

	@Override
	public java.util.List<WordDTO> searchExactOrSubstring(String query, boolean exact, boolean prefix, boolean suffix) {
		return wordDAO.searchExactOrSubstring(query, exact, prefix, suffix);
	}

	@Override
	public java.util.List<WordDTO> searchRegex(String pattern) {
		return wordDAO.searchRegex(pattern);
	}

	@Override
	public java.util.List<WordDTO> reverseSearchByMeaning(String urduMeaning) {
		return wordDAO.reverseSearchByMeaning(urduMeaning);
	}

	@Override
	public java.util.List<WordDTO> getWordsByRootLetters(String rootLetters) {
		return wordDAO.getWordsByRootLetters(rootLetters);
	}

	@Override
	public java.util.List<WordDTO> getWordsByLemma(String lemma) {
		return wordDAO.getWordsByLemma(lemma);
	}

	@Override
	public java.util.List<String> getAllDistinctPatterns() {
		return wordDAO.getAllDistinctPatterns();
	}

	@Override
	public java.util.List<WordDTO> getWordsByPattern(String patternLabel) {
		return wordDAO.getWordsByPattern(patternLabel);
	}

	@Override
	public java.util.List<com.dictionary.dto.PatternDTO> getAllPatternsWithId() {
		return wordDAO.getAllPatternsWithId();
	}

	@Override
	public java.util.List<String> generateWordsFromRootAndPattern(String rootLetters, String patternTemplate) {
		return wordDAO.generateWordsFromRootAndPattern(rootLetters, patternTemplate);
	}

	@Override
	public boolean isWordExists(String arabicForm) {
		return wordDAO.isWordExists(arabicForm);
	}

	@Override
	public boolean addWordWithPattern(WordDTO word, int patternId) {
		return wordDAO.addWordWithPattern(word, patternId);
	}

	// ---- Roots ----
	@Override
	public boolean addRoot(RootDTO root) {
		return rootDAO.addRoot(root);
	}

	@Override
	public RootDTO getRootById(int id) {
		return rootDAO.getRootById(id);
	}

	@Override
	public java.util.List<RootDTO> getAllRoots() {
		return rootDAO.getAllRoots();
	}

	@Override
	public boolean updateRoot(RootDTO root) {
		return rootDAO.updateRoot(root);
	}

	@Override
	public boolean deleteRoot(int id) {
		return rootDAO.deleteRoot(id);
	}

	// ---- Metadata ----
	@Override
	public boolean addMetadata(MetadataDTO metadata) {
		return metadataDAO.addMetadata(metadata);
	}

	@Override
	public java.util.List<MetadataDTO> getMetadataByWordId(int wordId) {
		return metadataDAO.getMetadataByWordId(wordId);
	}

	@Override
	public java.util.List<MetadataDTO> getAllMetadata() {
		return metadataDAO.getAllMetadata();
	}

	@Override
	public boolean updateMetadata(MetadataDTO metadata) {
		return metadataDAO.updateMetadata(metadata);
	}

	@Override
	public boolean deleteMetadata(int wordId) {
		return metadataDAO.deleteMetadata(wordId);
	}

	// ---- Examples ----
	@Override
	public boolean addExample(ExampleDTO example) {
		return exampleDAO.addExample(example);
	}

	@Override
	public java.util.List<ExampleDTO> getExamplesByWordId(int wordId) {
		return exampleDAO.getExamplesByWordId(wordId);
	}

	@Override
	public boolean updateExample(ExampleDTO example) {
		return exampleDAO.updateExample(example);
	}

	@Override
	public boolean deleteExample(int id) {
		return exampleDAO.deleteExample(id);
	}

	// ---- Preposition Mapping ----
	@Override
	public boolean addMapping(PrepositionMappingDTO mapping) {
		return mappingDAO.addMapping(mapping);
	}

	@Override
	public java.util.List<PrepositionMappingDTO> getMappingsByWordId(int wordId) {
		return mappingDAO.getMappingsByWordId(wordId);
	}

	@Override
	public boolean updateMapping(PrepositionMappingDTO mapping) {
		return mappingDAO.updateMapping(mapping);
	}

	@Override
	public boolean deleteMapping(int id) {
		return mappingDAO.deleteMapping(id);
	}

	// ---- Login Profile (delegate to LoginProfileDAO) ----
	@Override
	public LoginProfileDTO findByLoginName(String loginName) {
		return loginProfileDAO.findByLoginName(loginName);
	}

	@Override
	public boolean insert(LoginProfileDTO profile) {
		return loginProfileDAO.insert(profile);
	}

	@Override
	public boolean updatePassword(String loginName, String newPassword) {
		return loginProfileDAO.updatePassword(loginName, newPassword);
	}
}