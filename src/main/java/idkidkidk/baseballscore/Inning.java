package idkidkidk.baseballscore;

public class Inning {
    private int runs;
    private int hits;
    private int errors;
    private int leftOnBase;

    public Inning(int runs, int hits, int errors, int leftOnBase) {
        this.runs = runs;
        this.hits = hits;
        this.errors = errors;
        this.leftOnBase = leftOnBase;
    }

    public int getRuns() {
        return runs;
    }

    public int getHits() {
        return hits;
    }

    public int getErrors() {
        return errors;
    }

    public int getLeftOnBase() {
        return leftOnBase;
    }
}
