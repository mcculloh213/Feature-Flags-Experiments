package ddns.hdmccullough.ffk.api.dto;

import java.time.Instant;

import com.fasterxml.jackson.databind.JsonNode;

import ddns.hdmccullough.ffk.domain.Flag;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "FlagDto", description = "Flag resource")
public record FlagDto(
    @Schema(example = "swagger-demo") String key,
    @Schema(example = "true") boolean enabled,
    @Schema(example = "off") String defaultVariant,
    @Schema(example = "v1") String salt,
    @Schema(example = "[{\"name\":\"on\",\"weight\":50},{\"name\":\"off\",\"weight\":50}]") JsonNode variants,
    @Schema(example = "[{\"id\":\"r1\",\"when\":{\"allOf\":[{\"attr\":\"user.country\",\"op\":\"in\",\"value\":[\"US\",\"CA\"]},{\"attr\":\"attributes.tier\",\"op\":\"equals\",\"value\":\"beta\"}]},\"rollout\":{\"percent\":25}}]") JsonNode rules,
    @Schema(example = "[\"demo\",\"seed\"]") JsonNode tags,
    @Schema(example = "2025-09-14T12:00:00Z") Instant createdAt,
    @Schema(example = "2025-09-14T12:00:00Z") Instant updatedAt,
    @Schema(example = "0") Integer version
) {
  public static FlagDto from(Flag f) {
    return new FlagDto(
        f.getKey(),
        f.isEnabled(),
        f.getDefaultVariant(),
        f.getSalt(),
        f.getVariants(),
        f.getRules(),
        f.getTags(),
        f.getCreatedAt(),
        f.getUpdatedAt(),
        f.getVersion()
    );
  }
}
