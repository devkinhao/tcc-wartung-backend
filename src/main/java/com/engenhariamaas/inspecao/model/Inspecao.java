package com.engenhariamaas.inspecao.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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