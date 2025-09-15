package ddns.hdmccullough.ffk.api;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ddns.hdmccullough.ffk.api.dto.CreateFlagReq;
import ddns.hdmccullough.ffk.api.dto.FlagDto;
import ddns.hdmccullough.ffk.api.dto.UpdateFlagReq;
import ddns.hdmccullough.ffk.domain.FlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/flags", produces = "application/json")
@Tag(name = "Flags Admin", description = "Create, update, and fetch feature flags")
@SecurityRequirement(name = "bearer-jwt")
public class FlagAdminController {

  private final FlagService service;

  public FlagAdminController(FlagService service) { this.service = service; }

  @Operation(
    summary = "Create a flag",
    description = "Requires scope `flags:write`",
    requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
      required = true,
      content = @Content(
        mediaType = "application/json",
        schema = @Schema(implementation = CreateFlagReq.class),
        examples = @ExampleObject(name = "basic",
          value = """
          {
            "key":"swagger-demo",
            "enabled": true,
            "defaultVariant":"off",
            "salt":"v1",
            "variants":[{"name":"on","weight":50},{"name":"off","weight":50}],
            "rules":[{"id":"r1","when":{"allOf":[
              {"attr":"user.country","op":"in","value":["US","CA"]},
              {"attr":"attributes.tier","op":"equals","value":"beta"}
            ]},"rollout":{"percent":25},"variantWeights":[{"name":"on","weight":100}]}],
            "tags":["demo","seed"]
          }
          """)
      )
    )
  )
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Created",
      content = @Content(schema = @Schema(implementation = FlagDto.class))),
    @ApiResponse(responseCode = "400", description = "Validation error",
      content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class))),
    @ApiResponse(responseCode = "409", description = "Conflict (duplicate key)",
      content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class)))
  })
  @PostMapping(consumes = "application/json")
  @PreAuthorize("hasAuthority('SCOPE_flags:write')")
  public ResponseEntity<FlagDto> create(@Valid @RequestBody CreateFlagReq req) {
    FlagDto out = service.create(req);
    return ResponseEntity.created(URI.create("/flags/" + out.key())).body(out);
  }

  @Operation(
    summary = "Update a flag",
    description = "PATCH selected fields. Requires scope `flags:write`",
    requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
      required = true,
      content = @Content(
        mediaType = "application/json",
        schema = @Schema(implementation = UpdateFlagReq.class),
        examples = {
          @ExampleObject(name = "toggle-enabled", value = "{\"enabled\":false}"),
          @ExampleObject(name = "change-defaultVariant", value = "{\"defaultVariant\":\"on\"}")
        }
      )
    )
  )
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Updated",
      content = @Content(schema = @Schema(implementation = FlagDto.class))),
    @ApiResponse(responseCode = "400", description = "Bad request",
      content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class))),
    @ApiResponse(responseCode = "404", description = "Not found",
      content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class)))
  })
  @PatchMapping(value = "/{key}", consumes = "application/json")
  @PreAuthorize("hasAuthority('SCOPE_flags:write')")
  public FlagDto update(
      @Parameter(description = "Flag key", example = "checkout-new-ui")
      @PathVariable String key,
      @Valid @RequestBody UpdateFlagReq req) {
    return service.update(key, req);
  }

  @Operation(
    summary = "Get a flag by key",
    description = "Requires scope `flags:read`"
  )
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "OK",
      content = @Content(schema = @Schema(implementation = FlagDto.class))),
    @ApiResponse(responseCode = "404", description = "Not found",
      content = @Content(schema = @Schema(implementation = org.springframework.http.ProblemDetail.class)))
  })
  @GetMapping("/{key}")
  @PreAuthorize("hasAuthority('SCOPE_flags:read')")
  public FlagDto get(
      @Parameter(description = "Flag key", example = "checkout-new-ui")
      @PathVariable String key) {
    return service.get(key);
  }
}
