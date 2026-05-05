package src;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

//  p cnf 3 2
//  1 2 −3 0
//  −2 3 0

public class Main {

    /**
     * @return return 0 for ok return 1 for false clause detected
     */
    public static int verifyUnitaryClauses(Table formula, int[] partialAssignment) {
        boolean change;
        int[] oldPartialAssignment = new int[partialAssignment.length];
        System.arraycopy(partialAssignment, 0, oldPartialAssignment, 0, partialAssignment.length);
        do {
            change = false;
            for (int i = 0; i < formula.nrClauses; ++i) {
                int varToAdd = 0;
                int nrVarsToAdd = 0;
                boolean exitcond = false;
                for (int j = 0; j < formula.nrVars; ++j) {
                    if (formula.clauses[i][j] == 0) {
                        continue;
                    }
                    if (formula.clauses[i][j] == partialAssignment[j]) {
                        exitcond = true;
                        break;
                    }
                    if (0 == partialAssignment[j]) {
                        varToAdd = formula.clauses[i][j];
                        nrVarsToAdd++;
                    }
                    if (nrVarsToAdd > 1) {
                        break;
                    }
                }
                if (nrVarsToAdd == 1 && !exitcond) {
                    partialAssignment[Math.abs(varToAdd) - 1] = varToAdd;
                    change = true;
                    if (verifyFalseClauses(formula, partialAssignment) == 1) {
                        System.arraycopy(oldPartialAssignment, 0, partialAssignment, 0, partialAssignment.length);
                        return 1;
                    }
                }
            }
        }while(change);

        return 0;
    }

    /**
     * @return 0 if no false clause is detected, 1 if a false clause is detected.
     */
    public static int verifyFalseClauses(Table formula, int[] partialAssignment) {
        int hasFalseClause = 0;
        for (int i = 0; i < formula.nrClauses; ++i) {
            for (int j = 0; j < formula.nrVars; ++j) {
                if (formula.clauses[i][j] == 0) {
                    continue;
                }
                if (partialAssignment[j] == 0) {
                    hasFalseClause = 0;
                    break;
                }
                if (partialAssignment[j] == formula.clauses[i][j]) {
                    hasFalseClause = 0;
                    break;
                }
                hasFalseClause = 1;
            }
            if (hasFalseClause == 1) {
                return 1;
            }
        }
        return 0;
    }

    public static int recurse_func(Table formula, int[] partialAssignment) {
        /*
        * caz in care o clauza este falsificata de asignarea partiala
         */
        int deadNode = verifyFalseClauses(formula, partialAssignment);
        if (deadNode == 1) {
            return -1;
        }

        /*
        *  save old array to copy it back in case of deadNode when recursing
         */
        int[] oldPartialAssignment = new int[partialAssignment.length];
        System.arraycopy(partialAssignment, 0, oldPartialAssignment, 0, partialAssignment.length);

        /*
        *  verify unitary propagation
         */
        deadNode = verifyUnitaryClauses(formula, partialAssignment);
        if (deadNode == 1) {
            return -1;
        }

        /*
        * caz in care am gasit o solutie (avem toate variabilele asignate)
        * */
        boolean assignmentComplete = true;
        for (int i = 0; i < formula.nrVars; i++) {
            if (partialAssignment[i] == 0) {
                assignmentComplete = false;
                break;
            }
        }
        if (assignmentComplete) {
            return 1;
        }

        for (int i = 0; i < formula.nrVars; i++) {
            if (partialAssignment[i] == 0) {
                partialAssignment[i] = i + 1;
                if (recurse_func(formula, partialAssignment) == 1) {
                    return 1;
                }
                partialAssignment[i] = -(i + 1);
                if (recurse_func(formula, partialAssignment) == 1) {
                    return 1;
                }
                System.arraycopy(oldPartialAssignment, 0, partialAssignment, 0, partialAssignment.length);
                return -1;
            }
        }
        return 0;
    }

    public static int[] recurenceStart(Table formula) {
        int[] partialAssignment = new int[formula.nrVars];

        if (recurse_func(formula, partialAssignment) == 1)
            return partialAssignment;

        return null;
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Java: Please provide a file path as the " +
                    "first argument and an output file path as the second argument.");
            return;
        }

        String inputFilePath = args[0];
        String outputFilePath = args[1];

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFilePath));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
            String line;
            int nrVars = 0;
            int nrClauses = 0;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("p cnf")) {
                    String[] parts = line.trim().split("\\s+");
                    nrVars = Integer.parseInt(parts[2]);
                    nrClauses = Integer.parseInt(parts[3]);
                    break;
                }
            }

            Table formula = new Table(nrVars, nrClauses);
            // create clause tables as such
            // if we have first clause 1 2 -3
            // we will have clauses[0] = [1, 2, -3]
            // if we have second clause -2 3
            // we will have clauses[1] = [0, -2, 3]
        for (int i = 0; i < nrClauses; i++) {
            line = reader.readLine();
            if (line.startsWith("c")) {
                i--; // Decrement i to ensure the correct number of clauses are read
                continue; // Skip the comment line
            }
            String[] parts = line.trim().split("\\s+");
            for (String part : parts) {
                int var = Integer.parseInt(part);
                if (var != 0) {
                    formula.clauses[i][Math.abs(var) - 1] = var;
                }
            }
        }

            int[] result = recurenceStart(formula);
            if (result != null) {
                writer.write("s SATISFIABLE");
                writer.newLine();
                writer.write("v ");
                for (int literal : result) {
                    writer.write(literal + " ");
                }
            } else {
                writer.write("s UNSATISFIABLE");
            }


        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
