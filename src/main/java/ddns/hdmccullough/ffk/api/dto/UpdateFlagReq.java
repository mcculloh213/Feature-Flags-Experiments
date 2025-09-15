package ddns.hdmccullough.ffk.api.dto;

import com.fasterxml.jackson.databind.JsonNode;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UpdateFlagReq", description = "PATCH fields to update a flag")
public record UpdateFlagReq(
    @Schema(description = "Enable/disable flag", example = "false")
    Boolean enabled,

    @Schema(description = "Default variant", example = "off")
    String defaultVariant,

    @Schema(description = "New salt for hashing", example = "v2")
    String salt,

    @Schema(description = "Replace variants array",
            example = "[{\"name\":\"on\",\"weight\":60},{\"name\":\"off\",\"weight\":40}]")
    JsonNode variants,

    @Schema(description = "Replace rules array",
            example = "[{\"id\":\"r1\",\"when\":{\"allOf\":[{\"attr\":\"user.country\",\"op\":\"equals\",\"value\":\"US\"}]},\"rollout\":{\"percent\":10}}]")
    JsonNode rules,

    @Schema(description = "Replace tags array", example = "[\"important\",\"beta\"]")
    JsonNode tags
) {}
