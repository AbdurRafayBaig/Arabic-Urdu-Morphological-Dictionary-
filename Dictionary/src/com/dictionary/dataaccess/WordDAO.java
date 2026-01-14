package com.dictionary.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.dictionary.dto.PatternDTO;
import com.dictionary.dto.WordDTO;

public class WordDAO implements IWordDAO {

	@Override
	public boolean addWord(WordDTO word) {
		String sql = "INSERT INTO word (id, arabic_form, base_form, urdu_meaning, part_of_speech, root_id) VALUES (?, ?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, word.getId());
			ps.setString(2, word.getArabicForm());
			ps.setString(3, word.getBaseForm());
			ps.setString(4, word.getUrduMeaning());
			ps.setString(5, word.getPartOfSpeech());
			ps.setInt(6, word.getRootId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error adding word: " + e.getMessage());
		}
		return false;
	}

	@Override
	public List<WordDTO> getAllWords() {
		List<WordDTO> words = new ArrayList<>();
		String sql = "SELECT * FROM word";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				words.add(new WordDTO(rs.getInt("id"), rs.getString("arabic_form"), rs.getString("base_form"),
						rs.getString("urdu_meaning"), rs.getString("part_of_speech"), rs.getInt("root_id")));
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching all words: " + e.getMessage());
		}
		return words;
	}

	@Override
	public WordDTO getWordById(int id) {
		String sql = "SELECT * FROM word WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return new WordDTO(rs.getInt("id"), rs.getString("arabic_form"), rs.getString("base_form"),
						rs.getString("urdu_meaning"), rs.getString("part_of_speech"), rs.getInt("root_id"));
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching word by ID: " + e.getMessage());
		}
		return null;
	}

	@Override
	public List<WordDTO> getWordsByRootId(int rootId) {
		List<WordDTO> words = new ArrayList<>();
		String sql = "SELECT * FROM word WHERE root_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, rootId);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				words.add(new WordDTO(rs.getInt("id"), rs.getString("arabic_form"), rs.getString("base_form"),
						rs.getString("urdu_meaning"), rs.getString("part_of_speech"), rs.getInt("root_id")));
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching words by root ID: " + e.getMessage());
		}
		return words;
	}

	@Override
	public List<WordDTO> searchWord(String keyword) {
		List<WordDTO> result = new ArrayList<>();
		String sql = "SELECT * FROM word WHERE arabic_form LIKE ? OR base_form LIKE ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, "%" + keyword + "%");
			ps.setString(2, "%" + keyword + "%");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				result.add(new WordDTO(rs.getInt("id"), rs.getString("arabic_form"), rs.getString("base_form"),
						rs.getString("urdu_meaning"), rs.getString("part_of_speech"), rs.getInt("root_id")));
			}
		} catch (SQLException e) {
			System.err.println(" Error searching word: " + e.getMessage());
		}
		return result;
	}

	public List<WordDTO> searchByUrdu(String keyword) {
		List<WordDTO> result = new ArrayList<>();
		String sql = "SELECT * FROM word WHERE urdu_meaning LIKE ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, "%" + keyword + "%");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				result.add(new WordDTO(rs.getInt("id"), rs.getString("arabic_form"), rs.getString("base_form"),
						rs.getString("urdu_meaning"), rs.getString("part_of_speech"), rs.getInt("root_id")));
			}
		} catch (SQLException e) {
			System.err.println(" Error searching by Urdu: " + e.getMessage());
		}
		return result;
	}

	public boolean updateWord(WordDTO word) {
		String sql = "UPDATE word SET arabic_form=?, base_form=?, urdu_meaning=?, part_of_speech=?, root_id=? WHERE id=?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, word.getArabicForm());
			ps.setString(2, word.getBaseForm());
			ps.setString(3, word.getUrduMeaning());
			ps.setString(4, word.getPartOfSpeech());
			ps.setInt(5, word.getRootId());
			ps.setInt(6, word.getId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error updating word: " + e.getMessage());
		}
		return false;
	}

	public boolean deleteWord(int id) {
		String sql = "DELETE FROM word WHERE id=?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error deleting word: " + e.getMessage());
		}
		return false;
	}

	private WordDTO mapRow(ResultSet rs) throws SQLException {
		WordDTO w = new WordDTO();
		w.setId(rs.getInt("id"));
		w.setArabicForm(rs.getString("arabic_form"));
		w.setBaseForm(rs.getString("base_form"));
		w.setUrduMeaning(rs.getString("urdu_meaning"));
		w.setPartOfSpeech(rs.getString("part_of_speech"));
		w.setRootId(rs.getInt("root_id"));
		return w;
	}

	/**
	 * Exact / Substring search on arabic_form and base_form. exact -> = prefix ->
	 * LIKE query% suffix -> LIKE %query default -> LIKE %query%
	 */

	@Override
	public List<WordDTO> searchExactOrSubstring(String query, boolean exact, boolean prefix, boolean suffix) {

		List<WordDTO> out = new ArrayList<>();
		if (query == null)
			return out;

		String q = query.trim();
		if (q.isEmpty())
			return out;

		String comparator;
		String paramA;
		String paramB;

		if (exact) {
			comparator = " = ? ";
			paramA = q;
			paramB = q;
		} else if (prefix) {
			comparator = " LIKE ? ";
			paramA = q + "%";
			paramB = q + "%";
		} else if (suffix) {
			comparator = " LIKE ? ";
			paramA = "%" + q;
			paramB = "%" + q;
		} else {
			comparator = " LIKE ? ";
			paramA = "%" + q + "%";
			paramB = "%" + q + "%";
		}

		String sql = "SELECT id, arabic_form, base_form, urdu_meaning, part_of_speech, root_id " + "FROM word "
				+ "WHERE arabic_form " + comparator + " OR base_form " + comparator
				+ " ORDER BY (CASE WHEN arabic_form = ? OR base_form = ? THEN 0 ELSE 1 END), id";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			// bind: 1=arabic_form comparator, 2=base_form comparator, 3-4 ranking exacts
			ps.setString(1, paramA);
			ps.setString(2, paramB);
			ps.setString(3, q);
			ps.setString(4, q);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					out.add(mapRow(rs));
			}
		} catch (SQLException e) {
			System.err.println(" searchExactOrSubstring SQL Error: " + e.getMessage());
		}
		return out;
	}

	@Override
	public List<WordDTO> searchRegex(String pattern) {
		List<WordDTO> out = new ArrayList<>();
		if (pattern == null)
			return out;
		String p = pattern.trim();
		if (p.isEmpty())
			return out;

		String sql = "SELECT id, arabic_form, base_form, urdu_meaning, part_of_speech, root_id "
				+ "FROM word WHERE arabic_form REGEXP ? OR base_form REGEXP ? " + "ORDER BY id";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, p);
			ps.setString(2, p);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					out.add(mapRow(rs));
			}
		} catch (SQLException e) {
			System.err.println(" searchRegex SQL Error: " + e.getMessage());
		}
		return out;
	}

	@Override
	public List<WordDTO> reverseSearchByMeaning(String urduMeaning) {
		List<WordDTO> out = new ArrayList<>();
		if (urduMeaning == null)
			return out;
		String m = urduMeaning.trim();
		if (m.isEmpty())
			return out;

		String sql = "SELECT id, arabic_form, base_form, urdu_meaning, part_of_speech, root_id "
				+ "FROM word WHERE urdu_meaning LIKE ? ORDER BY id";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, "%" + m + "%");
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					out.add(mapRow(rs));
			}
		} catch (SQLException e) {
			System.err.println(" reverseSearchByMeaning SQL Error: " + e.getMessage());
		}
		return out;
	}

	@Override
	public List<WordDTO> getWordsByRootLetters(String rootLetters) {
		List<WordDTO> out = new ArrayList<>();
		if (rootLetters == null)
			return out;

		String rl = rootLetters.trim();
		if (rl.isEmpty())
			return out;

		String sql = "SELECT w.id, w.arabic_form, w.base_form, w.urdu_meaning, w.part_of_speech, w.root_id "
				+ "FROM word w " + "JOIN root r ON w.root_id = r.id " + "WHERE r.root_letters = ? " + "ORDER BY w.id";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, rl);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					out.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println(" getWordsByRootLetters SQL Error: " + e.getMessage());
		}
		return out;
	}

	@Override
	public List<WordDTO> getWordsByLemma(String lemma) {
		List<WordDTO> out = new ArrayList<>();
		if (lemma == null)
			return out;

		String l = lemma.trim();
		if (l.isEmpty())
			return out;

		String sql = "SELECT id, arabic_form, base_form, urdu_meaning, part_of_speech, root_id " + "FROM word "
				+ "WHERE base_form = ? " + "ORDER BY id";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, l);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					out.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			System.err.println(" getWordsByLemma SQL Error: " + e.getMessage());
		}
		return out;
	}

	@Override
	public List<WordDTO> getWordsByPattern(String patternLabel) {
		List<WordDTO> out = new ArrayList<WordDTO>();
		if (patternLabel == null) {
			return out;
		}

		String p = patternLabel.trim();
		if (p.isEmpty()) {
			return out;
		}

		// If you used: CREATE TABLE pattern(id, pattern_label)
		String sql = "SELECT w.id, w.arabic_form, w.base_form, w.urdu_meaning, " + "       w.part_of_speech, w.root_id "
				+ "FROM word w " + "JOIN pattern ptn ON w.pattern_id = ptn.id " + "WHERE ptn.pattern_label = ? "
				+ "ORDER BY w.id";

		// 👉 If your actual DB is: patterns(id, pattern)
		// then use this instead:
		// String sql =
		// "SELECT w.id, w.arabic_form, w.base_form, w.urdu_meaning, " +
		// " w.part_of_speech, w.root_id " +
		// "FROM word w " +
		// "JOIN patterns ptn ON w.pattern_id = ptn.id " +
		// "WHERE ptn.pattern = ? " +
		// "ORDER BY w.id";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, p);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					out.add(mapRow(rs)); // reuse your existing mapRow(...)
				}
			}
		} catch (SQLException e) {
			System.err.println(" getWordsByPattern SQL Error: " + e.getMessage());
		}

		return out;
	}

	@Override
	public List<String> getAllDistinctPatterns() {
		List<String> out = new ArrayList<String>();

		// If your table name is pattern and column is pattern_label, use this:
		String sql = "SELECT pattern_label FROM pattern ORDER BY pattern_label";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				String label = rs.getString(1);
				if (label != null) {
					label = label.trim();
					if (!label.isEmpty()) {
						out.add(label);
					}
				}
			}
		} catch (SQLException e) {
			System.err.println(" getAllDistinctPatterns SQL Error: " + e.getMessage());
		}
		return out;
	}

	@Override
	public List<PatternDTO> getAllPatternsWithId() {
	    List<PatternDTO> list = new ArrayList<>();

	    String sql = "SELECT id, pattern_label FROM pattern ORDER BY pattern_label ASC";

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            int id = rs.getInt("id");
	            String label = rs.getString("pattern_label");

	            PatternDTO dto = new PatternDTO(id, label);
	            list.add(dto);
	        }

	    } catch (SQLException e) {
	        System.err.println("getAllPatternsWithId SQL Error: " + e.getMessage());
	    }

	    return list;
	}
	@Override
	public List<String> generateWordsFromRootAndPattern(String rootLetters, String patternTemplate) {
		List<String> generated = new ArrayList<>();
		if (rootLetters == null || patternTemplate == null) {
			return generated;
		}
		String cleanRoot = rootLetters.replace(" ", "");
		String word = applyPatternToRoot(cleanRoot, patternTemplate);
		if (word != null && !word.isEmpty()) {
			generated.add(word);
		}
		return generated;
	}

	@Override
	public boolean isWordExists(String arabicForm) {
		if (arabicForm == null) {
			return false;
		}
		String sql = "SELECT COUNT(*) FROM word WHERE arabic_form = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, arabicForm.trim());
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
			}
		} catch (SQLException e) {
			System.err.println(" isWordExists SQL Error: " + e.getMessage());
		}
		return false;
	}

	@Override
	public boolean addWordWithPattern(WordDTO word, int patternId) {
		String sql = "INSERT INTO word (id, arabic_form, base_form, urdu_meaning, part_of_speech, root_id, pattern_id) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setInt(1, word.getId());
			ps.setString(2, word.getArabicForm());
			ps.setString(3, word.getBaseForm());
			ps.setString(4, word.getUrduMeaning());
			ps.setString(5, word.getPartOfSpeech());
			ps.setInt(6, word.getRootId());
			ps.setInt(7, patternId);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" addWordWithPattern SQL Error: " + e.getMessage());
		}
		return false;
	}

	private String applyPatternToRoot(String root, String patternTemplate) {
		if (root == null || patternTemplate == null) {
			return "";
		}
		char[] rootChars = root.toCharArray();
		int rootIndex = 0;
		StringBuilder result = new StringBuilder();
		for (int i = 0; i < patternTemplate.length(); i++) {
			char ch = patternTemplate.charAt(i);
			if (ch == '_') {
				if (rootIndex < rootChars.length) {
					result.append(rootChars[rootIndex]);
					rootIndex++;
				}
			} else {
				result.append(ch);
			}
		}
		return result.toString();
	}
}
