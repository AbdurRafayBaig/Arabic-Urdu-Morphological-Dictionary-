package com.dictionary.dto;

public class PatternDTO {

	private int id;
	private String template;

	public PatternDTO() {
	}

	public PatternDTO(int id, String template) {
		this.id = id;
		this.template = template;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTemplate() {
		return template;
	}

	public void setTemplate(String template) {
		this.template = template;
	}

	@Override
	public String toString() {
		return template;
	}
}
