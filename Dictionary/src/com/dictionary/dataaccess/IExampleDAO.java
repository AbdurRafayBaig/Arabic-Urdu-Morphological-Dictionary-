package com.dictionary.dataaccess;

import com.dictionary.dto.ExampleDTO;
import java.util.List;

public interface IExampleDAO {
	boolean addExample(ExampleDTO example);

	List<ExampleDTO> getExamplesByWordId(int wordId);
	
	boolean updateExample(ExampleDTO example);
	
	boolean deleteExample(int id);
}
