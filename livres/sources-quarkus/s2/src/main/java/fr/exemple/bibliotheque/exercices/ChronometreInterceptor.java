package fr.exemple.bibliotheque.exercices;

import io.quarkus.logging.Log;
import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import java.util.concurrent.atomic.AtomicLong;

/** Mini-projet 3 : CDI appelle cette méthode AUTOUR de chaque méthode annotée @Chronometre. */
@Chronometre
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class ChronometreInterceptor {

    public static final AtomicLong APPELS = new AtomicLong();

    @AroundInvoke
    Object mesurer(InvocationContext contexte) throws Exception {
        long debut = System.nanoTime();
        try {
            return contexte.proceed();                 // exécute la vraie méthode
        } finally {
            APPELS.incrementAndGet();
            long ms = (System.nanoTime() - debut) / 1_000_000;
            Log.infof("%s a pris %d ms", contexte.getMethod().getName(), ms);
        }
    }
}
