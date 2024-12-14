package com.compressor.inspecoes.model.enums;

import java.util.Arrays;

public enum SeloAbvtexEnum {

	NAO_POSSUI("NÃO POSSUI"), 
	BRONZE("BRONZE"), 
	PRATA("PRATA"), 
	OURO("OURO"); 

	private final String displayValue;

	SeloAbvtexEnum(String displayValue) {
		this.displayValue = displayValue;
	}

	public String getDisplayValue() {
		return displayValue;
	}

	public static SeloAbvtexEnum fromDisplayValue(String displayValue) {
		return Arrays.stream(values()).filter(tipo -> tipo.displayValue.equalsIgnoreCase(displayValue)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Valor inválido: " + displayValue));
	}

}
