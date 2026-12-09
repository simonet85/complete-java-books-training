package fr.exemple.bibliotheque.planification;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
public class VerrouRedis {

    private static final RedisScript<Long> SUPPRIMER_SI_MIEN = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    private final StringRedisTemplate redis;

    public VerrouRedis(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public String acquerir(String cle, Duration duree) {
        String jeton = UUID.randomUUID().toString();
        Boolean obtenu = redis.opsForValue().setIfAbsent(cle, jeton, duree);
        return Boolean.TRUE.equals(obtenu) ? jeton : null;
    }

    public boolean liberer(String cle, String jeton) {
        Long resultat = redis.execute(SUPPRIMER_SI_MIEN, List.of(cle), jeton);
        return resultat != null && resultat == 1L;
    }
}
