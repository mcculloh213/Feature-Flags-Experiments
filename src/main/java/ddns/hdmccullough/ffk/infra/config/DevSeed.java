package ddns.hdmccullough.ffk.infra.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ddns.hdmccullough.ffk.domain.Flag;
import ddns.hdmccullough.ffk.infra.persistence.FlagRepo;

@Configuration
@Profile({"dev","docker"})
public class DevSeed {

  @Bean
  CommandLineRunner seedFlags(FlagRepo repo, ObjectMapper om) {
    return args -> {
      final String key = "checkout-new-ui";
      if (repo.existsByKey(key)) return;

      // variants: [{"name":"on","weight":50},{"name":"off","weight":50}]
      ArrayNode variants = om.createArrayNode()
          .add(om.createObjectNode().put("name","on").put("weight",50))
          .add(om.createObjectNode().put("name","off").put("weight",50));

      // rules:
      // [{
      //   "id":"r1",
      //   "when":{"allOf":[
      //      {"attr":"user.country","op":"in","value":["US","CA"]},
      //      {"attr":"attributes.tier","op":"equals","value":"beta"}
      //   ]},
      //   "rollout":{"percent":25},
      //   "variantWeights":[{"name":"on","weight":100}]
      // }]
      ArrayNode allOf = om.createArrayNode()
          .add(om.createObjectNode()
                .put("attr","user.country")
                .put("op","in")
                .set("value", om.createArrayNode().add("US").add("CA")))
          .add(om.createObjectNode()
                .put("attr","attributes.tier")
                .put("op","equals")
                .put("value","beta"));

      ObjectNode rule = om.createObjectNode();
      rule.put("id", "r1");
      rule.set("when", om.createObjectNode().set("allOf", allOf));
      rule.set("rollout", om.createObjectNode().put("percent", 25));
      rule.set("variantWeights", om.createArrayNode()
          .add(om.createObjectNode().put("name","on").put("weight",100)));

      ArrayNode rules = om.createArrayNode().add(rule);

      ArrayNode tags = om.createArrayNode().add("demo").add("seed");

      Flag f = Flag.builder()
          .key(key)
          .enabled(true)
          .defaultVariant("off")
          .salt("v1")
          .variants(variants)
          .rules(rules)
          .tags(tags)
          .build();

      repo.save(f);
      System.out.println("Seeded flag: " + key);
    };
  }
}
