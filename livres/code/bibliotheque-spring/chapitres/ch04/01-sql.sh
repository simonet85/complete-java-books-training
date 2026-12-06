demarrer --spring.jpa.show-sql=true
curl -s "localhost:8080/livres?auteur=Victor%20Hugo" > /dev/null
curl -s -w "\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782070360024", "idMembre": 1}' > /dev/null
journal "^Hibernate: (select|insert)" | tail -6
arreter
