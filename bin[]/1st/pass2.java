import java.io.*;
import java.util.*;

public class pass2 {
    LinkedHashMap<Integer, TableRow> SYMTAB;
    ArrayList<TableRow> LITTAB;
    ArrayList<Integer> POOLTAB;
    private BufferedReader br;

    public pass2() {
        SYMTAB = new LinkedHashMap<>();
        LITTAB = new ArrayList<>();
        POOLTAB = new ArrayList<>();
    }

    public static void main(String[] args) {
        pass2 assembler = new pass2();
        try {
            assembler.loadTables();
            assembler.generateMachineCode();
            System.out.println("\nMachine code generated successfully in 'output.txt'");
        } catch (Exception e) {
            System.out.println("Error: " + e);
            e.printStackTrace();
        }
    }

    public void loadTables() throws IOException {
        // Load Symbol Table
        br = new BufferedReader(new FileReader("SYMTAB.txt"));
        String line;
        System.out.println("Loading Symbol Table...");
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
                int index = Integer.parseInt(parts[0]);
                String symbol = parts[1];
                int address = Integer.parseInt(parts[2]);
                SYMTAB.put(index, new TableRow(symbol, address, index));
            }
        }
        br.close();

        // Load Literal Table
        br = new BufferedReader(new FileReader("LITTAB.txt"));
        System.out.println("Loading Literal Table...");
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
                String literal = parts[1];
                int address = Integer.parseInt(parts[2]);
                LITTAB.add(new TableRow(literal, address));
            }
        }
        br.close();

        // Load Pool Table
        br = new BufferedReader(new FileReader("POOLTAB.txt"));
        System.out.println("Loading Pool Table...");
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\s+");
            if (parts.length >= 2) {
                POOLTAB.add(Integer.parseInt(parts[1]));
            }
        }
        br.close();
        System.out.println("All tables loaded successfully!\n");
    }

    public void generateMachineCode() throws IOException {
        br = new BufferedReader(new FileReader("IC.txt"));
        BufferedWriter bw = new BufferedWriter(new FileWriter("output.txt"));
        BufferedWriter logWriter = new BufferedWriter(new FileWriter("pass2_log.txt"));

        String line;
        int lc = 0;

        System.out.println("Generating Machine Code...\n");
        System.out.println("LC\tMachine Code\tIntermediate Code");
        System.out.println("==================================================");

        logWriter.write("PASS 2 - MACHINE CODE GENERATION\n");
        logWriter.write("==================================================\n\n");
        logWriter.write("LC\tMachine Code\t\tIntermediate Code\n");
        logWriter.write("--------------------------------------------------\n");

        while ((line = br.readLine()) != null) {
            String machineCode = "";
            line = line.trim();

            if (line.isEmpty())
                continue;

            // Parse the intermediate code
            if (line.startsWith("(AD,01)")) {
                // START directive - get location counter
                if (line.contains("(C,")) {
                    int start = line.indexOf("(C,") + 3;
                    int end = line.indexOf(")", start);
                    String lcStr = line.substring(start, end).trim();
                    lc = Integer.parseInt(lcStr);
                }
                logWriter.write("\t\t\t\t" + line + " (START)\n");
                continue;
            } else if (line.startsWith("(AD,02)")) {
                // END directive
                logWriter.write("\t\t\t\t" + line + " (END)\n");
                break;
            } else if (line.startsWith("(AD,03)")) {
                // ORIGIN directive - update location counter
                if (line.contains("(C,")) {
                    int start = line.indexOf("(C,") + 3;
                    int end = line.indexOf(")", start);
                    String lcStr = line.substring(start, end).trim();
                    lc = Integer.parseInt(lcStr);
                }
                logWriter.write("\t\t\t\t" + line + " (ORIGIN)\n");
                continue;
            } else if (line.startsWith("(AD,04)")) {
                // EQU directive
                logWriter.write("\t\t\t\t" + line + " (EQU)\n");
                continue;
            } else if (line.startsWith("(AD,05)")) {
                // LTORG directive
                logWriter.write("\t\t\t\t" + line + " (LTORG)\n");
                continue;
            } else if (line.startsWith("(DL,06)")) {
                // DS - Data Storage (reserve space)
                if (line.contains("(C,")) {
                    int start = line.indexOf("(C,") + 3;
                    int end = line.indexOf(")", start);
                    String sizeStr = line.substring(start, end).trim();
                    int size = Integer.parseInt(sizeStr);
                    for (int i = 0; i < size; i++) {
                        // machineCode = String.format("%03d) -- No data --", lc);
                        // System.out.println(machineCode + "\t" + line);
                        // bw.write("-- No data --\n");
                        // logWriter.write(lc + "\t" + "-- No data --\t\t" + line + "\n");
                        lc++;
                    }
                }
                continue;
            } else if (line.startsWith("(DL,07)")) {
                // DC - Data Constant
                if (line.contains("(C,")) {
                    int start = line.indexOf("(C,") + 3;
                    int end = line.indexOf(")", start);
                    String constant = line.substring(start, end).trim();
                    machineCode = String.format("%03d) 00 0 %s", lc, String.format("%03d", Integer.parseInt(constant)));
                    System.out.println(machineCode + "\t" + line);
                    bw.write("00 0 " + String.format("%03d", Integer.parseInt(constant)) + "\n");
                    logWriter.write(lc + "\t" + "00 0 " + String.format("%03d", Integer.parseInt(constant)) + "\t\t"
                            + line + "\n");
                    lc++;
                }
                continue;
            } else if (line.startsWith("(IS,")) {
                // Imperative Statement
                machineCode = processMachineInstruction(line, lc);
                System.out.println(machineCode + "\t" + line);
                bw.write(machineCode.substring(5) + "\n");
                logWriter.write(lc + "\t" + machineCode.substring(5) + "\t\t" + line + "\n");
                lc++;
            }
        }

        br.close();
        bw.close();
        logWriter.close();

        System.out.println("==================================================");
    }

    private String processMachineInstruction(String line, int lc) {
        StringBuilder machineCode = new StringBuilder(String.format("%03d) ", lc));

        // Extract opcode
        String opcode = line.substring(line.indexOf("(IS,") + 4, line.indexOf(")", line.indexOf("(IS,")));
        machineCode.append(opcode).append(" ");

        // Extract register if present
        if (line.contains("(RG,")) {
            int rgStart = line.indexOf("(RG,") + 4;
            int rgEnd = line.indexOf(")", rgStart);
            String register = line.substring(rgStart, rgEnd).trim();
            machineCode.append(register).append(" ");
        } else {
            machineCode.append("0 ");
        }

        // Extract operand (Symbol or Literal)
        if (line.contains("(S,")) {
            int symStart = line.indexOf("(S,") + 3;
            int symEnd = line.indexOf(")", symStart);
            String symIndex = symEnd > symStart ? line.substring(symStart, symEnd).trim() : "0";
            try {
                int index = Integer.parseInt(symIndex);
                if (SYMTAB.containsKey(index)) {
                    int address = SYMTAB.get(index).getAddess();
                    machineCode.append(String.format("%03d", address));
                } else {
                    machineCode.append("000");
                }
            } catch (NumberFormatException e) {
                machineCode.append("000");
            }
        } else if (line.contains("(L,")) {
            int litStart = line.indexOf("(L,") + 3;
            int litEnd = line.indexOf(")", litStart);
            String litIndex = litEnd > litStart ? line.substring(litStart, litEnd).trim() : "0";
            try {
                int index = Integer.parseInt(litIndex);
                if (index < LITTAB.size()) {
                    int address = LITTAB.get(index).getAddess();
                    machineCode.append(String.format("%03d", address));
                } else {
                    machineCode.append("000");
                }
            } catch (NumberFormatException e) {
                machineCode.append("000");
            }
        } else if (line.contains("(C,")) {
            int constStart = line.lastIndexOf("(C,") + 3;
            int constEnd = line.indexOf(")", constStart);
            String constant = constEnd > constStart ? line.substring(constStart, constEnd).trim() : "0";
            machineCode.append(String.format("%03d", Integer.parseInt(constant)));
        } else {
            machineCode.append("000");
        }

        return machineCode.toString();
    }
}

class TableRow {
    String symbol;
    int addess, index;

    public String getSymbol() {
        return symbol;
    }

    public TableRow(String symbol, int addess) {
        super();
        this.symbol = symbol;
        this.addess = addess;
        index = 0;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public TableRow(String symbol, int addess, int index) {
        super();
        this.symbol = symbol;
        this.addess = addess;
        this.index = index;
    }

    public int getAddess() {
        return addess;
    }

    public void setAddess(int addess) {
        this.addess = addess;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
}
