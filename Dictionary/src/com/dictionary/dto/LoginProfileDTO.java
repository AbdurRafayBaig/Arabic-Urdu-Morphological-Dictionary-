// com/dictionary/dto/LoginProfileDTO.java
package com.dictionary.dto;

public class LoginProfileDTO {

	private int id;
	private String loginName;
	private String password;
	private String backupAnswer;

	public LoginProfileDTO() {
	}

	public LoginProfileDTO(int id, String loginName, String password, String backupAnswer) {
		this.id = id;
		this.loginName = loginName;
		this.password = password;
		this.backupAnswer = backupAnswer;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getLoginName() {
		return loginName;
	}

	public void setLoginName(String loginName) {
		this.loginName = loginName;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getBackupAnswer() {
		return backupAnswer;
	}

	public void setBackupAnswer(String backupAnswer) {
		this.backupAnswer = backupAnswer;
	}
}