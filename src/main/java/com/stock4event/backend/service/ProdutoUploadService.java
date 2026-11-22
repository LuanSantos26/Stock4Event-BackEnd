package com.stock4event.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class ProdutoUploadService {

    private static final Set<String> TIPOS_PERMITIDOS = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp",
            "image/heic", "image/heif", "application/octet-stream"
    );
    private static final long TAMANHO_MAX_BYTES = 10 * 1024 * 1024;

    @Value("${upload.dir:uploads/produtos}")
    private String uploadDir;

    public String salvarImagem(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo de imagem é obrigatório.");
        }

        if (file.getSize() > TAMANHO_MAX_BYTES) {
            throw new IllegalArgumentException("Imagem deve ter no máximo 10 MB.");
        }

        String contentType = file.getContentType();
        String nomeOriginal = file.getOriginalFilename();
        if (!tipoPermitido(contentType, nomeOriginal)) {
            throw new IllegalArgumentException("Formato de imagem não suportado. Use JPEG, PNG ou WebP.");
        }

        // Confere os primeiros bytes: só grava se for mesmo JPEG, PNG ou WebP.
        byte[] cabecalho;
        try (InputStream entrada = file.getInputStream()) {
            cabecalho = entrada.readNBytes(16);
        }
        String extensao = detectarFormato(cabecalho);
        if (extensao == null) {
            throw new IllegalArgumentException(
                    "O arquivo não é uma imagem válida. Envie uma foto em JPEG, PNG ou WebP.");
        }

        Path diretorio = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(diretorio);

        String nomeArquivo = UUID.randomUUID() + "." + extensao;
        Path destino = diretorio.resolve(nomeArquivo);
        Files.copy(file.getInputStream(), destino);

        return "/uploads/produtos/" + nomeArquivo;
    }

    private boolean tipoPermitido(String contentType, String nomeOriginal) {
        if (contentType != null && TIPOS_PERMITIDOS.contains(contentType)) {
            return true;
        }
        if (nomeOriginal == null) {
            return false;
        }
        String nome = nomeOriginal.toLowerCase();
        return nome.endsWith(".jpg") || nome.endsWith(".jpeg")
                || nome.endsWith(".png") || nome.endsWith(".webp")
                || nome.endsWith(".heic") || nome.endsWith(".heif");
    }

    /**
     * Formato da imagem pelos primeiros bytes (assinatura do arquivo), ou null se não for imagem
     * aceita. HEIC fica de fora: o app já converte para JPEG antes de enviar.
     */
    public static String detectarFormato(byte[] b) {
        if (b == null) return null;
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
