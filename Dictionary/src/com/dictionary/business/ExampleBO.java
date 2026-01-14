package com.dictionary.business;

import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.dto.ExampleDTO;
import java.util.List;

public class ExampleBO implements IExampleBO {

	private final IDataAccessFacade dataAccess;

	public ExampleBO(IDataAccessFacade dataAccess) {
		this.dataAccess = dataAccess;
	}

	@Override
	public boolean addExample(ExampleDTO example) {
		if (example == null)
			return false;
		return dataAccess.addExample(example);
	}

	@Override
	public boolean updateExample(ExampleDTO example) {
		if (example == null)
			return false;
		return dataAccess.updateExample(example);
	}

	@Override
	public boolean deleteExample(int id) {
		if (id <= 0)
			return false;
		return dataAccess.deleteExample(id);
	}

	@Override
	public List<ExampleDTO> getExamplesByWordId(int wordId) {
		return dataAccess.getExamplesByWordId(wordId);
	}
}
