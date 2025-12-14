package com.engenhariamaas.inspecao.dtos;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.engenhariamaas.inspecao.model.enums.SeloAbvtexEnum;

public class EmpresaComDadosDTO {

	private Integer codEmpresa;
	private String nomRazaoSocial;
	private String numCnpjCliente;
	private String nomCidade;
	private Boolean logCliente;
	private SeloAbvtexEnum tipSeloAbvtex;
	private LocalDate menorDataVencimento;
	private Long totalInspecoesAtivas;

	public EmpresaComDadosDTO(Integer codEmpresa, String nomRazaoSocial, String numCnpjCliente, String nomCidade,
			Boolean logCliente, SeloAbvtexEnum tipSeloAbvtex, LocalDate menorDataVencimento, Long totalInspecoesAtivas) {
		this.codEmpresa = codEmpresa;
		this.nomRazaoSocial = nomRazaoSocial;
		this.numCnpjCliente = numCnpjCliente;
		this.nomCidade = nomCidade;
		this.logCliente = logCliente;
		this.tipSeloAbvtex = tipSeloAbvtex;
		this.menorDataVencimento = menorDataVencimento;
		this.totalInspecoesAtivas = totalInspecoesAtivas;
	}

	public Integer getCodEmpresa() {
		return codEmpresa;
	}

	public void setCodEmpresa(Integer codEmpresa) {
		this.codEmpresa = codEmpresa;
	}

	public String getNomRazaoSocial() {
		return nomRazaoSocial;
	}

	public void setNomRazaoSocial(String nomRazaoSocial) {
		this.nomRazaoSocial = nomRazaoSocial;
	}

	public String getNumCnpjCliente() {
		return numCnpjCliente;
	}

	public void setNumCnpjCliente(String numCnpjCliente) {
		this.numCnpjCliente = numCnpjCliente;
	}

	public String getNomCidade() {
		return nomCidade;
	}

	public void setNomCidade(String nomCidade) {
		this.nomCidade = nomCidade;
	}
	
	public Boolean getLogCliente() {
		return logCliente;
	}

	public void setLogCliente(Boolean logCliente) {
		this.logCliente = logCliente;
	}

	public SeloAbvtexEnum getTipSeloAbvtex() {
		return tipSeloAbvtex;
	}

	public void setTipSeloAbvtex(SeloAbvtexEnum tipSeloAbvtex) {
		this.tipSeloAbvtex = tipSeloAbvtex;
	}

	public LocalDate getMenorDataVencimento() {
		return menorDataVencimento;
	}

	public void setMenorDataVencimento(LocalDate menorDataVencimento) {
		this.menorDataVencimento = menorDataVencimento;
	}

	public Long getTotalInspecoesAtivas() {
		return totalInspecoesAtivas;
	}

	public void setTotalInspecoesAtivas(Long totalInspecoesAtivas) {
		this.totalInspecoesAtivas = totalInspecoesAtivas;
	}
	
	public String formatarDatas(LocalDate data) {
		if (data != null) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			return data.format(formatter);
		}
		return null;
	}

}
