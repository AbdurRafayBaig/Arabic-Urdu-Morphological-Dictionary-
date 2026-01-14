package com.dictionary.business;

import com.dictionary.dto.PrepositionMappingDTO;
import java.util.List;

public interface IPrepositionMappingBO {
	boolean addPrepositionMapping(PrepositionMappingDTO mapping);
	
	boolean updatePrepositionMapping(PrepositionMappingDTO mapping);
    boolean deletePrepositionMapping(int id);

	List<PrepositionMappingDTO> getMappingsByWordId(int wordId);
}
