// com/dictionary/dataaccess/LoginProfileDAO.java
package com.dictionary.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.dictionary.dto.LoginProfileDTO;

public class LoginProfileDAO implements ILoginProfileDAO {

	@Override
	public LoginProfileDTO findByLoginName(String loginName) {
		if (loginName == null || loginName.trim().isEmpty()) {
			return null;
		}

		String sql = "SELECT id, login_name, password, backup_answer " + "FROM login_profile WHERE login_name = ?";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, loginName.trim());
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					LoginProfileDTO dto = new LoginProfileDTO();
					dto.setId(rs.getInt("id"));
					dto.setLoginName(rs.getString("login_name"));
					dto.setPassword(rs.getString("password"));
					dto.setBackupAnswer(rs.getString("backup_answer"));
					return dto;
				}
			}
		} catch (SQLException e) {
			System.err.println("findByLoginName SQL Error: " + e.getMessage());
		}

		return null;
	}

	@Override
	public boolean insert(LoginProfileDTO profile) {
		if (profile == null)
			return false;

		String sql = "INSERT INTO login_profile (login_name, password, backup_answer) " + "VALUES (?, ?, ?)";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, profile.getLoginName());
			ps.setString(2, profile.getPassword());
			ps.setString(3, profile.getBackupAnswer());
			return ps.executeUpdate() > 0;

		} catch (SQLException e) {
			System.err.println("insert LoginProfile SQL Error: " + e.getMessage());
		}
		return false;
	}

	@Override
	public boolean updatePassword(String loginName, String newPassword) {
		if (loginName == null || newPassword == null)
			return false;

		String sql = "UPDATE login_profile SET password = ? WHERE login_name = ?";

		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, newPassword);
			ps.setString(2, loginName.trim());
			return ps.executeUpdate() > 0;

		} catch (SQLException e) {
			System.err.println("updatePassword SQL Error: " + e.getMessage());
		}
		return false;
	}

}