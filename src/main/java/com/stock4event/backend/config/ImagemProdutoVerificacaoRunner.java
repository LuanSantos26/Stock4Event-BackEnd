package com.stock4event.backend.config;

import com.stock4event.backend.entity.Produto;
import com.stock4event.backend.repository.ProdutoRepository;
import com.stock4event.backend.service.ProdutoUploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Confere, ao subir a API, se a foto de cada produto existe e é mesmo uma imagem.
 *
 * Foto sem arquivo só gera um aviso no console (pode ser a API rodando de outra pasta). Arquivo
 * que não é imagem (ex.: os de teste com o texto "fakeimagecontent") sai do produto, e o app
 * mostra as iniciais no lugar de uma imagem quebrada.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class ImagemProdutoVerificacaoRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ImagemProdutoVerificacaoRunner.class);
    private static final String PREFIXO = "/uploads/";

    private final ProdutoRepository produtoRepository;

    @Value("${upload.dir:uploads/produtos}")
    private String uploadDir;

    public ImagemProdutoVerificacaoRunner(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Path raizUploads = Paths.get(uploadDir).toAbsolutePath().normalize().getParent();
        int semArquivo = 0;
        int invalidas = 0;
        for (Produto produto : produtoRepository.findAll()) {
            String url = produto.getImagemUrl();
            if (url == null || !url.startsWith(PREFIXO)) continue;

            byte[] cabecalho = lerCabecalho(raizUploads, url.substring(PREFIXO.length()));
            if (cabecalho == null) {
                semArquivo++;
                log.warn("Foto não encontrada para o produto {} ({}): {}", produto.getCodigo(), produto.getNome(), url);
            } else if (ProdutoUploadService.detectarFormato(cabecalho) == null) {
                invalidas++;
                log.warn("Arquivo que não é imagem removido do produto {} ({}): {}",
                        produto.getCodigo(), produto.getNome(), url);
                produto.setImagemUrl(null);
                produtoRepository.save(produto);
            }
        }
        if (semArquivo + invalidas > 0) {
            log.warn("Verificação das fotos: {} sem arquivo, {} que não eram imagem.", semArquivo, invalidas);
        } else {
            log.info("Verificação das fotos: todas as fotos de produto existem e são imagens válidas.");
        }
    }

    /** Primeiros bytes do arquivo: na pasta de uploads do app ou nas fotos do catálogo (static/uploads). */
    private byte[] lerCabecalho(Path raizUploads, String relativo) {
        if (raizUploads != null) {
            Path arquivo = raizUploads.resolve(relativo).normalize();
            if (arquivo.startsWith(raizUploads) && Files.isRegularFile(arquivo)) {
                try (InputStream entrada = Files.newInputStream(arquivo)) {
                    return entrada.readNBytes(16);
                } catch (IOException e) {
                    return null;
                }
            }
        }
        ClassPathResource recurso = new ClassPathResource("static/uploads/" + relativo);
        if (recurso.exists()) {
            try (InputStream entrada = recurso.getInputStream()) {
                return entrada.readNBytes(16);
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }
}
