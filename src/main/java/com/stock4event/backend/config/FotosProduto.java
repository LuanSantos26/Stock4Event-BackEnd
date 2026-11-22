package com.stock4event.backend.config;

import java.util.Set;
import java.util.regex.Pattern;

/** Regras sobre as fotos dos produtos usadas pelos runners de dados iniciais. */
final class FotosProduto {

    /** Nome que o upload do app dá ao arquivo: um UUID com extensão de imagem. */
    private static final Pattern UPLOAD_DO_APP = Pattern.compile(
            "^/uploads/produtos/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|jpeg|png|webp)$");

    /**
     * Fotos enviadas pelo app em 19/11/2026 para os 20 produtos do catálogo de bebidas, mais dois
     * arquivos de teste que não são imagem. As corretas viraram fotos oficiais (static/uploads/produtos);
     * onde uma delas estiver presa a um produto do catálogo, o CatalogoBebidasSeedRunner troca pela
     * foto oficial certa daquele produto. Uploads novos não entram aqui e nunca são trocados.
     */
    static final Set<String> LOTE_SUBSTITUIDO = Set.of(
            "/uploads/produtos/f1e9434a-23ad-43bf-b399-3204862c13dd.jpg",
            "/uploads/produtos/aa4473a1-af38-4e02-aeeb-649ddd643252.jpg",
            "/uploads/produtos/b6d67d3f-0987-4e96-9a06-ec4d7477acf6.jpg",
            "/uploads/produtos/512f6484-ce6e-449f-9ed7-9b8456938a86.jpg",
            "/uploads/produtos/5bccdb66-95b0-42c2-a6ff-a601e249da11.jpg",
            "/uploads/produtos/88a6fcfb-6dcc-4c2a-90cb-93a6e6a502cb.jpg",
            "/uploads/produtos/969dd3b3-fa65-42e2-b582-7ec4bd045fde.jpg",
            "/uploads/produtos/4ac554de-8d4c-4f48-a005-61fb004072f9.jpg",
            "/uploads/produtos/5f3b255f-76c1-47a3-be5c-ba53e845415d.jpg",
            "/uploads/produtos/ce2d71dc-6aee-4031-8d87-ca8faf581b1a.jpg",
            "/uploads/produtos/711fef15-a423-49f1-8498-1edf916467b5.jpg",
            "/uploads/produtos/3d04858e-0dfb-43c6-8c9e-c566abc92349.jpg",
            "/uploads/produtos/1788e1ff-74a7-4f2f-ba4f-a563d0eb8285.jpg",
            "/uploads/produtos/2a6970da-c257-4d2f-bf08-4d2b07574d2f.jpg",
            "/uploads/produtos/2b448b06-4ae9-4268-8361-6cc4e96c93f4.jpg",
            "/uploads/produtos/b1a06dd5-5a8b-4f82-b13f-818c8d6e63a5.jpg",
            "/uploads/produtos/caa2b8b5-9602-40dd-a8bd-10f91d229b85.jpg",
            "/uploads/produtos/c1a5380a-c50d-457d-bcbd-b0e7f44c3afa.jpg",
            "/uploads/produtos/c8672887-0bc8-4848-aa2e-ec1fba8fdc19.jpg",
            "/uploads/produtos/85dbe396-45aa-48e3-8fe1-877fe9d921f9.jpg",
            "/uploads/produtos/f5c87d78-7e90-4202-b153-3cb5f31940a1.jpg",
            "/uploads/produtos/4f0801ed-22f5-4af8-bde1-934fd13825e9.jpg",
            "/uploads/produtos/ff3420b3-199f-458c-a5d3-5f7939960203.jpg"
    );

    private FotosProduto() {
    }

    /** A foto foi enviada por alguém pelo app (e não é uma foto padrão do catálogo). */
    static boolean enviadaPeloApp(String imagemUrl) {
        return imagemUrl != null && UPLOAD_DO_APP.matcher(imagemUrl).matches();
    }
}
