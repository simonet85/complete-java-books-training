package fr.exemple.assistant.reglement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

/**
 * Chapitre 6 : le règlement de la bibliothèque, découpé en articles. Chaque article devient un
 * vecteur (embedding), calculé sur le poste ; la base de vecteurs est ici en mémoire.
 */
@Configuration(proxyBeanMethods = false)
public class Reglement {

    private static final Logger LOG = LoggerFactory.getLogger(Reglement.class);

    @Bean
    VectorStore baseReglement(EmbeddingModel embeddings,
                              @Value("classpath:reglement.md") Resource reglement) throws IOException {
        String texte = reglement.getContentAsString(StandardCharsets.UTF_8);
        // un article commence par « ## » : chaque article est un Document
        List<Document> articles = Arrays.stream(texte.split("\n(?=## )"))
                .filter(bloc -> bloc.startsWith("## "))
                .map(bloc -> new Document(bloc.strip(),
                        Map.of("article", bloc.lines().findFirst().orElseThrow().substring(3))))
                .toList();
        VectorStore base = SimpleVectorStore.builder(embeddings).build();
        base.add(articles);
        LOG.info("règlement : {} articles indexés, vecteurs de {} nombres", articles.size(), embeddings.dimensions());
        return base;
    }
}
