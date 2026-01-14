package com.dictionary.dataaccess;

import java.util.List;

import com.dictionary.dto.PatternDTO;
import com.dictionary.dto.WordDTO;

public interface IWordDAO {
	boolean addWord(WordDTO word);

	List<WordDTO> getAllWords();

	WordDTO getWordById(int id);

	List<WordDTO> searchWord(String keyword);

	List<WordDTO> searchByUrdu(String keyword);

	List<WordDTO> getWordsByRootId(int rootId);

	boolean updateWord(WordDTO word);

	boolean deleteWord(int id);

	List<WordDTO> searchExactOrSubstring(String query, boolean exact, boolean prefix, boolean suffix);

	List<WordDTO> searchRegex(String pattern);

	List<WordDTO> reverseSearchByMeaning(String urduMeaning);

	List<WordDTO> getWordsByRootLetters(String rootLetters);

	List<WordDTO> getWordsByLemma(String lemma);

	List<String> getAllDistinctPatterns();

	List<WordDTO> getWordsByPattern(String patternLabel);

	List<PatternDTO> getAllPatternsWithId();

	List<String> generateWordsFromRootAndPattern(String rootLetters, String patternTemplate);

	boolean isWordExists(String arabicForm);

	boolean addWordWithPattern(WordDTO word, int patternId);
}
