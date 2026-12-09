package fr.exemple.bibliotheque.aop;

import org.springframework.stereotype.Service;

@Service
public class DemoAopService {

    @Surveille("demo.externe")
    public String appeleeParLeControleur() {
        return "externe";
    }

    public String appeleeEnInterne() {
        return this.methodeInterne();
    }

    @Surveille("demo.interne")
    public String methodeInterne() {
        return "interne";
    }
}
