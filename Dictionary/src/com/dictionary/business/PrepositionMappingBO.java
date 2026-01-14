package com.dictionary.business;

import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.dto.PrepositionMappingDTO;
import java.util.List;

public class PrepositionMappingBO implements IPrepositionMappingBO {

	private final IDataAccessFacade dataAccess;

	public PrepositionMappingBO(IDataAccessFacade dataAccess) {
		this.dataAccess = dataAccess;
	}

	@Override
	public boolean addPrepositionMapping(PrepositionMappingDTO mapping) {
		if (mapping == null)
			return false;
		return dataAccess.addMapping(mapping);
	}

	@Override
	public boolean updatePrepositionMapping(PrepositionMappingDTO mapping) {
		if (mapping == null)
			return false;
		return dataAccess.updateMapping(mapping);
	}

	@Override
	public boolean deletePrepositionMapping(int id) {
		if (id <= 0)
			return false;
		return dataAccess.deleteMapping(id);
	}

	@Override
	public List<PrepositionMappingDTO> getMappingsByWordId(int wordId) {
		return dataAccess.getMappingsByWordId(wordId);
	}
}
