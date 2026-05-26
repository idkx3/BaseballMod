package idkidkidk.baseballscore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
public class Game {
    private int gamePk;
    private String homeTeam;
    private String awayTeam;
    private ArrayList<Inning> awayInnings;
    private ArrayList<Inning> homeInnings;
    private int homeTeamRunsScored;
    private int awayTeamRunsScored;
    //https://statsapi.mlb.com/api/v1/schedule?sportId=1
    //https://statsapi.mlb.com/api/v1.1/game/824108/feed/live
    //https://statsapi.mlb.com/api/v1/game/822813/boxscore
    //teams.away.team.teamstats.batting.runs
    //teams.home.team.teamstatss.batting.runs
    //https://github.com/toddrob99/MLB-StatsAPI/wiki/Endpoints#url-httpsstatsapimlbcomapivergamegamepkfeedlive
    public Game(String homeTeam, String awayTeam, int homeTeamRunsScored, int awayTeamRunsScored, ArrayList<Inning> awayInnings, ArrayList<Inning> homeInnings,int gamePk)  {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.awayInnings = awayInnings;
        this.homeInnings = homeInnings;
        this.homeTeamRunsScored = homeTeamRunsScored;
        this.awayTeamRunsScored = awayTeamRunsScored;
        this.gamePk = gamePk;
    }



   public String GetWinningTeam() {
        return homeTeamRunsScored > awayTeamRunsScored ? homeTeam : awayTeam;
   }

    public String GetHomeTeam() {
        return homeTeam;
    }

    public String GetAwayTeam() {
        return awayTeam;
    }

    public int GetGamePk() {
        return gamePk;
    }

    public int getAwayTeamRunsScored() {
        return awayTeamRunsScored;
    }

    public int getHomeTeamRunsScored() {
        return homeTeamRunsScored;
    }

    public ArrayList<Inning> getAwayInnings() {
        return awayInnings;
    }

    public ArrayList<Inning> getHomeInnings() {
        return homeInnings;
    }
}
