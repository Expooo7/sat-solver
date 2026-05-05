package src;

public class Table {
    public int[][] clauses;
    public int nrVars;
    public int nrClauses;

    public Table(int nrVars, int nrClauses) {
        this.nrVars = nrVars;
        this.nrClauses = nrClauses;
        this.clauses = new int[nrClauses][nrVars];
    }
}