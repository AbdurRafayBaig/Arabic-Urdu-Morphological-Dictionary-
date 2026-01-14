package com.dictionary.business;

import com.dictionary.dto.ExampleDTO;
import java.util.List;

public interface IExampleBO {
	boolean addExample(ExampleDTO example);
	boolean updateExample(ExampleDTO example);
    boolean deleteExample(int id);
	List<ExampleDTO> getExamplesByWordId(int wordId);
}
