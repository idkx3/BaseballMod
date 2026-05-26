package idkidkidk.baseballscore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class BaseballApi {
    private static final HttpClient client = HttpClient.newBuilder().build();

    public static int GetWinLossPercent(CommandContext<CommandSourceStack> context) {
        int league = StringArgumentType.getString(context, "league").equalsIgnoreCase("AL") ? 103 : 104;
        String teamName = StringArgumentType.getString(context, "team_name");
        Team team = GetTeamInfo(teamName, league);
        if(team == null) {context.getSource().sendFailure(Component.literal("Could not find that team"));return -1;}
        String msg = teamName + " win loss percentage is " + team.getWinLossPct() + ". They have won " + team.getGamesWon() + " game(s) and lost " + team.getGamesLost();
        context.getSource().sendSuccess(()->Component.literal(msg), false);
        return  1;
    }

    public static int GetGameInfo(CommandContext<CommandSourceStack> context) {
       String teamName = StringArgumentType.getString(context, "team_name");
       Game game  = GetGame(teamName);
       if(game == null) {context.getSource().sendFailure(Component.literal("Could not find that game")); return -1;}
       String msg = game.GetWinningTeam() + " won this game " + game.getHomeTeamRunsScored() + "-" + game.getAwayTeamRunsScored();
       context.getSource().sendSuccess(()->Component.literal(msg), false);
        return 1;
    }



    public static Team GetTeamInfo(String teamName, int league) {

        //BaseballScore.LOGGER.info(teamName + " " + league);
        double winningPercent = -1.0;
        HttpRequest request =HttpRequest
                .newBuilder().
                uri(URI.create("https://statsapi.mlb.com/api/v1/standings?leagueId="+league))
                .header("Accept","application/json")
                .GET()
                .build();
        HttpResponse<String> response;

        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());


            ObjectMapper mapper = new ObjectMapper();
            JsonNode root;

            root = mapper.readTree(response.body());

            var records = root.path("records");
            for (int i = 0; i < records.size(); i++) {
                var teamRecords = records.path(i).path("teamRecords");
                for (int j = 0; j < teamRecords.size(); j++) {
                    //BaseballScore.LOGGER.error(j + " " + i);
                    if (!teamName.contains(teamRecords.path(j).path("team").path("name").asText().replace(" ", "_"))) {
                        //BaseballScore.LOGGER.info(teamRecords.path(j).path("team").path("name").asText() + " " + teamName);
                        continue;
                    }
                    var leagueRecord = teamRecords.path(j).path("leagueRecord");
                    //BaseballScore.LOGGER.info("FOUND IT: ");
                    var tripleT = leagueRecord.path("pct").asDouble();
                    int gamesLost = leagueRecord.path("losses").asInt();
                    int gamesWon = leagueRecord.path("wins").asInt();
                    String streak = teamRecords.path(j).path("streak").path("streakCode").asText();
                    //context.getSource().sendSuccess(()->Component.literal(msg), false);

                    return new Team(gamesWon, gamesLost, tripleT, streak);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //context.getSource().sendFailure(Component.literal("Could not find " + teamName + "'s winning percentage"));
        return null;
    }

    public static Game GetGame(String teamName) {
        HttpClient client;
        try {
            client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://statsapi.mlb.com/api/v1/schedule?sportId=1"))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());
            var thing = root.path("dates").path(0).path("games");
            for (JsonNode node : thing) {
                var homeTeam = node.path("teams").path("home").path("team").path("name").asText();
                var awayTeam = node.path("teams").path("away").path("team").path("name").asText();
                if (!homeTeam.toLowerCase().contains(teamName.toLowerCase()) && !awayTeam.toLowerCase().contains(teamName.toLowerCase())) {
                    //BaseballScore.LOGGER.info(awayTeam + " " +homeTeam + " " + teamName);
                    continue;
                }
                int gamePk = node.path("gamePk").asInt();
                //https://statsapi.mlb.com/api/v1/game/822813/boxscore
                HttpRequest infoRequest = HttpRequest.newBuilder()
                        .uri(URI.create("https://statsapi.mlb.com/api/v1/game/" + gamePk +"/linescore"))
                        .header("Accept","application/json")
                        .GET()
                        .build();
                HttpResponse<String> gameStatsResponse = client.send(infoRequest, HttpResponse.BodyHandlers.ofString());

                JsonNode root2 = mapper.readTree(gameStatsResponse.body()).path("innings");

                ArrayList<Inning> awayInnings = new ArrayList<Inning>();
                ArrayList<Inning> homeInnings = new ArrayList<Inning>();
                int homeTeamRunsScored = 0;
                int awayTeamRunsScored = 0;
                for(int i = 0; i<root2.size(); i++) {
                    var inning = root2.path(i);
                    int homeRunsScored = inning.path("home").path("runs").asInt();
                    int homeHits = inning.path("home").path("hits").asInt();
                    int homeErros = inning.path("home").path("errors").asInt();
                    int homeLeftOnBase = inning.path("home").path("leftOnBase").asInt();

                    int awayRunsScored = inning.path("away").path("runs").asInt();
                    int awayHits = inning.path("away").path("hits").asInt();
                    int awayErrors = inning.path("away").path("errors").asInt();
                    int awayLeftOnBase = inning.path("away").path("leftOnBase").asInt();

                     homeInnings.add(new Inning(homeRunsScored, homeHits, homeErros, homeLeftOnBase));
                     awayInnings.add(new  Inning(awayRunsScored, awayHits, awayErrors, awayLeftOnBase));
                     homeTeamRunsScored += homeRunsScored;
                     awayTeamRunsScored += awayRunsScored;
                }


                Game g = new Game(homeTeam, awayTeam, homeTeamRunsScored, awayTeamRunsScored, awayInnings, homeInnings, gamePk);
                return  g;

            }
        } catch(Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public static HttpClient getClient() {
        return client;
    }


}
