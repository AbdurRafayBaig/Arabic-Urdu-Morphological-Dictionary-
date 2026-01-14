package com.dictionary.business;

import com.dictionary.dto.MetadataDTO;
import java.util.List;

public interface IMetadataBO {
	boolean addMetadata(MetadataDTO metadata);
	
	boolean updateMetadata(MetadataDTO metadata);
	
	boolean deleteMetadata(int wordId);

	List<MetadataDTO> getMetadataByWordId(int wordId);

	List<MetadataDTO> getAllMetadata();
}
