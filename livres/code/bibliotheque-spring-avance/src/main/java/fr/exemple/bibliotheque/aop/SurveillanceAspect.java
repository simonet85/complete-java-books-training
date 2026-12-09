package fr.exemple.bibliotheque.aop;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class SurveillanceAspect {

    private static final Logger journal = LoggerFactory.getLogger(SurveillanceAspect.class);

    private final Map<String, AtomicLong> compteurs = new ConcurrentHashMap<>();

    @Around("@annotation(surveille)")
    public Object mesurer(ProceedingJoinPoint appel, Surveille surveille) throws Throwable {
        long debut = System.nanoTime();
        try {
            return appel.proceed();
        } finally {
            long duree = (System.nanoTime() - debut) / 1_000_000;
            compteurs.computeIfAbsent(surveille.value(), cle -> new AtomicLong()).incrementAndGet();
            journal.info("[aop] {} duree={}ms", surveille.value(), duree);
        }
    }

    public long executions(String nom) {
        AtomicLong compteur = compteurs.get(nom);
        return compteur == null ? 0 : compteur.get();
    }

    public void remettreAZero() {
        compteurs.clear();
    }

    public Map<String, Long> etat() {
        return compteurs.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, e -> e.getValue().get()));
    }

    public String nomMethode(ProceedingJoinPoint appel) {
        return ((MethodSignature) appel.getSignature()).getMethod().getName();
    }
}
