package com.dictionary.business;

import com.dictionary.dataaccess.ILoginProfileDAO;
import com.dictionary.dto.LoginProfileDTO;

public class LoginProfileBO {

	private final ILoginProfileDAO dao;

	public LoginProfileBO(ILoginProfileDAO dao) {
		this.dao = dao;
	}

	// ---------- LOGIN ----------
	public boolean login(String loginName, String password) {
		if (loginName == null || password == null) {
			return false;
		}
		LoginProfileDTO dto = dao.findByLoginName(loginName.trim());
		if (dto == null) {
			return false;
		}
		// plain text compare – fine for your uni project
		return password.equals(dto.getPassword());
	}

	// ---------- REGISTER ----------
	public boolean register(String loginName, String password, String backupAnswer) {
		if (loginName == null || password == null || backupAnswer == null) {
			return false;
		}

		loginName = loginName.trim();
		backupAnswer = backupAnswer.trim();

		if (loginName.isEmpty() || backupAnswer.isEmpty()) {
			return false;
		}

		// backend safety check – NO exceptions here
		if (!isStrongPassword(password)) {
			return false;
		}

		// login already taken?
		if (dao.findByLoginName(loginName) != null) {
			return false;
		}

		LoginProfileDTO dto = new LoginProfileDTO();
		dto.setLoginName(loginName);
		dto.setPassword(password);
		dto.setBackupAnswer(backupAnswer);

		return dao.insert(dto);
	}

	// ---------- RESET PASSWORD ----------
	public boolean resetPassword(String loginName, String backupAnswer, String newPassword) {
		if (loginName == null || backupAnswer == null || newPassword == null) {
			return false;
		}

		loginName = loginName.trim();
		backupAnswer = backupAnswer.trim();

		if (loginName.isEmpty() || backupAnswer.isEmpty()) {
			return false;
		}

		if (!isStrongPassword(newPassword)) {
			return false;
		}

		LoginProfileDTO dto = dao.findByLoginName(loginName);
		if (dto == null) {
			return false;
		}

		// simple case-insensitive match on backup answer
		if (!backupAnswer.equalsIgnoreCase(dto.getBackupAnswer())) {
			return false;
		}

		// ❗ FIX HERE: use loginName (String), not dto.getId()
		return dao.updatePassword(loginName, newPassword);
	}

	// ---------- PASSWORD RULES ----------
	private boolean isStrongPassword(String pwd) {
		if (pwd == null || pwd.length() < 8) {
			return false;
		}
		boolean hasUpper = false;
		boolean hasLower = false;
		boolean hasDigit = false;
		boolean hasSymbol = false;

		for (char c : pwd.toCharArray()) {
			if (Character.isUpperCase(c)) {
				hasUpper = true;
			} else if (Character.isLowerCase(c)) {
				hasLower = true;
			} else if (Character.isDigit(c)) {
				hasDigit = true;
			} else {
				hasSymbol = true; // anything non-alnum is treated as symbol
			}
		}
		return hasUpper && hasLower && hasDigit && hasSymbol;
	}
}