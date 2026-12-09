"""Résume deux exports JSON JFR : méthodes chaudes et allocations.

Usage : python outils/analyser_jfr.py target/jfr/cpu.json target/jfr/alloc.json
"""
import collections
import json
import sys

def evenements_json(chemin):
    with open(chemin, encoding="utf-8") as flux:
        return json.load(flux)["recording"]["events"]


def methode(frame):
    methode = frame["method"]
    classe = methode["type"]["name"].replace("/", ".")
    return f"{classe}.{methode['name']}"


def main():
    cpu_json, alloc_json = sys.argv[1:3]
    cpu = [e for e in evenements_json(cpu_json) if e["type"] == "jdk.ExecutionSample"]
    print(f"\nÉchantillons CPU : {len(cpu)}")
    chaudes = collections.Counter()
    for evenement in cpu:
        frames = evenement["values"].get("stackTrace", {}).get("frames", [])
        if frames:
            chaudes[methode(frames[0])] += 1
    for rang, (nom, compte) in enumerate(chaudes.most_common(6), 1):
        part = 100 * compte / len(cpu) if cpu else 0
        print(f"  {rang}. {nom:58} {compte:4}  {part:5.1f} %")

    allocations = [e for e in evenements_json(alloc_json) if e["type"] == "jdk.ObjectAllocationSample"]
    poids = sum(int(e["values"].get("weight", 0)) for e in allocations)
    print(f"\nAllocations échantillonnées : {len(allocations)} événements, "
          f"{poids / 1024 / 1024:.1f} Mio")
    classes = collections.Counter()
    sites = collections.Counter()
    for evenement in allocations:
        valeurs = evenement["values"]
        classes[valeurs.get("objectClass", {}).get("name", "?")] += int(valeurs.get("weight", 0))
        frames = valeurs.get("stackTrace", {}).get("frames", [])
        if frames:
            sites[methode(frames[0])] += 1
    for nom, octets in classes.most_common(4):
        part = 100 * octets / poids if poids else 0
        print(f"  classe {nom:44} {octets / 1024 / 1024:8.1f} Mio {part:5.1f} %")
    for nom, compte in sites.most_common(3):
        print(f"  site   {nom:44} {compte:4} échantillons")


if __name__ == "__main__":
    main()
