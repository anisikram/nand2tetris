public class Code {

    public static String dest(String symbolicDest) {
        if (symbolicDest.isEmpty()) {
            return "000";
        }
        return switch (symbolicDest) {
            case "M" -> "001";
            case "D" -> "010";
            case "DM", "MD" -> "011";
            case "A" -> "100";
            case "AM" -> "101";
            case "AD" -> "110";
            case "ADM", "AMD" -> "111";
            default -> throw new IllegalArgumentException("Unrecognized dest symbol: " + symbolicDest);
        };
    }

    public static String comp(String symbolicComp) {
        var a = symbolicComp.contains("M") ? "1" : "0";
        var normalized = symbolicComp.replace("M", "A");

        var cParts =
                switch (normalized) {
                    case "0" -> "101010";
                    case "1" -> "111111";
                    case "-1" -> "111010";
                    case "D" -> "001100";
                    case "A" -> "110000";
                    case "!D" -> "001101";
                    case "!A" -> "110001";
                    case "-D" -> "001111";
                    case "-A" -> "110011";
                    case "D+1" -> "011111";
                    case "A+1" -> "110111";
                    case "D-1" -> "001110";
                    case "A-1" -> "110010";
                    case "D+A" -> "000010";
                    case "D-A" -> "010011";
                    case "A-D" -> "000111";
                    case "D&A" -> "000000";
                    case "D|A" -> "010101";
                    default -> throw new IllegalArgumentException("Unrecognized comp symbol: " + symbolicComp);
                };

        return a + cParts;
    }

    public static String jump(String symbolicJump){
        if (symbolicJump.isEmpty()){
            return "000";
        }
        return switch (symbolicJump) {
            case "JGT" -> "001";
            case "JEQ" -> "010";
            case "JGE" -> "011";
            case "JLT" -> "100";
            case "JNE" -> "101";
            case "JLE" -> "110";
            case "JMP" -> "111";
            default -> throw new IllegalArgumentException("Unrecognized jump symbol: " + symbolicJump);
        };
    }
}
