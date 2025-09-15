package ddns.hdmccullough.ffk.domain;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

import ddns.hdmccullough.ffk.api.dto.CreateFlagReq;
import ddns.hdmccullough.ffk.api.dto.FlagDto;
import ddns.hdmccullough.ffk.api.dto.UpdateFlagReq;
import ddns.hdmccullough.ffk.infra.persistence.FlagRepo;
import jakarta.persistence.EntityNotFoundException;

@Service
public class FlagService {

  private final FlagRepo repo;

  public FlagService(FlagRepo repo) {
    this.repo = repo;
  }

  @Transactional
  public FlagDto create(CreateFlagReq req) {
    if (repo.existsByKey(req.key())) {
      throw new DataIntegrityViolationException("Flag with key '"+req.key()+"' already exists");
    }

    // default enabled=true if not provided
    boolean enabled = req.enabled() == null ? true : Boolean.TRUE.equals(req.enabled());

    // Validate: defaultVariant must exist in variants list
    if (!variantExists(req.variants(), req.defaultVariant())) {
      throw new IllegalArgumentException("defaultVariant '"+req.defaultVariant()+"' not found in variants");
    }

    // Minimal structure validation
    requireArray("variants", req.variants());
    requireArray("rules", req.rules());
    if (req.tags() != null) requireArray("tags", req.tags());

    Flag f = Flag.builder()
        .key(req.key())
        .enabled(enabled)
        .defaultVariant(req.defaultVariant())
        .salt(req.salt())
        .variants(req.variants())
        .rules(req.rules())
        .tags(req.tags())
        .build();

    return FlagDto.from(repo.save(f));
  }

  @Transactional
  public FlagDto update(String key, UpdateFlagReq req) {
    Flag f = repo.findByKey(key).orElseThrow(() ->
        new EntityNotFoundException("Flag not found: " + key)
    );

    if (req.enabled() != null) f.setEnabled(req.enabled());
    if (req.salt() != null) f.setSalt(req.salt());
    if (req.variants() != null) {
      requireArray("variants", req.variants());
      f.setVariants(req.variants());
    }
    if (req.rules() != null) {
      requireArray("rules", req.rules());
      f.setRules(req.rules());
    }
    if (req.tags() != null) {
      requireArray("tags", req.tags());
      f.setTags(req.tags());
    }
    if (req.defaultVariant() != null) {
      // validate against the latest variants (updated or existing)
      JsonNode currentVariants = (req.variants() != null) ? req.variants() : f.getVariants();
      if (!variantExists(currentVariants, req.defaultVariant())) {
        throw new IllegalArgumentException("defaultVariant '" + req.defaultVariant() + "' not found in variants");
      }
      f.setDefaultVariant(req.defaultVariant());
    }

    return FlagDto.from(repo.save(f));
  }

  @Transactional(readOnly = true)
  public FlagDto get(String key) {
    Flag f = repo.findByKey(key).orElseThrow(() ->
        new EntityNotFoundException("Flag not found: " + key));
    return FlagDto.from(f);
  }

  private static void requireArray(String name, JsonNode node) {
    if (!(node instanceof ArrayNode)) {
      throw new IllegalArgumentException("'" + name + "' must be a JSON array");
    }
  }

  private static boolean variantExists(JsonNode variants, String name) {
    if (!(variants instanceof ArrayNode)) return false;
    for (JsonNode v : variants) {
      JsonNode n = v.get("name");
      if (n != null && name.equals(n.asText())) return true;
    }
    return false;
  }
}
