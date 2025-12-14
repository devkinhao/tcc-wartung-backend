package com.engenhariamaas.inspecao.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.engenhariamaas.inspecao.model.Inspecao;
import com.engenhariamaas.inspecao.model.InspecaoDocumento;

@Repository
public interface InspecaoDocumentoRepository extends JpaRepository<InspecaoDocumento, Integer> {
	
	// Método para buscar todos os documentos de uma inspeção
    List<InspecaoDocumento> findByInspecaoOrderByDatUploadArquivoDesc(Inspecao inspecao);
    
    boolean existsByInspecaoCodInspecao(int codInspecao);
}