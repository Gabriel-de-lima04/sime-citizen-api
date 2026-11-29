package br.com.fiap.simecitizen.controller;

import br.com.fiap.simecitizen.dto.request.AlertaUrbanoRequest;
import br.com.fiap.simecitizen.dto.response.ApiErrorResponse;
import br.com.fiap.simecitizen.dto.response.AlertaUrbanoResponse;
import br.com.fiap.simecitizen.service.AlertaUrbanoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** Controller REST de alerta urbano. Não acessa Repository: toda regra fica em {@link AlertaUrbanoService}. */
@RestController
@RequestMapping("/api/v1/alertas-urbanos")
@Tag(name = "Alertas Urbanos")
public class AlertaUrbanoController {

    private final AlertaUrbanoService service;

    public AlertaUrbanoController(AlertaUrbanoService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastrar alerta urbano")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Recurso relacionado não encontrado", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflito com dados existentes", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AlertaUrbanoResponse> criar(@Valid @RequestBody AlertaUrbanoRequest request) {
        AlertaUrbanoResponse criado = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    @Operation(summary = "Listar alerta urbano")
    @ApiResponse(responseCode = "200", description = "Lista retornada (pode ser vazia)")
    public ResponseEntity<List<AlertaUrbanoResponse>> listar(@Parameter(description = "true = somente alertas ativos") @RequestParam(required = false) Boolean ativos) {
        return ResponseEntity.ok(service.listar(ativos));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar alerta urbano por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Encontrado"),
            @ApiResponse(responseCode = "400", description = "Id inválido", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Não encontrado", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AlertaUrbanoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar alerta urbano")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Não encontrado", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflito com dados existentes", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<AlertaUrbanoResponse> atualizar(@PathVariable Long id, @Valid @RequestBody AlertaUrbanoRequest request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir alerta urbano")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Não encontrado", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Possui registros vinculados", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
