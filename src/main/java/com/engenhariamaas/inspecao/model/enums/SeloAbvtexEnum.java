package com.engenhariamaas.inspecao.model.enums;

import java.util.Arrays;

public enum SeloAbvtexEnum {

	NAO_POSSUI("Não Possui"), 
	BRONZE("Bronze"), 
	PRATA("Prata"), 
	OURO("Ouro"); 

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
