package com.compressor.inspecoes.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "SERVICO")
public class Servico {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codServico;

	@NotBlank(message = "Descrição do serviço é obrigatória")
	private String desServico;

	public Servico() {
	}

	public Servico(int codServico, @NotBlank(message = "Descrição do serviço é obrigatória") String desServico) {
		this.codServico = codServico;
		this.desServico = desServico;
	}

	public int getCodServico() {
		return codServico;
	}

	public void setCodServico(int codServico) {
		this.codServico = codServico;
	}

	public String getDesServico() {
		return desServico;
	}

	public void setDesServico(String desServico) {
		this.desServico = desServico;
	}

}
