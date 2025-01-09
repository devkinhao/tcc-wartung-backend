package com.compressor.inspecoes.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "INSPECAO")
public class Inspecao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codInspecao;

	@NotNull(message = "Data da inspeção é obrigatória")
	private LocalDate datInspecao;

	@NotNull(message = "Data de vencimento da inspeção é obrigatória")
	private LocalDate datVencimentoInspecao;

	private String desObservacoes;

	private boolean logAtivoInativo;

	@NotNull
	private Timestamp datCadastroInspecao;

	private Timestamp datAlteracaoInspecao;

	@ManyToOne
	@JoinColumn(name = "COD_EMPRESA")
	private Empresa empresa;

	@ManyToOne
	@JoinColumn(name = "COD_SERVICO")
	private Servico servico;

	public Inspecao() {
	}

	public Inspecao(int codInspecao, @NotNull(message = "Data da inspeção é obrigatória") LocalDate datInspecao,
			@NotNull(message = "Data de vencimento da inspeção é obrigatória") LocalDate datVencimentoInspecao,
			String desObservacoes, Boolean logAtivoInativo, @NotNull Timestamp datCadastroInspecao,
			@NotNull Timestamp datAlteracaoInspecao, Empresa empresa, Servico servico) {
		this.codInspecao = codInspecao;
		this.datInspecao = datInspecao;
		this.datVencimentoInspecao = datVencimentoInspecao;
		this.desObservacoes = desObservacoes;
		this.logAtivoInativo = logAtivoInativo;
		this.datCadastroInspecao = datCadastroInspecao;
		this.datAlteracaoInspecao = datAlteracaoInspecao;
		this.empresa = empresa;
		this.servico = servico;
	}

	public int getCodInspecao() {
		return codInspecao;
	}

	public void setCodInspecao(int codInspecao) {
		this.codInspecao = codInspecao;
	}

	public LocalDate getDatInspecao() {
		return datInspecao;
	}

	public void setDatInspecao(LocalDate datInspecao) {
		this.datInspecao = datInspecao;
	}

	public LocalDate getDatVencimentoInspecao() {
		return datVencimentoInspecao;
	}

	public void setDatVencimentoInspecao(LocalDate datVencimentoInspecao) {
		this.datVencimentoInspecao = datVencimentoInspecao;
	}

	public String getDesObservacoes() {
		return desObservacoes;
	}

	public void setDesObservacoes(String desObservacoes) {
		this.desObservacoes = desObservacoes;
	}

	public Boolean getLogAtivoInativo() {
		return logAtivoInativo;
	}

	public void setLogAtivoInativo(Boolean logAtivoInativo) {
		this.logAtivoInativo = logAtivoInativo;
	}

	public boolean isLogAtivoInativo() {
	    return logAtivoInativo;
	}

	public Timestamp getDatCadastroInspecao() {
		return datCadastroInspecao;
	}

	public void setDatCadastroInspecao(Timestamp datCadastroInspecao) {
		this.datCadastroInspecao = datCadastroInspecao;
	}

	public Timestamp getDatAlteracaoInspecao() {
		return datAlteracaoInspecao;
	}

	public void setDatAlteracaoInspecao(Timestamp datAlteracaoInspecao) {
		this.datAlteracaoInspecao = datAlteracaoInspecao;
	}

	public Empresa getEmpresa() {
		return empresa;
	}

	public void setEmpresa(Empresa empresa) {
		this.empresa = empresa;
	}

	public Servico getServico() {
		return servico;
	}

	public void setServico(Servico servico) {
		this.servico = servico;
	}
	
	public String formatarDatas(LocalDate data) {
		if (data != null) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			return data.format(formatter);
		}
		return null;
	}

	@Override
	public String toString() {
		return "Inspecao [codInspecao=" + codInspecao + ", datInspecao=" + datInspecao + ", datVencimentoInspecao="
				+ datVencimentoInspecao + ", desObservacoes=" + desObservacoes + ", logAtivoInativo=" + logAtivoInativo
				+ ", datCadastroInspecao=" + datCadastroInspecao + ", datAlteracaoInspecao=" + datAlteracaoInspecao
				+ ", empresa=" + empresa.getNomRazaoSocial() + ", servico=" + servico.getDesServico() + "]";
	}
	
	

}