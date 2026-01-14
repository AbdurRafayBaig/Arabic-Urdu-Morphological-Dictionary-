package com.dictionary.business;

import com.dictionary.dataaccess.IDataAccessFacade;
import com.dictionary.dto.MetadataDTO;
import java.util.List;

public class MetadataBO implements IMetadataBO {

	private final IDataAccessFacade dataAccess;

	public MetadataBO(IDataAccessFacade dataAccess) {
		this.dataAccess = dataAccess;
	}

	@Override
	public boolean addMetadata(MetadataDTO metadata) {
		if (metadata == null)
			return false;
		return dataAccess.addMetadata(metadata);
	}

	@Override
	public boolean updateMetadata(MetadataDTO metadata) {
		if (metadata == null)
			return false;
		return dataAccess.updateMetadata(metadata);
	}

	@Override
	public boolean deleteMetadata(int wordId) {
		if (wordId <= 0)
			return false;
		return dataAccess.deleteMetadata(wordId);
	}

	@Override
	public List<MetadataDTO> getMetadataByWordId(int wordId) {
		return dataAccess.getMetadataByWordId(wordId);
	}

	@Override
	public List<MetadataDTO> getAllMetadata() {
		return dataAccess.getAllMetadata();
	}
}
