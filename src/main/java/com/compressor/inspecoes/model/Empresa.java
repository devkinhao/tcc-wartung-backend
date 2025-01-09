package com.compressor.inspecoes.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.compressor.inspecoes.model.enums.SeloAbvtexEnum;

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

@Entity
@Table(name = "EMPRESA")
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
	private boolean logCliente;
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

	public Empresa() {
	}

	public Empresa(int codEmpresa, String nomFantasia,
			@NotBlank(message = "Razão Social é obrigatória") String nomRazaoSocial,
			@NotBlank(message = "CNPJ é obrigatório") @Pattern(regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}", message = "CNPJ inválido") String numCnpjCliente,
			@NotBlank(message = "Logradouro é obrigatório") String desLogradouro, String desComplemento,
			String nomBairro, String numResidencia, String numCep, String numTelefone, String numCelular,
			String desEmail, boolean logCliente, SeloAbvtexEnum tipSeloAbvtex, Timestamp datInsercaoEmpresa,
			Timestamp datAlteracaoEmpresa, Cidade cidade) {
		this.codEmpresa = codEmpresa;
		this.nomFantasia = nomFantasia;
		this.nomRazaoSocial = nomRazaoSocial;
		this.numCnpjCliente = numCnpjCliente;
		this.desLogradouro = desLogradouro;
		this.desComplemento = desComplemento;
		this.nomBairro = nomBairro;
		this.numResidencia = numResidencia;
		this.numCep = numCep;
		this.numTelefone = numTelefone;
		this.numCelular = numCelular;
		this.desEmail = desEmail;
		this.logCliente = logCliente;
		this.tipSeloAbvtex = tipSeloAbvtex;
		this.datInsercaoEmpresa = datInsercaoEmpresa;
		this.datAlteracaoEmpresa = datAlteracaoEmpresa;
		this.cidade = cidade;
	}

	// Getters and Setters

	public int getCodEmpresa() {
		return codEmpresa;
	}

	public void setCodEmpresa(int codEmpresa) {
		this.codEmpresa = codEmpresa;
	}

	public String getNomFantasia() {
		return nomFantasia;
	}

	public void setNomFantasia(String nomFantasia) {
		this.nomFantasia = nomFantasia;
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

	public String getDesLogradouro() {
		return desLogradouro;
	}

	public void setDesLogradouro(String desLogradouro) {
		this.desLogradouro = desLogradouro;
	}

	public String getDesComplemento() {
		return desComplemento;
	}

	public void setDesComplemento(String desComplemento) {
		this.desComplemento = desComplemento;
	}

	public String getNomBairro() {
		return nomBairro;
	}

	public void setNomBairro(String nomBairro) {
		this.nomBairro = nomBairro;
	}

	public String getNumResidencia() {
		return numResidencia;
	}

	public void setNumResidencia(String numResidencia) {
		this.numResidencia = numResidencia;
	}

	public String getNumCep() {
		return numCep;
	}

	public void setNumCep(String numCep) {
		this.numCep = numCep;
	}

	public String getNumTelefone() {
		return numTelefone;
	}

	public void setNumTelefone(String numTelefone) {
		this.numTelefone = numTelefone;
	}

	public String getNumCelular() {
		return numCelular;
	}

	public void setNumCelular(String numCelular) {
		this.numCelular = numCelular;
	}

	public String getDesEmail() {
		return desEmail;
	}

	public void setDesEmail(String desEmail) {
		this.desEmail = desEmail;
	}

	public boolean getLogCliente() {
		return logCliente;
	}

	public void setLogCliente(boolean logCliente) {
		this.logCliente = logCliente;
	}

	public SeloAbvtexEnum getTipSeloAbvtex() {
		return tipSeloAbvtex;
	}

	public void setTipSeloAbvtex(SeloAbvtexEnum tipSeloAbvtex) {
		this.tipSeloAbvtex = tipSeloAbvtex;
	}

	public Timestamp getDatInsercaoEmpresa() {
		return datInsercaoEmpresa;
	}

	public void setDatInsercaoEmpresa(Timestamp datInsercaoEmpresa) {
		this.datInsercaoEmpresa = datInsercaoEmpresa;
	}

	public Timestamp getDatAlteracaoEmpresa() {
		return datAlteracaoEmpresa;
	}

	public void setDatAlteracaoEmpresa(Timestamp datAlteracaoEmpresa) {
		this.datAlteracaoEmpresa = datAlteracaoEmpresa;
	}

	public Cidade getCidade() {
		return cidade;
	}

	public void setCidade(Cidade cidade) {
		this.cidade = cidade;
	}

	public List<Inspecao> getInspecoes() {
		return inspecoes;
	}

	public LocalDate getMenorDataVencimento() {
		return menorDataVencimento;
	}

	public String formatarDatas(LocalDate data) {
		if (data != null) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			return data.format(formatter);
		}
		return null;
	}

	public void setMenorDataVencimento(LocalDate menorDataVencimento) {
		this.menorDataVencimento = menorDataVencimento;
	}

	public int getNumeroInspecoesAtivas() {
		return numeroInspecoesAtivas;
	}

	public void setNumeroInspecoesAtivas(int numeroInspecoesAtivas) {
		this.numeroInspecoesAtivas = numeroInspecoesAtivas;
	}

	@Override
	public String toString() {
		return "Empresa [codEmpresa=" + codEmpresa + ", nomFantasia=" + nomFantasia + ", nomRazaoSocial="
				+ nomRazaoSocial + ", numCnpjCliente=" + numCnpjCliente + ", desLogradouro=" + desLogradouro
				+ ", desComplemento=" + desComplemento + ", nomBairro=" + nomBairro + ", numResidencia=" + numResidencia
				+ ", numCep=" + numCep + ", numTelefone=" + numTelefone + ", numCelular=" + numCelular + ", desEmail="
				+ desEmail + ", logCliente=" + logCliente + ", datUltimaInspecao=" + ", datProximaInspecao="
				+ ", tipSeloAbvtex=" + tipSeloAbvtex.getDisplayValue() + ", datInsercaoEmpresa=" + datInsercaoEmpresa
				+ ", datAlteracaoEmpresa=" + datAlteracaoEmpresa + ", cidade=" + cidade.getNomCidade() + " - " + cidade.getSigUf() + "]";
	}

}
