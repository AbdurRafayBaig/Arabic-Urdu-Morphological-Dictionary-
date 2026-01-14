package com.dictionary.dataaccess;

import com.dictionary.dto.MetadataDTO;
import java.util.List;

public interface IMetadataDAO {
	boolean addMetadata(MetadataDTO metadata);

	List<MetadataDTO> getMetadataByWordId(int wordId);

	List<MetadataDTO> getAllMetadata();
	
	 boolean updateMetadata(MetadataDTO metadata);
	 
	 boolean deleteMetadata(int wordId);
	
}
