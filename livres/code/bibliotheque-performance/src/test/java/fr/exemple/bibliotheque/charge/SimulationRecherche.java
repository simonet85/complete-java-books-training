package fr.exemple.bibliotheque.charge;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class SimulationRecherche extends Simulation {

    private final String mode = System.getProperty("mode", "lent");

    private final HttpProtocolBuilder protocole = http
            .baseUrl("http://127.0.0.1:8098")
            .acceptHeader("application/json");

    private final ScenarioBuilder scenario = scenario("Recherche " + mode)
            .exec(http("recherche " + mode)
                    .get("/recherche?mode=" + mode + "&q=memoire")
                    .check(status().is(200)))
            .pause(Duration.ofMillis(50));

    {
        setUp(scenario.injectOpen(constantUsersPerSec(40).during(Duration.ofSeconds(10))))
                .protocols(protocole)
                .assertions(global().successfulRequests().percent().gt(99.0));
    }
}
