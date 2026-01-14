package com.dictionary.dataaccess;

import com.dictionary.dto.RootDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RootDAO implements IRootDAO {

	@Override
	public boolean addRoot(RootDTO root) {
		String sql = "INSERT INTO root (id, root_letters) VALUES (?, ?)";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, root.getId());
			ps.setString(2, root.getRootLetters());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error adding root: " + e.getMessage());
		}
		return false;
	}

	@Override
	public RootDTO getRootById(int rootId) {
		String sql = "SELECT * FROM root WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, rootId);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return new RootDTO(rs.getInt("id"), rs.getString("root_letters"));
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching root by ID: " + e.getMessage());
		}
		return null;
	}

	@Override
	public List<RootDTO> getAllRoots() {
		List<RootDTO> roots = new ArrayList<>();
		String sql = "SELECT * FROM root";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				roots.add(new RootDTO(rs.getInt("id"), rs.getString("root_letters")));
			}
		} catch (SQLException e) {
			System.err.println(" Error fetching all roots: " + e.getMessage());
		}
		return roots;
	}

	public boolean updateRoot(RootDTO root) {
		String sql = "UPDATE root SET root_letters = ? WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, root.getRootLetters());
			ps.setInt(2, root.getId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error updating root: " + e.getMessage());
		}
		return false;
	}

	public boolean deleteRoot(int id) {
		String sql = "DELETE FROM root WHERE id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println(" Error deleting root: " + e.getMessage());
		}
		return false;
	}
}
