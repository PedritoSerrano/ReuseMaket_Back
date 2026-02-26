package com.salesianostriana.dam.reusemarket.files.web.controller;

import com.salesianostriana.dam.reusemarket.files.shared.model.FileMetaData;
import com.salesianostriana.dam.reusemarket.files.shared.utils.MimeTypeDetector;
import com.salesianostriana.dam.reusemarket.files.storage.StorageService;
import com.salesianostriana.dam.reusemarket.files.web.dto.FileResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

@Tag(name = "Ficheros", description = "Controller para la gestión de subida y descarga de ficheros")
@RestController
@RequiredArgsConstructor
public class FileController {

    private final StorageService storageService;
    private final MimeTypeDetector mimeTypeDetector;

    @PostMapping("/upload/files")
    @Operation(summary = "Sube múltiples ficheros al servidor")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Ficheros subidos correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = FileResponse.class)),
                            examples = @ExampleObject(
                                    value = """
                                            [
                                                {
                                                    "id": "33_112865.jpg",
                                                    "name": "imagen1.jpg",
                                                    "size": 204800,
                                                    "type": "image/jpeg",
                                                    "uri": "http://localhost:8080/download/33_112865.jpg"
                                                },
                                                {
                                                    "id": "34_998765.jpg",
                                                    "name": "imagen2.jpg",
                                                    "size": 102400,
                                                    "type": "image/jpeg",
                                                    "uri": "http://localhost:8080/download/34_998765.jpg"
                                                }
                                            ]
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Error en el fichero enviado", content = @Content)
    })
    public ResponseEntity<?> upload(@RequestPart("files") MultipartFile[] files) {
        List<FileResponse> result = Arrays.stream(files)
                .map(this::uploadFile)
                .toList();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    @PostMapping("/upload")
    @Operation(summary = "Sube un único fichero al servidor")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Fichero subido correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = FileResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                                "id": "33_112865.jpg",
                                                "name": "imagen.jpg",
                                                "size": 204800,
                                                "type": "image/jpeg",
                                                "uri": "http://localhost:8080/download/33_112865.jpg"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Error en el fichero enviado", content = @Content)
    })
    public ResponseEntity<?> upload(@RequestPart("file") MultipartFile file) {
        FileResponse response = uploadFile(file);

        return ResponseEntity.created(URI.create(response.uri())).body(response);
    }

    private FileResponse uploadFile(MultipartFile multipartFile) {
        FileMetaData fileMetadata = storageService.store(multipartFile);

        String uri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/download/")
                .path(fileMetadata.getId())
                .toUriString();

        fileMetadata.setURL(uri);

        return FileResponse.builder()
                .id(fileMetadata.getId())
                .name(fileMetadata.getFilename())
                .size(multipartFile.getSize())
                .type(multipartFile.getContentType())
                .uri(uri)
                .build();
    }

    @GetMapping("/download/{id:.+}")
    @Operation(summary = "Descarga un fichero por su ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Fichero descargado correctamente",
                    content = @Content(mediaType = "application/octet-stream")
            ),
            @ApiResponse(responseCode = "404", description = "No se ha encontrado el fichero con ese ID", content = @Content)
    })
    public ResponseEntity<Resource> getFile(
            @Parameter(description = "ID del fichero a descargar", required = true)
            @PathVariable String id) {
        Resource resource = storageService.loadAsResource(id);

        String mimeType = mimeTypeDetector.getMimeType(resource);

        ResponseEntity.BodyBuilder builder = ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mimeType);

        try {
            long len = resource.contentLength();
            if (len >= 0) {
                builder.header(HttpHeaders.CONTENT_LENGTH, Long.toString(len));
            }
        } catch (Exception ignored) {
        }

        return builder.body(resource);

    }

}
