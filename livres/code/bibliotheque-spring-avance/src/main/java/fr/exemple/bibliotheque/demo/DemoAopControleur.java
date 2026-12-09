package fr.exemple.bibliotheque.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.aop.DemoAopService;
import fr.exemple.bibliotheque.aop.SurveillanceAspect;

@RestController
@RequestMapping("/demo/aop")
public class DemoAopControleur {

    private final DemoAopService service;
    private final SurveillanceAspect aspect;

    public DemoAopControleur(DemoAopService service, SurveillanceAspect aspect) {
        this.service = service;
        this.aspect = aspect;
    }

    @GetMapping
    public BilanAop mesurer() {
        long externesAvant = aspect.executions("demo.externe");
        long internesAvant = aspect.executions("demo.interne");

        String externe = service.appeleeParLeControleur();
        String interne = service.methodeInterne();
        String auto = service.appeleeEnInterne();

        return new BilanAop(externe, interne, auto,
                aspect.executions("demo.externe") - externesAvant,
                aspect.executions("demo.interne") - internesAvant);
    }

    public record BilanAop(String externe, String interne, String autoInvocation,
            long externesComptes, long internesComptes) {
    }
}
