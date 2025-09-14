package ddns.hdmccullough.ffk.infra.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ddns.hdmccullough.ffk.domain.Flag;

public interface FlagRepo extends JpaRepository<Flag, Long> {
  Optional<Flag> findByKey(String key);
  boolean existsByKey(String key);
}
