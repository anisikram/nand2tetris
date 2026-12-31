import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Parser implements AutoCloseable {

    private final BufferedReader reader;
    private String nextLine;
    private String currentLine;
    private int linesRead;
    private int nextLineNumber;
    private int currentLineNumber;

    public Parser(String filename) throws IOException {
        this.reader = Files.newBufferedReader(Path.of(filename));
        this.nextLine = readNextInstruction();
    }


    public void advance() throws IOException {
        if (!hasMoreLines()){
            throw new IllegalStateException("No more line to read");
        }
        this.currentLine = this.nextLine;
        this.currentLineNumber = this.nextLineNumber;
        this.nextLine = readNextInstruction();
    }

    public boolean hasMoreLines(){
        return nextLine != null;
    }

    /** Numéro, dans le fichier source, de l'instruction courante. */
    public int lineNumber(){
        return currentLineNumber;
    }

    public String symbol(){
        var type = instructionType();
        return switch (type){
            case A_INSTRUCTION -> currentLine.substring(1);
            case L_INSTRUCTION -> currentLine.substring(1, currentLine.length() - 1);
            case C_INSTRUCTION -> throw new IllegalStateException("symbol() should be called only for A and L instruction");
        };
    }

    public String dest(){
        if (instructionType() != InstructionType.C_INSTRUCTION){
            throw new IllegalStateException("dest should be called only for C-instructions");
        }
        int eqIndex = currentLine.indexOf('=');
        return eqIndex == -1 ? "" : currentLine.substring(0, eqIndex);
    }

    public String comp(){
        if (instructionType() != InstructionType.C_INSTRUCTION){
            throw new IllegalStateException("comp should be called only for C-instructions");
        }
        var eqIndex = currentLine.indexOf('=');
        var semiColonIndex = currentLine.indexOf(';');
        var start = eqIndex == -1 ? 0 : eqIndex+1;
        var end = semiColonIndex == -1 ? currentLine.length() : semiColonIndex;
        return currentLine.substring(start, end);
    }

    public String jump(){
        if (instructionType() != InstructionType.C_INSTRUCTION){
            throw new IllegalStateException("jump should be called only for C-instructions");
        }
        var semiColonIndex = currentLine.indexOf(';');
        return semiColonIndex == -1 ? "" : currentLine.substring(semiColonIndex + 1);
    }

    public InstructionType instructionType(){
        if(currentLine == null){
            throw new IllegalStateException("Current line is null : advance the parser first");
        }

        if(currentLine.startsWith("@")){
            return InstructionType.A_INSTRUCTION;
        } else if (currentLine.startsWith("(") && currentLine.endsWith(")")) {
            return InstructionType.L_INSTRUCTION;
        } else {
            return InstructionType.C_INSTRUCTION;
        }

    }


    private String readNextInstruction() throws IOException {
        String line;
        while ((line = cleanLine(reader.readLine())) != null){
            linesRead++;
            if (!line.isEmpty()) {
                nextLineNumber = linesRead;
                return line;
            }
        }
        return null;
    }

    private String cleanLine(String line){
        if (line == null){
            return null;
        }
        var commentIndex = line.indexOf("//");
        if(commentIndex != -1){
            line = line.substring(0, commentIndex);
        }
        return line.replaceAll("\\s+", "");
    }




    @Override
    public void close() throws IOException {
        this.reader.close();
    }
}
