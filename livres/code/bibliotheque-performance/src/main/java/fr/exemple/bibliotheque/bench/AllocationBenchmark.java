package fr.exemple.bibliotheque.bench;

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
public class AllocationBenchmark {

    private long[] primitifs;
    private Long[] boites;

    @Setup(Level.Trial)
    public void preparer() {
        primitifs = new long[10_000];
        boites = new Long[10_000];
        for (int i = 0; i < primitifs.length; i++) {
            primitifs[i] = i;
            boites[i] = (long) i;
        }
    }

    @Benchmark
    public long sommePrimitive() {
        long somme = 0;
        for (long valeur : primitifs) {
            somme += valeur;
        }
        return somme;
    }

    @Benchmark
    public long sommeBoxee() {
        long somme = 0;
        for (Long valeur : boites) {
            somme += valeur;
        }
        return somme;
    }
}
