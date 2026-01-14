// com/dictionary/presentation/UiNavigation.java
package com.dictionary.presentation;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import com.dictionary.business.IBusinessFacade;

public final class UiNavigation {

	private UiNavigation() {
	}

	public static void logout(IBusinessFacade business, JFrame currentFrame) {
		if (currentFrame != null) {
			currentFrame.dispose();
		}

		SwingUtilities.invokeLater(() -> {
			LoginFrame login = new LoginFrame(business);
			login.setVisible(true);
		});
	}
}