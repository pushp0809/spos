import java.io.*;
import java.util.*;

public class assem {
    int lc = 0;
    int libtab_ptr = 0, pooltab_ptr = 0;
    int symIndex = 0, litIndex = 0;
    LinkedHashMap<String, TableRow> SYMTAB;
    ArrayList<TableRow> LITTAB;
    ArrayList<Integer> POOLTAB;
    private BufferedReader br;

    public assem() {
        SYMTAB = new LinkedHashMap<>();
        LITTAB = new ArrayList<>();
        POOLTAB = new ArrayList<>();
        lc = 0;
        POOLTAB.add(0);
    }

    public static void main(String[] args) {
        assem one = new assem();
        try {
            one.parseFile();
        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }

    public void parseFile() throws Exception {
        String prev = "";
        String line, code;
        br = new BufferedReader(new FileReader("input.asm"));
        BufferedWriter bw = new BufferedWriter(new FileWriter("IC.txt"));
        instructiontable lookup = new instructiontable();
        while ((line = br.readLine()) != null) {
            String parts[] = line.split("\\s+");
            if (!parts[0].isEmpty()) {
                if (SYMTAB.containsKey(parts[0]))
                    SYMTAB.put(parts[0], new TableRow(parts[0], lc, SYMTAB.get(parts[0]).getIndex()));
                else
                    SYMTAB.put(parts[0], new TableRow(parts[0], lc, ++symIndex));
            }

            if (parts[1].equals("LTORG")) {
                int ptr = POOLTAB.get(pooltab_ptr);
                for (int j = ptr; j < libtab_ptr; j++) {
                    lc++;
                    LITTAB.set(j, new TableRow(LITTAB.get(j).getSymbol(), lc));
                    code = "(DL,07)\t(C," + LITTAB.get(j).symbol + ")";
                    bw.write(code + "\n");
                }
                lc++;
                pooltab_ptr++;
                POOLTAB.add(libtab_ptr);
            }
            if (parts[1].equals("START")) {
                lc = expr(parts[2]);
                code = "(AD,01)\t(C," + lc + ")";
                bw.write(code + "\n");
                prev = "START";
            } else if (parts[1].equals("ORIGIN")) {
                lc = expr(parts[2]);
                String splits[] = parts[2].split("\\+");
                code = "(AD,04)\t(C, " + (SYMTAB.get(splits[0]).getAddess() + Integer.parseInt(splits[1])) + ")";
                bw.write(code + "\n");
            }

            if (parts[1].equals("EQU")) {
                int loc = expr(parts[2]);
                if (parts[2].contains("+")) {
                    String splits[] = parts[2].split("\\+");
                    code = "(AD,03)\t(C, " + (SYMTAB.get(splits[0]).getAddess() + Integer.parseInt(splits[1])) + ")";
                } else if (parts[2].contains("-")) {
                    String splits[] = parts[2].split("\\-");
                    code = "(AD,03)\t(S," + SYMTAB.get(splits[0]).getIndex() + ")-" + Integer.parseInt(splits[1]);
                } else {
                    code = "(AD,03)\t(C," + Integer.parseInt(parts[2]) + ")";
                }
                bw.write(code + "\n");
                if (SYMTAB.containsKey(parts[0]))
                    SYMTAB.put(parts[0], new TableRow(parts[0], loc, SYMTAB.get(parts[0]).getIndex()));
                else
                    SYMTAB.put(parts[0], new TableRow(parts[0], loc, ++symIndex));
            }

            if (parts[1].equals("DC")) {
                lc++;
                int constant = Integer.parseInt(parts[2].replace("'", ""));
                code = "(DL,07)\t(C," + constant + ")";
                bw.write(code + "\n");
            } else if (parts[1].equals("DS")) {
                int size = Integer.parseInt(parts[2].replace("'", ""));
                code = "(DL,06)\t(C," + size + ")";
                bw.write(code + "\n");
                lc = lc + size;
                prev = "";
            }

            if (lookup.getType(parts[1]).equals("IS")) {
                if (lookup.getCode(parts[1]) == 10) {
                    code = "(IS," + lookup.getCode(parts[1]) + ")\t";
                } else {
                    code = "(IS,0" + lookup.getCode(parts[1]) + ")\t";
                }
                int j = 2;
                String code2 = "";
                while (j < parts.length) {
                    parts[j] = parts[j].replace(",", "");
                    if (lookup.getType(parts[j]).equals("RG")) {
                        code2 += "(RG, 0" + lookup.getCode(parts[j]) + ")\t";
                    } else {
                        if (parts[j].contains("=")) {
                            parts[j] = parts[j].replace("=", "").replace("'", "");
                            LITTAB.add(new TableRow(parts[j], -1, ++litIndex));
                            libtab_ptr++;
                            code2 += "(L," + (litIndex - 1) + ")";
                        } else if (SYMTAB.containsKey(parts[j])) {
                            int ind = SYMTAB.get(parts[j]).getIndex();
                            code2 += "(S,0" + ind + ")";
                        } else {
                            SYMTAB.put(parts[j], new TableRow(parts[j], -1, ++symIndex));
                            int ind = SYMTAB.get(parts[j]).getIndex();
                            code2 += "(S,0" + ind + ")";
                        }
                    }
                    j++;
                }
                lc++;
                code = code + code2;
                bw.write(code + "\n");
            }

            if (parts[1].equals("END")) {
                int ptr = POOLTAB.get(pooltab_ptr);
                for (int j = ptr; j < libtab_ptr; j++) {
                    lc++;
                    LITTAB.set(j, new TableRow(LITTAB.get(j).getSymbol(), lc));
                    code = "(DL,07)\t(C," + LITTAB.get(j).symbol + ")";
                    bw.write(code + "\n");
                }
                pooltab_ptr++;
                // POOLTAB.add(libtab_ptr);
                // code = "(AD,02)";
                // bw.write(code + "\n");
            }
        }
        bw.close();
        printSYMTAB();
        PrintLITTAB();
        printPOOLTAB();
    }

    void PrintLITTAB() throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter("LITTAB.txt"));
        System.out.println("\nLiteral Table\n");
        for (int i = 0; i < LITTAB.size(); i++) {
            TableRow row = LITTAB.get(i);
            System.out.println(i + "\t" + row.getSymbol() + "\t" + row.getAddess());
            bw.write((i + 1) + "\t" + row.getSymbol() + "\t" + row.getAddess() + "\n");
        }
        bw.close();
    }

    void printPOOLTAB() throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter("POOLTAB.txt"));
        System.out.println("\nPOOLTAB");
        System.out.println("Index\t#first");
        for (int i = 0; i < POOLTAB.size(); i++) {
            System.out.println(i + "\t" + POOLTAB.get(i));
            bw.write((i + 1) + "\t" + POOLTAB.get(i) + "\n");
        }
        bw.close();
    }

    void printSYMTAB() throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter("SYMTAB.txt"));
        java.util.Iterator<String> iterator = SYMTAB.keySet().iterator();
        System.out.println("SYMBOL TABLE");
        while (iterator.hasNext()) {
            String key = iterator.next().toString();
            TableRow value = SYMTAB.get(key);
            System.out.println(value.getIndex() + "\t" + value.getSymbol() + "\t" + value.getAddess());
            bw.write(value.getIndex() + "\t" + value.getSymbol() + "\t" + value.getAddess() + "\n");
        }
        bw.close();
    }

    public int expr(String str) {
        int temp = 0;
        if (str.contains("+")) {
            String splits[] = str.split("\\+");
            temp = SYMTAB.get(splits[0]).getAddess() + Integer.parseInt(splits[1]);
        } else if (str.contains("-")) {
            String splits[] = str.split("\\-");
            temp = SYMTAB.get(splits[0]).getAddess() - Integer.parseInt(splits[1]);
        } else {
            temp = Integer.parseInt(str);
        }
        return temp;
    }
}

