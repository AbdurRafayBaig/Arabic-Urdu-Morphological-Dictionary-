package com.dictionary.business;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.dto.WordDTO;

import net.oujda_nlp_team.AlKhalil2Analyzer;
import net.oujda_nlp_team.entity.ResultList;

public class WordBO implements IWordBO {

	private final IDataAccessFacade dataAccess;

	public WordBO(IDataAccessFacade dataAccess) {
		this.dataAccess = dataAccess;
	}

	private boolean isBlank(String s) {
		return s == null || s.trim().isEmpty();
	}

	@Override
	public boolean addWord(WordDTO word) {
		if (word == null) {
			return false;
		}
		if (isBlank(word.getArabicForm()) || isBlank(word.getUrduMeaning())) {
			return false;
		}
		return dataAccess.addWord(word);
	}

	@Override
	public boolean updateWord(WordDTO word) {
		if (word == null) {
			return false;
		}
		if (word.getId() <= 0) {
			return false;
		}
		if (isBlank(word.getArabicForm())) {
			return false;
		}
		return dataAccess.updateWord(word);
	}

	@Override
	public boolean deleteWord(int id) {
		if (id <= 0) {
			return false;
		}
		return dataAccess.deleteWord(id);
	}

	@Override
	public WordDTO getWordById(int id) {
		if (id <= 0) {
			return null;
		}
		return dataAccess.getWordById(id);
	}

