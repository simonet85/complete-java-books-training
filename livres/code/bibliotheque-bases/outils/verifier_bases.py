"""Porte du tome « Bases de donnees avancees ».

Six verifications executees contre les quatre moteurs en marche. Chaque
controle interroge reellement PostgreSQL, Oracle, Redis ou Elasticsearch.
"""
import json
import pathlib
import re
import subprocess
import sys
import urllib.request

RACINE = pathlib.Path(__file__).resolve().parent.parent
JAR = RACINE / "target" / "bibliotheque-bases-1.0.jar"
ES_URL = "http://127.0.0.1:17200"
ISBN = "9780000000042"
ISBN_FROID = "9780000001999"


def lancer(commande, **options):
    resultat = subprocess.run(commande, cwd=RACINE, text=True, encoding="utf-8",
                              errors="replace", capture_output=True, **options)
    if resultat.returncode != 0:
        raise RuntimeError(resultat.stdout + resultat.stderr)
    return resultat.stdout


def psql(sql):
    return lancer(["docker", "compose", "exec", "-T", "postgres", "psql",
                   "-U", "bibliotheque", "-d", "bibliotheque",
                   "-X", "-q", "-A", "-t", "-c", sql]).strip()


def redis(*arguments):
    return lancer(["docker", "compose", "exec", "-T", "redis", "redis-cli",
                   *arguments]).strip()


def oracle(script):
    return lancer(["docker", "compose", "exec", "-T", "oracle", "sqlplus", "-S",
                   "bases/bases@//localhost:1521/XEPDB1"], input=script)


def elastic(chemin, corps=None):
    donnees = None if corps is None else json.dumps(corps).encode("utf-8")
    requete = urllib.request.Request(ES_URL + chemin, data=donnees,
                                     headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(requete) as reponse:
        return json.load(reponse)


def fiche(isbn):
    return lancer(["java", "-Dfile.encoding=UTF-8", "-jar", str(JAR), "fiche", isbn])


def compte_postgres():
    return int(psql("SELECT count(*) FROM livres"))


def compte_elastic():
    return elastic("/livres/_count")["count"]


def plan_pk():
    return psql("EXPLAIN SELECT * FROM livres WHERE isbn = '%s'" % ISBN)


def plan_composite():
    return psql("EXPLAIN SELECT isbn, titre, annee FROM livres "
                "WHERE genre = 'Policier' ORDER BY annee DESC LIMIT 20")


def lecture_cache():
    redis("del", "livre:json:" + ISBN_FROID)
    premier = fiche(ISBN_FROID)
    second = fiche(ISBN_FROID)
    return premier, second


def plan_oracle():
    return oracle("""
set linesize 200 pagesize 100 feedback off trimspool on tab off
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2025-01-01' and date_emprunt < date '2026-01-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
exit
""")


def recherche_elastique():
    return elastic("/livres/_search", {
        "size": 1,
        "track_total_hits": True,
        "query": {"multi_match": {"query": "bout de la nuit",
                                  "fields": ["titre^2", "resume"],
                                  "operator": "and"}},
    })


def controle_comptes():
    pg = compte_postgres()
    es = compte_elastic()
    return (pg == es == 200000, f"postgres={pg} elastic={es}")


def controle_pk():
    plan = plan_pk()
    return ("livres_pkey" in plan and "Index Scan" in plan,
            "le plan de la cle primaire passe par livres_pkey")


def controle_composite():
    plan = plan_composite()
    return ("idx_livres_genre_annee" in plan,
            "le plan genre + annee passe par idx_livres_genre_annee")


def controle_cache():
    premier, second = lecture_cache()
    bon = ("source   : base" in premier and "source   : cache" in second)
    return (bon, "premiere lecture en base, seconde dans le cache")


def controle_oracle():
    plan = plan_oracle()
    prune = ("PARTITION RANGE SINGLE" in plan
             and re.search(r"PARTITION RANGE SINGLE.*\|\s+3\s*\|\s+3\s*\|", plan))
    return (bool(prune), "une annee ne lit que la partition 3 (Pstart=Pstop=3)")


def controle_elastique():
    reponse = recherche_elastique()
    total = reponse["hits"]["total"]["value"]
    premier = reponse["hits"]["hits"][0]["_source"]["isbn"] if total else None
    return (total == 1 and premier == ISBN,
            f"« bout de la nuit » ramene {total} document, {premier}")


CONTROLES = [
    ("comptes", "PostgreSQL et Elasticsearch comptent 200000 livres", controle_comptes),
    ("cle primaire", "lecture par isbn : Index Scan sur livres_pkey", controle_pk),
    ("index composite", "genre + annee : idx_livres_genre_annee", controle_composite),
    ("cache", "lecture base puis cache (Redis)", controle_cache),
    ("partitions", "Oracle elague les partitions (Pstart=Pstop=3)", controle_oracle),
    ("recherche", "Elasticsearch trouve le livre 42", controle_elastique),
]


def main():
    if not JAR.exists():
        raise SystemExit("jar absent : construisez-le avec mvn package")
    reussis = 0
    for numero, (nom, promesse, controle) in enumerate(CONTROLES, 1):
        try:
            ok, detail = controle()
        except Exception as erreur:  # une panne est un echec, pas un arret
            ok, detail = False, str(erreur).strip().splitlines()[-1][:120]
        marque = "ok   " if ok else "ECHEC"
        print(f"{numero}. {nom:16} {marque}  {detail}")
        reussis += ok
    print(f"porte : {reussis}/{len(CONTROLES)}")
    return 0 if reussis == len(CONTROLES) else 1


if __name__ == "__main__":
    sys.exit(main())
