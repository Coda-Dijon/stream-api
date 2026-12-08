#!/usr/bin/env python3
"""
Génère src/test/resources/memoire-upside-down.json : un fragment arborescent de la mémoire de l'Upside Down.

La génération est déterministe (seed fixe) : relancer le script produit exactement le même fichier,
donc les valeurs attendues par les tests du module m08 restent valides.

Usage : python3 tools/generate_memory.py
"""
import json
import random
from pathlib import Path

SEED = 2026
OUTPUT = Path(__file__).resolve().parent.parent / "src" / "test" / "resources" / "memoire-upside-down.json"

NAMES = {
    "ENTITY": ["Démogorgon", "Démochien", "Démo-chauve-souris", "Ombre", "Vigne", "Particule sombre"],
    "PROCESS": ["Infiltration", "Contrôle mental", "Corruption", "Distorsion temporelle", "Propagation"],
    "FRAGMENT": ["Souvenir", "Écho", "Murmure", "Cauchemar"],
    "MEMORY_NODE": ["Nœud mémoire"],
}
PREFIXES = {"ENTITY": "ENT", "PROCESS": "PRC", "FRAGMENT": "FRG", "MEMORY_NODE": "MEM"}

# Types possibles des enfants selon le type du parent (pondérés).
CHILD_TYPES = {
    "ENTITY": ["ENTITY", "ENTITY", "PROCESS", "FRAGMENT"],
    "PROCESS": ["PROCESS", "FRAGMENT", "FRAGMENT", "MEMORY_NODE"],
    "FRAGMENT": ["FRAGMENT", "MEMORY_NODE", "MEMORY_NODE"],
    "MEMORY_NODE": ["FRAGMENT", "MEMORY_NODE"],
}
# Nombre d'enfants (min, max) selon la profondeur.
CHILDREN_BY_DEPTH = {1: (3, 6), 2: (2, 4), 3: (1, 3), 4: (0, 3), 5: (0, 1)}

rng = random.Random(SEED)
counters = {t: 0 for t in PREFIXES}


def new_node(node_type, depth):
    counters[node_type] += 1
    number = counters[node_type]
    node = {
        "id": f"{PREFIXES[node_type]}-{number:03d}",
        "type": node_type,
        "name": f"{rng.choice(NAMES[node_type])} {number}",
        "instability": round(rng.uniform(0.05, 0.95), 2),
        "weakness": rng.random() < 0.03,
        "children": [],
    }
    low, high = CHILDREN_BY_DEPTH.get(depth, (0, 0))
    for _ in range(rng.randint(low, high)):
        node["children"].append(new_node(rng.choice(CHILD_TYPES[node_type]), depth + 1))
    return node


def named_entity(node_id, name, instability):
    node = new_node("ENTITY", 1)
    node["id"] = node_id
    node["name"] = name
    node["instability"] = instability
    node["weakness"] = False
    return node


def leaves_at_depth(node, depth, current=0):
    if current == depth:
        return [node]
    return [leaf for child in node["children"] for leaf in leaves_at_depth(child, depth, current + 1)]


def main():
    vecna = named_entity("VECNA", "Vecna", 0.97)
    mind_flayer = named_entity("MIND-FLAYER", "Mind Flayer", 0.93)
    others = [new_node("ENTITY", 1) for _ in range(3)]

    # La faille : un unique GLITCH caché profondément dans le sous-arbre de Vecna.
    hiding_place = rng.choice(leaves_at_depth(vecna, 4))
    hiding_place["children"].append({
        "id": "MEM-FLAW",
        "type": "GLITCH",
        "name": "Faille mémoire",
        "instability": 1.0,
        "weakness": True,
        "children": [],
    })

    core = {
        "id": "UD-CORE",
        "type": "CORE",
        "name": "Upside Down Core",
        "instability": 0.99,
        "weakness": False,
        "children": [vecna, mind_flayer, *others],
    }
    OUTPUT.write_text(json.dumps(core, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
