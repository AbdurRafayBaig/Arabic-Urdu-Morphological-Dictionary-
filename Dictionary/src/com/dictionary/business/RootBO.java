package com.dictionary.business;

import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.dto.RootDTO;
import java.util.List;

public class RootBO implements IRootBO {

	private final IDataAccessFacade dataAccess;

	public RootBO(IDataAccessFacade dataAccess) {
		this.dataAccess = dataAccess;
	}

	@Override
	public boolean addRoot(RootDTO root) {
		if (root == null || root.getRootLetters() == null || root.getRootLetters().isEmpty())
			return false;
		return dataAccess.addRoot(root);
	}

	@Override
	public boolean updateRoot(RootDTO root) {
		if (root == null || root.getRootLetters() == null)
			return false;
		return dataAccess.updateRoot(root);
	}

	@Override
	public boolean deleteRoot(int id) {
		if (id <= 0)
			return false;
		return dataAccess.deleteRoot(id);
	}

	@Override
	public RootDTO getRootById(int id) {
		return dataAccess.getRootById(id);
	}

	@Override
	public List<RootDTO> getAllRoots() {
		return dataAccess.getAllRoots();
	}
}
