# Nand2Tetris : construire un ordinateur à partir de portes NAND

**Français** | [English](README.en.md)

Mes réalisations pour la partie matérielle de [Nand2Tetris](https://www.nand2tetris.org), le cours de Noam Nisan et Shimon Schocken associé au livre *The Elements of Computing Systems*.

Le principe : partir d'une unique porte logique, NAND, et construire couche par couche un ordinateur 16 bits programmable, appelé Hack. J'ai suivi ce cours pour comprendre ce qui se passe réellement sous le code que j'écris.

```
NAND → portes logiques → ALU → registres et RAM → CPU → ordinateur Hack
                                                              ↑
                            programme .asm → assembleur → code binaire
```

## Contenu

| Projet | Réalisation | Ce que j'ai appris |
|---|---|---|
| [01](01) | Portes logiques, multiplexeurs, démultiplexeurs | Composer toute la logique booléenne à partir de NAND |
| [02](02) | Additionneurs et [ALU](02/ALU.hdl) | Le complément à deux, et comment 6 bits de contrôle suffisent à produire 18 fonctions |
| [03](03) | Registres, RAM jusqu'à 16K, [compteur de programme](03/PC.hdl) | La logique séquentielle : conserver un état entre deux cycles d'horloge |
| [04](04) | [Multiplication](04/Mult.asm) et [remplissage de l'écran](04/Fill.asm) en assembleur | Programmer avec des registres, des sauts et des entrées-sorties mappées en mémoire |
| [05](05) | [CPU](05/CPU.hdl), [mémoire](05/Memory.hdl) et [ordinateur complet](05/Computer.hdl) | Le décodage des instructions et l'architecture à mémoires d'instructions et de données séparées |
| [06](06/HackAssembler) | [Assembleur](06/HackAssembler/src) Hack en Java | La traduction d'un langage symbolique en code machine |

## Deux points à regarder

**Le CPU** ([`05/CPU.hdl`](05/CPU.hdl)). Les bits de l'instruction pilotent directement l'ALU, l'écriture dans les registres et les sauts. Une instruction s'exécute en un cycle. La condition de saut se calcule avec quelques portes, à partir des deux indicateurs de l'ALU (résultat nul, résultat négatif).

**L'assembleur** ([`06/HackAssembler/src`](06/HackAssembler/src)). Écrit en Java, sans dépendance externe, il travaille en deux passes :

1. La première relève l'adresse de chaque label, ce qui permet de sauter vers un label défini plus loin.
2. La seconde traduit les instructions et attribue une adresse aux variables à partir de 16.

Les erreurs indiquent la ligne du fichier source, et le fichier `.hack` n'est écrit que si tout le programme est valide.

Par exemple, `D=D+A` devient `1110000010010000` :

```
111   0 000010   010    000
      comp       dest   jump
      D+A        D      aucun
```

## Essayer

**Assembler un programme** (Java 25 ou plus récent), depuis la racine du dépôt :

```bash
javac -d out 06/HackAssembler/src/*.java
java -cp out Main 04/Mult.asm    # génère 04/Mult.hack
```

**Simuler les puces et exécuter les programmes** : charger les fichiers `.hdl`, `.asm` ou `.hack` dans l'[IDE en ligne de Nand2Tetris](https://nand2tetris.github.io/web-ide/). `Mult` calcule `R2 = R0 × R1`. `Fill` noircit l'écran tant qu'une touche est enfoncée.

## Crédits

Le cours fournit les spécifications, ainsi que les interfaces et les commentaires d'en-tête des fichiers `.hdl`. L'implémentation des puces, les programmes `Mult` et `Fill` et l'assembleur constituent mon travail.
