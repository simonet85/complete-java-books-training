package fr.exemple.bibliotheque.aop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SurveillanceAspectTest {

    @Autowired
    private DemoAopService service;
    @Autowired
    private SurveillanceAspect aspect;

    @BeforeEach
    void remettreAZero() {
        aspect.remettreAZero();
    }

    @Test
    void compteLesAppelsExternes() {
        service.appeleeParLeControleur();

        assertEquals(1, aspect.executions("demo.externe"));
    }

    @Test
    void compteUnAppelDirectMaisPasLautoInvocation() {
        service.methodeInterne();
        service.appeleeEnInterne();

        assertEquals(1, aspect.executions("demo.interne"));
    }
}
