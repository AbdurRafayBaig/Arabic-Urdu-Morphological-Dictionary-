package com.dictionary.dataaccess;

import com.dictionary.dto.MetadataDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MetadataDAO implements IMetadataDAO {

	@Override
	public boolean addMetadata(MetadataDTO metadata) {
		String sql = "INSERT INTO metadata (word_id, gender, number, grammatical_case, verb_form, tense, transitivity) VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, metadata.getWordId());
			ps.setString(2, metadata.getGender());
			ps.setString(3, metadata.getNumber());
			ps.setString(4, metadata.getGrammaticalCase());
			ps.setString(5, metadata.getVerbForm());
			ps.setString(6, metadata.getTense());
			ps.setString(7, metadata.getTransitivity());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error adding metadata: " + e.getMessage());
		}
		return false;
	}

	@Override
	public List<MetadataDTO> getMetadataByWordId(int wordId) {
		List<MetadataDTO> list = new ArrayList<>();
		String sql = "SELECT * FROM metadata WHERE word_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, wordId);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				list.add(new MetadataDTO(rs.getInt("word_id"), rs.getString("gender"), rs.getString("number"),
						rs.getString("grammatical_case"), rs.getString("verb_form"), rs.getString("tense"),
						rs.getString("transitivity")));
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching metadata by word ID: " + e.getMessage());
		}
		return list;
	}

	@Override
	public List<MetadataDTO> getAllMetadata() {
		List<MetadataDTO> list = new ArrayList<>();
		String sql = "SELECT * FROM metadata";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(new MetadataDTO(rs.getInt("word_id"), rs.getString("gender"), rs.getString("number"),
						rs.getString("grammatical_case"), rs.getString("verb_form"), rs.getString("tense"),
						rs.getString("transitivity")));
			}
		} catch (SQLException e) {
			System.err.println("Error fetching all metadata: " + e.getMessage());
		}
		return list;
	}

	public boolean updateMetadata(MetadataDTO metadata) {
		String sql = "UPDATE metadata SET gender=?, number=?, grammatical_case=?, verb_form=?, tense=?, transitivity=? WHERE word_id=?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, metadata.getGender());
			ps.setString(2, metadata.getNumber());
			ps.setString(3, metadata.getGrammaticalCase());
			ps.setString(4, metadata.getVerbForm());
			ps.setString(5, metadata.getTense());
			ps.setString(6, metadata.getTransitivity());
			ps.setInt(7, metadata.getWordId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error updating metadata: " + e.getMessage());
		}
		return false;
	}

	public boolean deleteMetadata(int wordId) {
		String sql = "DELETE FROM metadata WHERE word_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, wordId);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error deleting metadata: " + e.getMessage());
		}
		return false;
	}
}
