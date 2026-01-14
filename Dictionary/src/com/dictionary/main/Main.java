
package com.dictionary.main;

import javax.swing.SwingUtilities;

import com.dictionary.business.BusinessFacade;
import com.dictionary.business.IBusinessFacade;
import com.dictionary.dataaccess.DataAccessFacade;
import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.presentation.LoginFrame;

public class Main {
	
	public static void main(String[] args) {

		IDataAccessFacade dataAccess = new DataAccessFacade();
		IBusinessFacade business = new BusinessFacade(dataAccess);

		SwingUtilities.invokeLater(() -> {
			LoginFrame login = new LoginFrame(business);
			login.setVisible(true);
		});
	}
}