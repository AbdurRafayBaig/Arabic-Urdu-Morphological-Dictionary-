package com.dictionary.business;

import java.util.List;
import java.util.Map;

import com.dictionary.dto.PatternDTO;
import com.dictionary.dto.WordDTO;

public interface IWordBO {

	// ---- Existing methods ----
	boolean addWord(WordDTO word);

	boolean updateWord(WordDTO word);

	boolean deleteWord(int id);

	WordDTO getWordById(int id);

	List<WordDTO> getWordsByRootId(int rootId);

	List<WordDTO> getAllWords();

	List<WordDTO> searchWord(String string);

	List<WordDTO> searchByUrdu(String keyword);

	List<WordDTO> searchExactOrSubstring(String query, boolean exact, boolean prefix, boolean suffix);

	List<WordDTO> searchRegex(String pattern);

	List<WordDTO> reverseSearchByMeaning(String urduMeaning);

	String lemmatizeWord(String arabicForm);

	List<String> segmentArabicText(String text);

	List<String> suggestRoots(String arabicForm);

	List<WordDTO> browseByRoot(String rootLetters);

	List<String> getAllPatterns();

	List<WordDTO> browseByLemma(String lemma);

	List<WordDTO> browseByPattern(String patternLabel);

	// iteration-3
	
	List<String> extractWordsFromSentence(String sentence);

	List<String> lemmatizeWords(List<String> tokens);

	boolean isLemmaPresent(String lemma);

	java.util.Map<String, java.util.List<String>> buildGlossaryByRoot(String text);

	List<PatternDTO> getAllPatternsWithId();

	List<String> generateWordsFromRootAndPattern(String rootLetters, String patternTemplate);

	Map<String, List<String>> generateAllPossibleWords(String rootLetters);

	boolean isWordExists(String arabicForm);

	boolean addWordWithPattern(WordDTO word, int patternId);
}