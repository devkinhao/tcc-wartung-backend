package com.engenhariamaas.inspecao.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.engenhariamaas.inspecao.model.enums.SeloAbvtexEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EMPRESA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Empresa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int codEmpresa;

	private String nomFantasia;

	@NotBlank(message = "Razão Social é obrigatória")
	private String nomRazaoSocial;

	@NotBlank(message = "CNPJ é obrigatório")
	@Pattern(regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}", message = "CNPJ inválido")
	@Column(unique = true)
	private String numCnpjCliente;

	@NotBlank(message = "Logradouro é obrigatório")
	private String desLogradouro;

	private String desComplemento;

	private String nomBairro;

	private String numResidencia;

	private String numCep;

	private String numTelefone;

	private String numCelular;

	private String desEmail;

	private Boolean logCliente;

	@Enumerated(EnumType.STRING)
	private SeloAbvtexEnum tipSeloAbvtex;

	private Timestamp datInsercaoEmpresa;

	private Timestamp datAlteracaoEmpresa;

	@Transient // Marca este campo para não ser persistido no banco de dados
	private LocalDate menorDataVencimento;

	@Transient
	private int numeroInspecoesAtivas;

	@ManyToOne
	@JoinColumn(name = "COD_CIDADE")
	private Cidade cidade;

	@OneToMany(mappedBy = "empresa", cascade = CascadeType.PERSIST, orphanRemoval = false)
	private List<Inspecao> inspecoes;

	public String formatarDatas(LocalDate data) {
		if (data != null) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			return data.format(formatter);
		}
		return null;
	}

	@Override
	public String toString() {
		return "Empresa [codEmpresa=" + codEmpresa + ", nomFantasia=" + nomFantasia + ", nomRazaoSocial="
				+ nomRazaoSocial + ", numCnpjCliente=" + numCnpjCliente + ", desLogradouro=" + desLogradouro
				+ ", desComplemento=" + desComplemento + ", nomBairro=" + nomBairro + ", numResidencia=" + numResidencia
				+ ", numCep=" + numCep + ", numTelefone=" + numTelefone + ", numCelular=" + numCelular + ", desEmail="
				+ desEmail + ", logCliente=" + logCliente
				+ ", tipSeloAbvtex=" + tipSeloAbvtex.getDisplayValue() + ", datInsercaoEmpresa=" + datInsercaoEmpresa
				+ ", datAlteracaoEmpresa=" + datAlteracaoEmpresa + ", cidade=" + cidade.getNomCidade() + " - " + cidade.getSigUf() + "]";
	}

}
