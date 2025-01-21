package com.compressor.inspecoes.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "INSPECAO")
public class Inspecao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codInspecao;

	@NotNull(message = "Data da inspeção é obrigatória")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate datInspecao;
	@NotNull(message = "Data de vencimento da inspeção é obrigatória")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate datVencimentoInspecao;
	private String desObservacoes;
	private Boolean logAtivoInativo;
	private boolean logRenovada;
	private Timestamp datInsercaoInspecao;
	private Timestamp datAlteracaoInspecao;

	@ManyToOne
	@JoinColumn(name = "COD_EMPRESA")
	private Empresa empresa;

	@ManyToOne
	@JoinColumn(name = "COD_SERVICO")
	private Servico servico;

	// Relacionamento OneToMany com InspecaoDocumento
	@OneToMany(mappedBy = "inspecao", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<InspecaoDocumento> documentos;

	public Inspecao() {
	}

	public Inspecao(int codInspecao, @NotNull(message = "Data da inspeção é obrigatória") LocalDate datInspecao,
			@NotNull(message = "Data de vencimento da inspeção é obrigatória") LocalDate datVencimentoInspecao,
			String desObservacoes, Boolean logAtivoInativo, boolean logRenovada, Timestamp datInsercaoInspecao,
			Timestamp datAlteracaoInspecao, Empresa empresa, Servico servico) {
		this.codInspecao = codInspecao;
		this.datInspecao = datInspecao;
		this.datVencimentoInspecao = datVencimentoInspecao;
		this.desObservacoes = desObservacoes;
		this.logAtivoInativo = logAtivoInativo;
		this.datInsercaoInspecao = datInsercaoInspecao;
		this.datAlteracaoInspecao = datAlteracaoInspecao;
		this.empresa = empresa;
		this.servico = servico;
	}

	// Getters e Setters
	public List<InspecaoDocumento> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<InspecaoDocumento> documentos) {
		this.documentos = documentos;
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

	public Boolean isLogAtivoInativo() {
		return logAtivoInativo;
	}

	public boolean isLogRenovada() {
		return logRenovada;
	}

	public boolean getLogRenovada() {
		return logRenovada;
	}

	public void setLogRenovada(boolean logRenovada) {
		this.logRenovada = logRenovada;
	}

	public Timestamp getDatInsercaoInspecao() {
		return datInsercaoInspecao;
	}

	public void setDatInsercaoInspecao(Timestamp datCadastroInspecao) {
		this.datInsercaoInspecao = datCadastroInspecao;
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
				+ ", logRenovada=" + logRenovada + ", datInsercaoInspecao=" + datInsercaoInspecao
				+ ", datAlteracaoInspecao=" + datAlteracaoInspecao + ", empresa=" + empresa.getCodEmpresa()
				+ ", servico=" + servico.getCodServico() + ", documentos=" + getDocumentos() + "]";
	}

}