package com.dictionary.dataaccess;

import com.dictionary.dto.PrepositionMappingDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrepositionMappingDAO implements IPrepositionMappingDAO {

	@Override
	public boolean addMapping(PrepositionMappingDTO mapping) {
		String sql = "INSERT INTO preposition_mapping (id, word_id, preposition, urdu_meaning) VALUES (?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, mapping.getId());
			ps.setInt(2, mapping.getWordId());
			ps.setString(3, mapping.getPreposition());
			ps.setString(4, mapping.getUrduMeaning());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error adding preposition mapping: " + e.getMessage());
		}
		return false;
	}

	@Override
	public List<PrepositionMappingDTO> getMappingsByWordId(int wordId) {
		List<PrepositionMappingDTO> list = new ArrayList<>();
		String sql = "SELECT * FROM preposition_mapping WHERE word_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, wordId);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				list.add(new PrepositionMappingDTO() {
					{
						setId(rs.getInt("id"));
						setWordId(rs.getInt("word_id"));
						setPreposition(rs.getString("preposition"));
						setUrduMeaning(rs.getString("urdu_meaning"));
					}
				});
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching preposition mappings: " + e.getMessage());
		}
		return list;
	}

	public boolean updateMapping(PrepositionMappingDTO mapping) {
		String sql = "UPDATE preposition_mapping SET word_id=?, preposition=?, urdu_meaning=? WHERE id=?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, mapping.getWordId());
			ps.setString(2, mapping.getPreposition());
			ps.setString(3, mapping.getUrduMeaning());
			ps.setInt(4, mapping.getId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error updating preposition mapping: " + e.getMessage());
		}
		return false;
	}

	public boolean deleteMapping(int id) {
		String sql = "DELETE FROM preposition_mapping WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error deleting preposition mapping: " + e.getMessage());
		}
		return false;
	}
}
