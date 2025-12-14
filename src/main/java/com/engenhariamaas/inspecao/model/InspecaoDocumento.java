package com.engenhariamaas.inspecao.model;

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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "INSPECAO_DOCUMENTO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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

	private Timestamp datUploadArquivo;

	@ManyToOne
	@JoinColumn(name = "COD_INSPECAO")
	private Inspecao inspecao;

}