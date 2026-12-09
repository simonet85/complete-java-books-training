package fr.exemple.bibliotheque.bench;

import fr.exemple.bibliotheque.Catalogue;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class CatalogueBenchmark {

    private Catalogue catalogue;
    private String isbnExistant;
    private String isbnAbsent;

    @Setup(Level.Trial)
    public void preparer() {
        catalogue = Catalogue.creer(20_000);
        isbnExistant = Catalogue.isbn(19_999);
        isbnAbsent = Catalogue.isbn(99_999);
    }

    @Benchmark
    public Object isbnLineaire() {
        return catalogue.trouverLent(isbnExistant);
    }

    @Benchmark
    public Object isbnIndexe() {
        return catalogue.trouverRapide(isbnExistant);
    }

    @Benchmark
    public int titreLineaire() {
        return catalogue.rechercherLent("memoire").total();
    }

    @Benchmark
    public int titreIndexe() {
        return catalogue.rechercherIndexe("memoire").total();
    }

    @Benchmark
    public Object isbnAbsentLineaire() {
        return catalogue.trouverLent(isbnAbsent);
    }

    @Benchmark
    public Object isbnAbsentIndexe() {
        return catalogue.trouverRapide(isbnAbsent);
    }
}
