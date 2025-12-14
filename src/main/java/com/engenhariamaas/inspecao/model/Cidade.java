package com.engenhariamaas.inspecao.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CIDADE")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Cidade {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codCidade;

	private String nomCidade;

	@Column(unique = true)
	private int codIbge;

	private String sigUf;
}
