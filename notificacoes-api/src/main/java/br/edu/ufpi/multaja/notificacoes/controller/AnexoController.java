package br.edu.ufpi.multaja.notificacoes.controller;

import br.edu.ufpi.multaja.notificacoes.security.JwtAuthHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@RestController
@RequestMapping("/api/anexos")
public class AnexoController {

    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of(".jpg", ".jpeg", ".png", ".mp4", ".pdf");

    private final Path uploadDir;
    private final JwtAuthHelper jwtAuth;

    public AnexoController(@Value("${app.upload.dir:/app/uploads}") String uploadDir,
                           JwtAuthHelper jwtAuth) throws IOException {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.jwtAuth = jwtAuth;
        Files.createDirectories(this.uploadDir);
    }

    public record UploadAnexoResponse(
            String nomeOriginal,
            String nomeSalvo,
            String urlArquivo,
            String tipoMime,
            long tamanhoBytes
    ) {}

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<UploadAnexoResponse>> uploadMultiplos(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam("files") List<MultipartFile> files) {
        jwtAuth.autenticar(auth);

        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione ao menos um arquivo");
        }

        List<UploadAnexoResponse> resultados = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            String original = Objects.requireNonNullElse(file.getOriginalFilename(), "arquivo");
            String limpo = original.replaceAll("[^a-zA-Z0-9._-]", "_");
            String lower = limpo.toLowerCase(Locale.ROOT);

            boolean extensaoValida = EXTENSOES_PERMITIDAS.stream().anyMatch(lower::endsWith);
            if (!extensaoValida) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Formato não permitido (" + original + "). Aceitos: JPG, PNG, MP4, PDF.");
            }

            String nomeSalvo = UUID.randomUUID() + "_" + limpo;
            Path destino = uploadDir.resolve(nomeSalvo).normalize();
            try {
                Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha ao salvar arquivo: " + original);
            }

            String mime = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            resultados.add(new UploadAnexoResponse(
                    original,
                    nomeSalvo,
                    "/api/anexos/arquivo/" + nomeSalvo,
                    mime,
                    file.getSize()
            ));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(resultados);
    }

    @GetMapping("/arquivo/{nomeSalvo:.+}")
    public ResponseEntity<Resource> baixarArquivo(@PathVariable String nomeSalvo) {
        try {
            Path arquivo = uploadDir.resolve(nomeSalvo).normalize();
            if (!arquivo.startsWith(uploadDir) || !Files.exists(arquivo)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Anexo não encontrado");
            }
            Resource resource = new UrlResource(arquivo.toUri());
            String mime = Files.probeContentType(arquivo);
            if (mime == null) mime = "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mime))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + arquivo.getFileName() + "\"")
                    .body(resource);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao ler arquivo");
        }
    }
}
