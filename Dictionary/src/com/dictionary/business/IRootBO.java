package com.dictionary.business;

import com.dictionary.dto.RootDTO;
import java.util.List;

public interface IRootBO {
	boolean addRoot(RootDTO root);
	
	boolean updateRoot(RootDTO root);
	
    boolean deleteRoot(int id);
    
	RootDTO getRootById(int id);

	List<RootDTO> getAllRoots();
}
