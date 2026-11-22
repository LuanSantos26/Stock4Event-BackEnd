package com.stock4event.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProdutoUploadServiceTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10, 'J', 'F', 'I', 'F', 0};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0x0D};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 'V', 'P', '8', ' '};
    private static final byte[] HEIC = {0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'h', 'e', 'i', 'c', 0, 0, 0, 0};

    @Test
    void reconheceJpegPngEWebpPelosBytes() {
        assertEquals("jpg", ProdutoUploadService.detectarFormato(JPEG));
        assertEquals("png", ProdutoUploadService.detectarFormato(PNG));
        assertEquals("webp", ProdutoUploadService.detectarFormato(WEBP));
    }

    @Test
    void recusaTextoHeicEArquivoVazio() {
        assertNull(ProdutoUploadService.detectarFormato("fakeimagecontent".getBytes(StandardCharsets.UTF_8)));
        assertNull(ProdutoUploadService.detectarFormato(HEIC));
        assertNull(ProdutoUploadService.detectarFormato(new byte[0]));
        assertNull(ProdutoUploadService.detectarFormato(null));
    }

    @Test
    void salvaAFotoComAExtensaoDoConteudo(@TempDir Path pasta) throws Exception {
        ProdutoUploadService servico = servico(pasta);
        String url = servico.salvarImagem(new MockMultipartFile("file", "foto.jpg", "image/jpeg", PNG));
        assertTrue(url.startsWith("/uploads/produtos/") && url.endsWith(".png"), url);
        assertTrue(Files.exists(pasta.resolve("produtos").resolve(url.substring("/uploads/produtos/".length()))));
    }

    @Test
    void naoGravaArquivoQueNaoEImagem(@TempDir Path pasta) throws Exception {
        ProdutoUploadService servico = servico(pasta);
        MockMultipartFile falso = new MockMultipartFile("file", "foto.jpg", "image/jpeg",
                "fakeimagecontent".getBytes(StandardCharsets.UTF_8));
        assertThrows(IllegalArgumentException.class, () -> servico.salvarImagem(falso));
        Path produtos = pasta.resolve("produtos");
        assertTrue(!Files.exists(produtos) || Files.list(produtos).findAny().isEmpty());
    }

    private static ProdutoUploadService servico(Path pasta) {
        ProdutoUploadService servico = new ProdutoUploadService();
        ReflectionTestUtils.setField(servico, "uploadDir", pasta.resolve("produtos").toString());
        return servico;
    }
}
