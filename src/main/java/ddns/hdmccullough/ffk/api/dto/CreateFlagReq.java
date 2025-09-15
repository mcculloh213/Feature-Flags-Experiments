package ddns.hdmccullough.ffk.api.dto;

import com.fasterxml.jackson.databind.JsonNode;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(name = "CreateFlagReq", description = "Request to create a new feature flag")
public record CreateFlagReq(
    @Schema(description = "Unique, slug-like key", example = "swagger-demo")
    @NotBlank
    @Pattern(regexp = "^[a-z0-9._-]+$", message = "key must be slug-like: [a-z0-9._-]")
    String key,

    @Schema(description = "Enable immediately (default: true)", example = "true")
    Boolean enabled,

    @Schema(description = "Variant to return if no rule matches", example = "off")
    @NotBlank String defaultVariant,

    @Schema(description = "Per-flag salt for deterministic hashing", example = "v1")
    @NotBlank String salt,

    @Schema(
      description = "Variants with weights",
      example = "[{\"name\":\"on\",\"weight\":50},{\"name\":\"off\",\"weight\":50}]"
    )
    @NotNull JsonNode variants,

    @Schema(
      description = "Targeting rules with optional rollout",
      example = "[{\"id\":\"r1\",\"when\":{\"allOf\":[{\"attr\":\"user.country\",\"op\":\"in\",\"value\":[\"US\",\"CA\"]},{\"attr\":\"attributes.tier\",\"op\":\"equals\",\"value\":\"beta\"}]},\"rollout\":{\"percent\":25},\"variantWeights\":[{\"name\":\"on\",\"weight\":100}]}]"
    )
    @NotNull JsonNode rules,

    @Schema(description = "Optional tags", example = "[\"demo\",\"seed\"]")
    JsonNode tags
) {}
