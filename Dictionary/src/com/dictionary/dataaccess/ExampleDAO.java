package com.dictionary.dataaccess;

import com.dictionary.dto.ExampleDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExampleDAO implements IExampleDAO {

	@Override
	public boolean addExample(ExampleDTO example) {
		String sql = "INSERT INTO example (id, word_id, sentence, source, reference) VALUES (?, ?, ?, ?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, example.getId());
			ps.setInt(2, example.getWordId());
			ps.setString(3, example.getSentence());
			ps.setString(4, example.getSource());
			ps.setString(5, example.getReference());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error adding example: " + e.getMessage());
		}
		return false;
	}

	@Override
	public List<ExampleDTO> getExamplesByWordId(int wordId) {
		List<ExampleDTO> examples = new ArrayList<>();
		String sql = "SELECT * FROM example WHERE word_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, wordId);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				examples.add(new ExampleDTO(rs.getInt("id"), rs.getInt("word_id"), rs.getString("sentence"),
						rs.getString("source"), rs.getString("reference")));
			}
		} catch (SQLException e) {
			System.err.println("Error fetching examples: " + e.getMessage());
		}
		return examples;
	}

	public boolean updateExample(ExampleDTO example) {
		String sql = "UPDATE example SET word_id = ?, sentence = ?, source = ?, reference = ? WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, example.getWordId());
			ps.setString(2, example.getSentence());
			ps.setString(3, example.getSource());
			ps.setString(4, example.getReference());
			ps.setInt(5, example.getId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error updating example: " + e.getMessage());
		}
		return false;
	}

	public boolean deleteExample(int id) {
		String sql = "DELETE FROM example WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error deleting example: " + e.getMessage());
		}
		return false;
	}

}
