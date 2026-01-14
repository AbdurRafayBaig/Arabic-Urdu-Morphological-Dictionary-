package com.dictionary.dataaccess;

import com.dictionary.dto.RootDTO;
import java.util.List;

public interface IRootDAO {
	boolean addRoot(RootDTO root);

	RootDTO getRootById(int rootId);

	List<RootDTO> getAllRoots();
	
	boolean updateRoot(RootDTO root);
	
	boolean deleteRoot(int id);
}
