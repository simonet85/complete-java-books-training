package fr.exemple.bibliotheque.bench;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
public class ChainesBenchmark {

    private String[] titres;

    @Setup(Level.Trial)
    public void preparer() {
        titres = new String[200];
        for (int i = 0; i < titres.length; i++) {
            titres[i] = "Titre " + i + " de la bibliothèque";
        }
    }

    @Benchmark
    public void concatenationPlus(Blackhole trou) {
        String resultat = "";
        for (String titre : titres) {
            resultat += titre + ";";
        }
        trou.consume(resultat);
    }

    @Benchmark
    public void concatenationBuilder(Blackhole trou) {
        StringBuilder resultat = new StringBuilder(titres.length * 40);
        for (String titre : titres) {
            resultat.append(titre).append(';');
        }
        trou.consume(resultat.toString());
    }
}