class instructiontable {
    String[][] table;

    public instructiontable() {
        // Total entries = 11 (IS) + 5 (AD) + 2 (DL) + 3 (RG) + 7 (CC) = 28
        table = new String[][] {
                // IS
                { "0", "STOP", "0" },
                { "1", "MOVER", "1" },
                { "2", "MOVEM", "2" },
                { "3", "ADD", "3" },
                { "4", "SUB", "4" },
                { "5", "MULT", "5" },
                { "6", "DIV", "6" },
                { "7", "BC", "7" },
                { "8", "COMP", "8" },
                { "9", "PRINT", "9" },
                { "10", "READ", "10" },

                // AD
                { "11", "START", "1" },
                { "12", "END", "2" },
                { "13", "EQU", "3" },
                { "14", "ORIGIN", "4" },
                { "15", "LTORG", "5" },

                // DL
                { "16", "DS", "6" },
                { "17", "DC", "7" },

                // RG
                { "18", "AREG", "1" },
                { "19", "BREG", "2" },
                { "20", "CREG", "3" },

                // CC
                { "21", "LT", "1" },
                { "22", "LE", "2" },
                { "23", "EQ", "3" },
                { "24", "GT", "4" },
                { "25", "GE", "5" },
                { "26", "NE", "6" },
                { "27", "ANY", "7" }
        };
    }

    public String getType(String s) {
        s = s.toUpperCase();
        if (contains(s, 11, 15))
            return "AD";
        if (contains(s, 0, 10))
            return "IS";
        if (contains(s, 21, 27))
            return "CC";
        if (contains(s, 16, 17))
            return "DL";
        if (contains(s, 18, 20))
            return "RG";
        return "";
    }

    public int getCode(String s) {
        s = s.toUpperCase();
        for (String[] row : table) {
            if (row[1].equalsIgnoreCase(s))
                return Integer.parseInt(row[2]);
        }
        return -1;
    }

    public int getSerial(String s) {
        s = s.toUpperCase();
        for (String[] row : table) {
            if (row[1].equalsIgnoreCase(s))
                return Integer.parseInt(row[0]);
        }
        return -1;
    }

    private boolean contains(String s, int startIndex, int endIndex) {
        for (int i = startIndex; i <= endIndex; i++) {
            if (table[i][1].equalsIgnoreCase(s))
                return true;
        }
        return false;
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
