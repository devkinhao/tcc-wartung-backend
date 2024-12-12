package com.compressor.inspecoes.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.compressor.inspecoes.model.Empresa;
import com.compressor.inspecoes.repositories.EmpresaRepository;

@Service
@Transactional
public class EmpresaService {

	@Autowired
	private EmpresaRepository empresaRepository;

	public List<Empresa> getAllEmpresas() {
		return empresaRepository.findAllByOrderByCodEmpresaAsc();
	}

	public Empresa getEmpresaById(int id) {
		return empresaRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Empresa não encontrada: " + id));
	}

	public void saveEmpresa(Empresa empresa) {
		empresaRepository.save(empresa);
	}

	public void deleteEmpresa(int id) {
		empresaRepository.deleteById(id);
	}

	// Métodos auxiliares

	public LocalDate convertStringToLocalDate(String dateString) {
		// Define o padrão do formato da string de entrada
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		try {
			// Faz a conversão para LocalDate
			return LocalDate.parse(dateString, formatter);
		} catch (DateTimeParseException e) {
			// Lida com erros caso a string não esteja no formato esperado
			System.err.println("Formato de data inválido: " + dateString);
			return null; // Retorna null ou lance uma exceção, dependendo da necessidade
		}
	}

	// Valida se a data da próxima inspeção é inferior a data da última inspeção
	public void validarDatas(Empresa empresa) {
		if (empresa.getDatProximaInspecao() != null && empresa.getDatUltimaInspecao() != null) {
			if (empresa.getDatProximaInspecao().isBefore(empresa.getDatUltimaInspecao())) {
				throw new IllegalArgumentException(
						"A data de vencimento deve ser maior que a data da última inspeção.");
			}
		}
	}

}
