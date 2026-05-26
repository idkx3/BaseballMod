package idkidkidk.baseballscore;

public class Team {
    private int gamesWon;
    private int gamesLost;
    private double winLossPct;
    private String streak;


    public Team(int gamesWon,int gamesLost,double winLossPct,String streak) {
        this.gamesWon = gamesWon;
        this.gamesLost = gamesLost;
        this.winLossPct = winLossPct;
        this.streak = streak;

    }

    public int getGamesWon() {
        return gamesWon;
    }

    public int getGamesLost() {
        return gamesLost;
    }

    public double getWinLossPct() {
        return winLossPct;
    }

    public String getStreak() {
        return streak;
    }

}
