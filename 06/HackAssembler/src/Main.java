static final int FIRST_VARIABLE_ADDRESS = 16;
static final int MAX_ADDRESS = 32767;

void main(String[] args) throws IOException {
    if (args.length == 0) {
        throw new IllegalArgumentException("No file provided");
    }
    var input = args[0];
    var output = outputName(input);

    var symbols = new SymbolTable();
    collectLabels(input, symbols);
    // Le fichier n'est écrit qu'une fois tout le programme traduit : pas de .hack partiel en cas d'erreur
    Files.write(Path.of(output), translate(input, symbols));
}

String outputName(String input) {
    if (!input.endsWith(".asm")) {
        throw new IllegalArgumentException("Expected a .asm file: " + input);
    }
    return input.substring(0, input.length() - ".asm".length()) + ".hack";
}

void collectLabels(String input, SymbolTable symbols) throws IOException {
    try (var parser = new Parser(input)) {
        var instructionAddress = 0;
        while (parser.hasMoreLines()) {
            parser.advance();
            if (parser.instructionType() != InstructionType.L_INSTRUCTION) {
                instructionAddress++;
                continue;
            }
            var label = parser.symbol();
            if (symbols.contains(label)) {
                throw errorAt(parser, new IllegalArgumentException("Symbol already defined: " + label));
            }
            symbols.addEntry(label, instructionAddress);
        }
    }
}

List<String> translate(String input, SymbolTable symbols) throws IOException {
    var lines = new ArrayList<String>();
    var nextVariableAddress = FIRST_VARIABLE_ADDRESS;
    try (var parser = new Parser(input)) {
        while (parser.hasMoreLines()) {
            parser.advance();
            try {
                switch (parser.instructionType()) {
                    case L_INSTRUCTION -> { }
                    case C_INSTRUCTION -> lines.add(
                            "111" + Code.comp(parser.comp()) + Code.dest(parser.dest()) + Code.jump(parser.jump()));
                    case A_INSTRUCTION -> {
                        var symbol = parser.symbol();
                        if (!isConstant(symbol) && !symbols.contains(symbol)) {
                            symbols.addEntry(symbol, nextVariableAddress++);
                        }
                        lines.add(toBinary(isConstant(symbol)
                                ? Integer.parseInt(symbol)
                                : symbols.getAddress(symbol)));
                    }
                }
            } catch (IllegalArgumentException e) {
                throw errorAt(parser, e);
            }
        }
    }
    return lines;
}

boolean isConstant(String symbol) {
    if (symbol.isEmpty()) {
        throw new IllegalArgumentException("Missing symbol after @");
    }
    var first = symbol.charAt(0);
    return Character.isDigit(first) || first == '-';
}

String toBinary(int address) {
    if (address < 0 || address > MAX_ADDRESS) {
        throw new IllegalArgumentException("Address out of range: " + address);
    }
    return String.format("%16s", Integer.toBinaryString(address)).replace(' ', '0');
}

IllegalArgumentException errorAt(Parser parser, IllegalArgumentException cause) {
    return new IllegalArgumentException("Line " + parser.lineNumber() + ": " + cause.getMessage(), cause);
}
