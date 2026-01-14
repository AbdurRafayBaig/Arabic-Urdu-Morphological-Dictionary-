package com.dictionary.dataaccess;

import com.dictionary.dto.PrepositionMappingDTO;
import java.util.List;

public interface IPrepositionMappingDAO {
	boolean addMapping(PrepositionMappingDTO mapping);

	List<PrepositionMappingDTO> getMappingsByWordId(int wordId);
	
	boolean updateMapping(PrepositionMappingDTO mapping);
	
	boolean deleteMapping(int id);
}
