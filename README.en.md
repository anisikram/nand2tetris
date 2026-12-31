# Nand2Tetris: building a computer from NAND gates

[Français](README.md) | **English**

My work for the hardware part of [Nand2Tetris](https://www.nand2tetris.org), the course by Noam Nisan and Shimon Schocken that accompanies the book *The Elements of Computing Systems*.

The idea: start from a single logic gate, NAND, and build a programmable 16-bit computer called Hack, layer by layer. I took this course to understand what really happens beneath the code I write.

```
NAND → logic gates → ALU → registers and RAM → CPU → Hack computer
                                                           ↑
                               .asm program → assembler → binary code
```

## Contents

| Project | What I built | What I learned |
|---|---|---|
| [01](01) | Logic gates, multiplexers, demultiplexers | Composing all of Boolean logic from NAND |
| [02](02) | Adders and [ALU](02/ALU.hdl) | Two's complement, and how 6 control bits are enough to produce 18 functions |
| [03](03) | Registers, RAM up to 16K, [program counter](03/PC.hdl) | Sequential logic: keeping state from one clock cycle to the next |
| [04](04) | [Multiplication](04/Mult.asm) and [screen fill](04/Fill.asm) in assembly | Programming with registers, jumps and memory-mapped I/O |
| [05](05) | [CPU](05/CPU.hdl), [memory](05/Memory.hdl) and [complete computer](05/Computer.hdl) | Instruction decoding, and an architecture with separate instruction and data memories |
| [06](06/HackAssembler) | Hack [assembler](06/HackAssembler/src) in Java | Translating a symbolic language into machine code |

## Two things worth a look

**The CPU** ([`05/CPU.hdl`](05/CPU.hdl)). The instruction bits directly drive the ALU, register writes and jumps. Each instruction executes in one cycle. The jump condition is computed with a handful of gates from the ALU's two flags (zero result, negative result).

**The assembler** ([`06/HackAssembler/src`](06/HackAssembler/src)). Written in Java with no external dependencies, it works in two passes:

1. The first records the address of each label, so a program can jump to a label defined further down.
2. The second translates the instructions and assigns addresses to variables, starting at 16.

Errors report the line number in the source file, and the `.hack` file is only written if the whole program is valid.

For example, `D=D+A` becomes `1110000010010000`:

```
111   0 000010   010    000
      comp       dest   jump
      D+A        D      none
```

## Try it

**Assemble a program** (Java 25 or later), from the repository root:

```bash
javac -d out 06/HackAssembler/src/*.java
java -cp out Main 04/Mult.asm    # generates 04/Mult.hack
```

**Simulate the chips and run the programs**: load the `.hdl`, `.asm` or `.hack` files into the [Nand2Tetris online IDE](https://nand2tetris.github.io/web-ide/). `Mult` computes `R2 = R0 × R1`. `Fill` blackens the screen for as long as a key is held down.

## Credits

The course provides the specifications, along with the interfaces and header comments of the `.hdl` files. The chip implementations, the `Mult` and `Fill` programs and the assembler are my own work.