	@Override
	public List<WordDTO> getWordsByRootId(int rootId) {
		if (rootId <= 0) {
			return new ArrayList<WordDTO>();
		}
		List<WordDTO> list = dataAccess.getWordsByRootId(rootId);
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public List<WordDTO> getAllWords() {
		List<WordDTO> list = dataAccess.getAllWords();
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public List<WordDTO> searchWord(String keyword) {
		if (isBlank(keyword)) {
			return new ArrayList<WordDTO>();
		}
		List<WordDTO> list = dataAccess.searchWord(keyword.trim());
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public List<WordDTO> searchByUrdu(String keyword) {
		if (isBlank(keyword)) {
			return new ArrayList<WordDTO>();
		}
		List<WordDTO> list = dataAccess.searchByUrdu(keyword.trim());
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public List<WordDTO> searchExactOrSubstring(String query, boolean exact, boolean prefix, boolean suffix) {
		if (isBlank(query)) {
			return new ArrayList<WordDTO>();
		}
		List<WordDTO> list = dataAccess.searchExactOrSubstring(query.trim(), exact, prefix, suffix);
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public List<WordDTO> searchRegex(String pattern) {
		if (isBlank(pattern)) {
			return new ArrayList<WordDTO>();
		}
		List<WordDTO> list = dataAccess.searchRegex(pattern.trim());
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public List<WordDTO> reverseSearchByMeaning(String urduMeaning) {
		if (isBlank(urduMeaning)) {
			return new ArrayList<WordDTO>();
		}
		List<WordDTO> list = dataAccess.reverseSearchByMeaning(urduMeaning.trim());
		return (list == null) ? new ArrayList<WordDTO>() : list;
	}

	@Override
	public String lemmatizeWord(String arabicForm) {
		if (isBlank(arabicForm)) {
			return "";
		}
		String token = arabicForm.trim();
		try {
			ResultList result = AlKhalil2Analyzer.getInstance().processToken(token);
			if (result != null && result.isAnalyzed() && result.getAllLemmas() != null
					&& !result.getAllLemmas().isEmpty()) {
				String lemma = result.getAllLemmas().get(0);
				if (lemma != null) {
					return lemma.trim();
				}
			}
		} catch (Exception ex) {
			return token;
		}
		return token;
	}

	@Override
	public List<String> segmentArabicText(String text) {
		if (isBlank(text)) {
			return Collections.emptyList();
		}

		String token = text.trim();
		String lemma = lemmatizeWord(token);

		String prefix = "";
		String stem = lemma;
		String suffix = "";

		String[] suffixes = { "ونهما", "كما", "كم", "كن", "نا", "ون", "ين", "ان", "ات", "هما", "هم", "هن", "ي" };

		for (int i = 0; i < suffixes.length; i++) {
			String suf = suffixes[i];
			if (stem.endsWith(suf) && stem.length() > suf.length() + 1) {
				suffix = suf;
				stem = stem.substring(0, stem.length() - suf.length());
				break;
			}
		}

		String[] prefixes = { "فال", "وال", "بال", "كال", "لل", "ال", "ف", "و", "ب", "ل", "س" };

		for (int i = 0; i < prefixes.length; i++) {
			String pre = prefixes[i];
			if (stem.startsWith(pre) && stem.length() > pre.length() + 1) {
				prefix = pre;
				stem = stem.substring(pre.length());
				break;
			}
		}

		List<String> segments = new ArrayList<String>();
		if (!prefix.isEmpty()) {
			segments.add(prefix);
		}
		segments.add(stem);
		if (!suffix.isEmpty()) {
			segments.add(suffix);
		}

		return segments;
	}

	@Override
	public List<String> suggestRoots(String arabicForm) {
		if (isBlank(arabicForm)) {
			return Collections.emptyList();
		}

		String lemma = lemmatizeWord(arabicForm);
		String withoutVowels = lemma.replaceAll("[ًٌٍَُِّْـَاوي]", "");

		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < withoutVowels.length(); i++) {
			char ch = withoutVowels.charAt(i);
			if (ch != 'ا' && ch != 'و' && ch != 'ي') {
				if (sb.length() > 0) {
					sb.append(' ');
				}
				sb.append(ch);
			}
		}

		String rootLetters = sb.toString().trim();
		if (rootLetters.isEmpty()) {
			return Collections.emptyList();
		}

		List<String> roots = new ArrayList<String>();
		roots.add(rootLetters);
		return roots;
	}

	@Override
	public List<WordDTO> browseByRoot(String rootLetters) {
		if (isBlank(rootLetters)) {
			return Collections.emptyList();
		}
		return dataAccess.getWordsByRootLetters(rootLetters.trim());
	}

	@Override
	public List<WordDTO> browseByLemma(String lemma) {
		if (isBlank(lemma)) {
			return Collections.emptyList();
		}
		return dataAccess.getWordsByLemma(lemma.trim());
	}

	@Override
	public List<WordDTO> browseByPattern(String patternLabel) {
		if (isBlank(patternLabel)) {
			return Collections.emptyList();
		}
		return dataAccess.getWordsByPattern(patternLabel.trim());
	}

	@Override
	public List<String> getAllPatterns() {
		List<String> list = dataAccess.getAllDistinctPatterns();
		if (list == null) {
			return new ArrayList<String>();
		}
		return list;
	}

	@Override
	public List<String> extractWordsFromSentence(String sentence) {
		if (sentence == null) {
			return Collections.emptyList();
		}

		String normalized = sentence.replaceAll("[^\\u0600-\\u06FF\\s]+", " ").trim();
		if (normalized.isEmpty()) {
			return Collections.emptyList();
		}

		String[] raw = normalized.split("\\s+");
		List<String> tokens = new ArrayList<String>();
		for (int i = 0; i < raw.length; i++) {
			String t = raw[i].trim();
			if (!t.isEmpty()) {
				tokens.add(t);
			}
		}
		return tokens;
	}

	@Override
	public List<String> lemmatizeWords(List<String> tokens) {
		if (tokens == null || tokens.isEmpty()) {
			return Collections.emptyList();
		}
		List<String> lemmas = new ArrayList<String>();
		for (int i = 0; i < tokens.size(); i++) {
			String token = tokens.get(i);
			if (token == null) {
				continue;
			}
			String trimmed = token.trim();
			if (trimmed.isEmpty()) {
				continue;
			}
			String lemma = lemmatizeWord(trimmed);
			if (lemma == null || lemma.trim().isEmpty()) {
				lemmas.add(trimmed);
			} else {
				lemmas.add(lemma.trim());
			}
		}
		return lemmas;
	}

	@Override
	public boolean isLemmaPresent(String lemma) {
		if (isBlank(lemma)) {
			return false;
		}
		List<WordDTO> list = dataAccess.getWordsByLemma(lemma.trim());
		return list != null && !list.isEmpty();
	}

	@Override
	public Map<String, List<String>> buildGlossaryByRoot(String text) {
		if (isBlank(text)) {
			return Collections.emptyMap();
		}

		List<String> tokens = extractWordsFromSentence(text);
		if (tokens == null || tokens.isEmpty()) {
			return Collections.emptyMap();
		}

		Map<String, Set<String>> grouped = new LinkedHashMap<String, Set<String>>();

		for (int i = 0; i < tokens.size(); i++) {
			String word = tokens.get(i);
			if (word == null) {
				continue;
			}
			String surface = word.trim();
			if (surface.isEmpty()) {
				continue;
			}

			String rootKey = buildRootKeyForGlossary(surface);
			if (rootKey.isEmpty()) {
				continue;
			}

			Set<String> set = grouped.get(rootKey);
			if (set == null) {
				set = new LinkedHashSet<String>();
				grouped.put(rootKey, set);
			}
			set.add(surface);
		}

		if (grouped.isEmpty()) {
			return Collections.emptyMap();
		}

		Map<String, List<String>> result = new LinkedHashMap<String, List<String>>();

		for (Map.Entry<String, Set<String>> entry : grouped.entrySet()) {
			Set<String> wordsForRoot = entry.getValue();
			if (wordsForRoot.size() < 2) {
				continue;
			}

			String key = entry.getKey();

			StringBuilder rootLabelBuilder = new StringBuilder();
			for (int i = 0; i < key.length(); i++) {
				if (i > 0) {
					rootLabelBuilder.append('-');
				}
				rootLabelBuilder.append(key.charAt(i));
			}
			String rootLabel = rootLabelBuilder.toString();

			result.put(rootLabel, new ArrayList<String>(wordsForRoot));
		}

		return result;
	}

	private String buildRootKeyForGlossary(String word) {
		if (isBlank(word)) {
			return "";
		}

		String surface = word.trim();

		String base = lemmatizeWord(surface);
		if (isBlank(base)) {
			base = surface;
		}

		String v = base.trim();

		v = v.replaceAll("[\\u064B-\\u0652\\u0670\\u0640]", "");
		v = v.replaceAll("[^\\u0621-\\u064A]", "");

		if (v.startsWith("ال") && v.length() > 3) {
			v = v.substring(2);
		}

		v = v.replaceAll("[اوي]", "");

		if (v.isEmpty()) {
			return "";
		}

		char[] arr = v.toCharArray();
		java.util.Arrays.sort(arr);

		StringBuilder unique = new StringBuilder();
		char last = 0;
		for (int i = 0; i < arr.length; i++) {
			if (i == 0 || arr[i] != last) {
				unique.append(arr[i]);
				last = arr[i];
			}
		}

		return unique.toString();
	}

	@Override
	public java.util.List<com.dictionary.dto.PatternDTO> getAllPatternsWithId() {
		java.util.List<com.dictionary.dto.PatternDTO> list = dataAccess.getAllPatternsWithId();
		return (list == null) ? new java.util.ArrayList<com.dictionary.dto.PatternDTO>() : list;
	}

	@Override
	public java.util.List<String> generateWordsFromRootAndPattern(String rootLetters, String patternTemplate) {
		if (isBlank(rootLetters)) {
			return java.util.Collections.emptyList();
		}
		if (isBlank(patternTemplate)) {
			return java.util.Collections.emptyList();
		}
		return dataAccess.generateWordsFromRootAndPattern(rootLetters.trim(), patternTemplate.trim());
	}

	@Override
	public boolean isWordExists(String arabicForm) {
		if (isBlank(arabicForm)) {
			return false;
		}
		return dataAccess.isWordExists(arabicForm.trim());
	}

	@Override
	public boolean addWordWithPattern(WordDTO word, int patternId) {
		if (word == null) {
			return false;
		}
		if (patternId <= 0) {
			return false;
		}
		if (isBlank(word.getArabicForm()) || isBlank(word.getUrduMeaning())) {
			return false;
		}
		if (dataAccess.isWordExists(word.getArabicForm().trim())) {
			return false;
		}
		return dataAccess.addWordWithPattern(word, patternId);
	}

	@Override
	public java.util.Map<String, java.util.List<String>> generateAllPossibleWords(String rootLetters) {
		if (isBlank(rootLetters)) {
			return java.util.Collections.emptyMap();
		}
		java.util.List<com.dictionary.dto.PatternDTO> patterns = getAllPatternsWithId();
		java.util.Map<String, java.util.List<String>> result = new java.util.LinkedHashMap<>();
		for (int i = 0; i < patterns.size(); i++) {
			com.dictionary.dto.PatternDTO p = patterns.get(i);
			java.util.List<String> generated = generateWordsFromRootAndPattern(rootLetters, p.getTemplate());
			if (generated != null && !generated.isEmpty()) {
				result.put(p.getTemplate(), generated);
			}
		}
		return result;
	}
}