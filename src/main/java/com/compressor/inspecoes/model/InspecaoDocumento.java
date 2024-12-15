package com.compressor.inspecoes.model;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "INSPECAO_DOCUMENTO")
public class InspecaoDocumento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codDocumento;

	@NotBlank(message = "Descrição do documento é obrigatória")
	private String desDocumento;

	@NotBlank(message = "Nome do documento é obrigatório")
	private String nomDocumento;

	@NotNull(message = "Tamanho do documento é obrigatório")
	private int tamDocumento;

	@NotNull(message = "Conteúdo do documento é obrigatório")
	@Column(name = "CON_DOCUMENTO", columnDefinition = "bytea")
	private byte[] conDocumento;

	@NotNull
	private Timestamp datUploadArquivo;

	@ManyToOne
	@JoinColumn(name = "COD_INSPECAO")
	private Inspecao inspecao;

	public InspecaoDocumento() {
	}

	public InspecaoDocumento(int codDocumento,
			@NotBlank(message = "Descrição do documento é obrigatória") String desDocumento,
			@NotBlank(message = "Nome do documento é obrigatório") String nomDocumento,
			@NotNull(message = "Tamanho do documento é obrigatório") int tamDocumento,
			@NotNull(message = "Conteúdo do documento é obrigatório") byte[] conDocumento,
			@NotNull Timestamp datUploadArquivo, Inspecao inspecao) {
		this.codDocumento = codDocumento;
		this.desDocumento = desDocumento;
		this.nomDocumento = nomDocumento;
		this.tamDocumento = tamDocumento;
		this.conDocumento = conDocumento;
		this.datUploadArquivo = datUploadArquivo;
		this.inspecao = inspecao;
	}

	public int getCodDocumento() {
		return codDocumento;
	}

	public void setCodDocumento(int codDocumento) {
		this.codDocumento = codDocumento;
	}

	public String getDesDocumento() {
		return desDocumento;
	}

	public void setDesDocumento(String desDocumento) {
		this.desDocumento = desDocumento;
	}

	public String getNomDocumento() {
		return nomDocumento;
	}

	public void setNomDocumento(String nomDocumento) {
		this.nomDocumento = nomDocumento;
	}

	public int getTamDocumento() {
		return tamDocumento;
	}

	public void setTamDocumento(int tamDocumento) {
		this.tamDocumento = tamDocumento;
	}

	public byte[] getConDocumento() {
		return conDocumento;
	}

	public void setConDocumento(byte[] conDocumento) {
		this.conDocumento = conDocumento;
	}

	public Timestamp getDatUploadArquivo() {
		return datUploadArquivo;
	}

	public void setDatUploadArquivo(Timestamp datUploadArquivo) {
		this.datUploadArquivo = datUploadArquivo;
	}

	public Inspecao getInspecao() {
		return inspecao;
	}

	public void setInspecao(Inspecao inspecao) {
		this.inspecao = inspecao;
	}

}