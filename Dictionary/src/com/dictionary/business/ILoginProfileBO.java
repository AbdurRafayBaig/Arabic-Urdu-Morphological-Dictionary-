package com.dictionary.business;

public interface ILoginProfileBO {

	/**
	 * 
	 * 
	 * @author Abdur Rafay Baig
	 */
	// com/dictionary/business/ILoginProfileBO.java

	boolean login(String loginName, String password);

	boolean register(String loginName, String password, String backupAnswer);

	boolean resetPassword(String loginName, String backupAnswer, String newPassword);
}
