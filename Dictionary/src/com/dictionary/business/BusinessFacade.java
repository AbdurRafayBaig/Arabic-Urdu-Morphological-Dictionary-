// com/dictionary/business/BusinessFacade.java
package com.dictionary.business;

import java.util.List;
import java.util.Map;

import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.dto.ExampleDTO;
import com.dictionary.dto.MetadataDTO;
import com.dictionary.dto.PatternDTO;
import com.dictionary.dto.PrepositionMappingDTO;
import com.dictionary.dto.RootDTO;
import com.dictionary.dto.WordDTO;

public class BusinessFacade implements IBusinessFacade {

	private final IDataAccessFacade dataAccess;
	private final IWordBO wordBO;
	private final LoginProfileBO loginProfileBO;

	public BusinessFacade(IDataAccessFacade dataAccess) {
		this.dataAccess = dataAccess;
		this.wordBO = new WordBO(dataAccess);
		this.loginProfileBO = new LoginProfileBO(dataAccess);
	}

	// ----- Login / Auth -----
	@Override
	public boolean login(String loginName, String password) {
		return loginProfileBO.login(loginName, password);
	}

	@Override
	public boolean register(String loginName, String password, String backupAnswer) {
		return loginProfileBO.register(loginName, password, backupAnswer);
	}

	@Override
	public boolean resetPassword(String loginName, String backupAnswer, String newPassword) {
		return loginProfileBO.resetPassword(loginName, backupAnswer, newPassword);
	}

	// ----- Words via WordBO -----
	@Override
	public boolean addWord(WordDTO word) {
		return wordBO.addWord(word);
	}

	@Override
	public boolean updateWord(WordDTO word) {
		return wordBO.updateWord(word);
	}

	@Override
	public boolean deleteWord(int id) {
		return wordBO.deleteWord(id);
	}

	@Override
	public WordDTO getWordById(int id) {
		return wordBO.getWordById(id);
	}

	@Override
	public List<WordDTO> getAllWords() {
		return wordBO.getAllWords();
	}

	@Override
	public List<WordDTO> searchWord(String keyword) {
		return wordBO.searchWord(keyword);
	}

	@Override
	public List<WordDTO> searchByUrdu(String keyword) {
		return wordBO.searchByUrdu(keyword);
	}

	@Override
	public List<WordDTO> getWordsByRootId(int rootId) {
		return wordBO.getWordsByRootId(rootId);
	}

	@Override
	public List<WordDTO> searchExactOrSubstring(String query, boolean exact, boolean prefix, boolean suffix) {
		return wordBO.searchExactOrSubstring(query, exact, prefix, suffix);
	}

	@Override
	public List<WordDTO> searchRegex(String pattern) {
		return wordBO.searchRegex(pattern);
	}

	@Override
	public List<WordDTO> reverseSearchByMeaning(String urduMeaning) {
		return wordBO.reverseSearchByMeaning(urduMeaning);
	}

	@Override
	public String lemmatizeWord(String arabicForm) {
		return wordBO.lemmatizeWord(arabicForm);
	}

	@Override
	public List<String> segmentArabicText(String text) {
		return wordBO.segmentArabicText(text);
	}

	@Override
	public List<String> suggestRoots(String arabicForm) {
		return wordBO.suggestRoots(arabicForm);
	}

	@Override
	public List<WordDTO> browseByRoot(String rootLetters) {
		return wordBO.browseByRoot(rootLetters);
	}

	@Override
	public List<WordDTO> browseByLemma(String lemma) {
		return wordBO.browseByLemma(lemma);
	}

	@Override
	public List<WordDTO> browseByPattern(String patternLabel) {
		return wordBO.browseByPattern(patternLabel);
	}

	@Override
	public List<String> getAllPatterns() {
		return wordBO.getAllPatterns();
	}

	@Override
	public List<String> extractWordsFromSentence(String sentence) {
		return wordBO.extractWordsFromSentence(sentence);
	}

	@Override
	public List<String> lemmatizeWords(List<String> tokens) {
		return wordBO.lemmatizeWords(tokens);
	}

	@Override
	public boolean isLemmaPresent(String lemma) {
		return wordBO.isLemmaPresent(lemma);
	}

	@Override
	public Map<String, List<String>> buildGlossaryByRoot(String text) {
		return wordBO.buildGlossaryByRoot(text);
	}

	@Override
	public List<PatternDTO> getAllPatternsWithId() {
		return wordBO.getAllPatternsWithId();
	}

	@Override
	public List<String> generateWordsFromRootAndPattern(String rootLetters, String patternTemplate) {
		return wordBO.generateWordsFromRootAndPattern(rootLetters, patternTemplate);
	}

	@Override
	public boolean isWordExists(String arabicForm) {
		return wordBO.isWordExists(arabicForm);
	}

	@Override
	public boolean addWordWithPattern(WordDTO word, int patternId) {
		return wordBO.addWordWithPattern(word, patternId);
	}

	@Override
	public Map<String, List<String>> generateAllPossibleWords(String rootLetters) {
		return wordBO.generateAllPossibleWords(rootLetters);
	}

	// ----- Roots (direct to dataAccess) -----
	@Override
	public boolean addRoot(RootDTO root) {
		return dataAccess.addRoot(root);
	}

	@Override
	public boolean updateRoot(RootDTO root) {
		return dataAccess.updateRoot(root);
	}

	@Override
	public boolean deleteRoot(int id) {
		return dataAccess.deleteRoot(id);
	}

	@Override
	public RootDTO getRootById(int id) {
		return dataAccess.getRootById(id);
	}

	@Override
	public List<RootDTO> getAllRoots() {
		return dataAccess.getAllRoots();
	}

	// ----- Metadata -----
	@Override
	public boolean addMetadata(MetadataDTO metadata) {
		return dataAccess.addMetadata(metadata);
	}

	@Override
	public boolean updateMetadata(MetadataDTO metadata) {
		return dataAccess.updateMetadata(metadata);
	}

	@Override
	public boolean deleteMetadata(int wordId) {
		return dataAccess.deleteMetadata(wordId);
	}

	@Override
	public List<MetadataDTO> getMetadataByWordId(int wordId) {
		return dataAccess.getMetadataByWordId(wordId);
	}

	@Override
	public List<MetadataDTO> getAllMetadata() {
		return dataAccess.getAllMetadata();
	}

	// ----- Examples -----
	@Override
	public boolean addExample(ExampleDTO example) {
		return dataAccess.addExample(example);
	}

	@Override
	public boolean updateExample(ExampleDTO example) {
		return dataAccess.updateExample(example);
	}

	@Override
	public boolean deleteExample(int id) {
		return dataAccess.deleteExample(id);
	}

	@Override
	public List<ExampleDTO> getExamplesByWordId(int wordId) {
		return dataAccess.getExamplesByWordId(wordId);
	}

	// ----- Preposition mappings -----
	@Override
	public boolean addPrepositionMapping(PrepositionMappingDTO mapping) {
		return dataAccess.addMapping(mapping);
	}

	@Override
	public boolean updatePrepositionMapping(PrepositionMappingDTO mapping) {
		return dataAccess.updateMapping(mapping);
	}

	@Override
	public boolean deletePrepositionMapping(int id) {
		return dataAccess.deleteMapping(id);
	}

	@Override
	public List<PrepositionMappingDTO> getMappingsByWordId(int wordId) {
		return dataAccess.getMappingsByWordId(wordId);
	}
}