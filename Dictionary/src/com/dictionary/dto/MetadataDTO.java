package com.dictionary.dto;

public class MetadataDTO {
	private int wordId;
	private String gender;
	private String number;
	private String grammaticalCase;
	private String verbForm;
	private String tense;
	private String transitivity;

	public MetadataDTO() {
	}

	public MetadataDTO(int wordId, String gender, String number, String grammaticalCase, String verbForm, String tense,
			String transitivity) {
		this.wordId = wordId;
		this.gender = gender;
		this.number = number;
		this.grammaticalCase = grammaticalCase;
		this.verbForm = verbForm;
		this.tense = tense;
		this.transitivity = transitivity;
	}

	public int getWordId() {
		return wordId;
	}

	public void setWordId(int wordId) {
		this.wordId = wordId;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getGrammaticalCase() {
		return grammaticalCase;
	}

	public void setGrammaticalCase(String grammaticalCase) {
		this.grammaticalCase = grammaticalCase;
	}

	public String getVerbForm() {
		return verbForm;
	}

	public void setVerbForm(String verbForm) {
		this.verbForm = verbForm;
	}

	public String getTense() {
		return tense;
	}

	public void setTense(String tense) {
		this.tense = tense;
	}

	public String getTransitivity() {
		return transitivity;
	}

	public void setTransitivity(String transitivity) {
		this.transitivity = transitivity;
	}

}
