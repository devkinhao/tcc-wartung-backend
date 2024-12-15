package com.compressor.inspecoes.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CIDADE")
public class Cidade {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codCidade;

	private String nomCidade;
	private String sigUf;

	public Cidade() {
	}

	public Cidade(int codCidade, String nomCidade, String sigUf) {
		this.codCidade = codCidade;
		this.nomCidade = nomCidade;
		this.sigUf = sigUf;
	}

	// Getters and Setters

	public int getCodCidade() {
		return codCidade;
	}

	public void setCodCidade(int codCidade) {
		this.codCidade = codCidade;
	}

	public String getNomCidade() {
		return nomCidade;
	}

	public void setNomCidade(String nomCidade) {
		this.nomCidade = nomCidade;
	}

	public String getSigUf() {
		return sigUf;
	}

	public void setSigUf(String sigUf) {
		this.sigUf = sigUf;
	}
}
