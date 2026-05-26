package idkidkidk.baseballscore.client;

import idkidkidk.baseballscore.BaseballApi;
import idkidkidk.baseballscore.BaseballScore;
import idkidkidk.baseballscore.Game;
import net.fabricmc.fabric.impl.client.screen.ButtonList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.*;

public class BaseballGameScreen extends Screen {
    private Game game;
    private String teamName;

    private Button awayTeamButton;
    private Button homeTeamButton;
    private Button titleButton;
    public BaseballGameScreen(Component title,String teamName) {
        this.teamName = teamName;

        super(title);
    }

    @Override
    protected void init() {
       game = BaseballApi.GetGame(teamName);
        String message = "";
        if(game == null) {
            message = "not a valid game";
            this.minecraft.getToastManager().addToast(SystemToast.multiline(this.minecraft, SystemToast.SystemToastId.NARRATOR_TOGGLE,Component.nullToEmpty(message), Component.nullToEmpty("Please try again")));
            return;
            //throw new IllegalArgumentException("Not a valid game");
        } else {
             message = game.GetHomeTeam() + " vs " + game.GetAwayTeam() + ' ' + game.getAwayTeamRunsScored() + "-" + game.getHomeTeamRunsScored();
        }
        int btnWidth = 200;
        int btnHeight = 20;
        String awayTeamScore = game.GetAwayTeam() + " ";
        String homeTeamScore = game.GetHomeTeam() +" ";
        for(int i = 0; i<game.getHomeInnings().size(); i++) {
            awayTeamScore += game.getAwayInnings().get(i).getRuns() + " ";
            homeTeamScore += game.getHomeInnings().get(i).getRuns() + " ";


        }
        int scoreHBtnW = (homeTeamScore.length()*20);
        int scoreAwBtnW = (awayTeamScore.length()*20);
        int scoreHBtnH = (homeTeamScore.length());
        int scoreABtnH = (awayTeamScore.length());


         awayTeamButton = Button.builder(Component.literal(awayTeamScore), (button -> {

        })).size(scoreAwBtnW, scoreABtnH).pos((width/2)-(scoreAwBtnW/2), (height/2)-100).build();

         homeTeamButton = Button.builder(Component.literal(homeTeamScore), (button -> {

        })).size(scoreHBtnW, scoreHBtnH).pos((width/2)-(scoreHBtnW/2), (height/2)).build();



         titleButton = Button.builder(Component.literal(message), (button -> {
             BaseballScore.LOGGER.info("REFRESHING!");
            game = BaseballApi.GetGame(teamName);
            String msg =  game.GetHomeTeam() + " vs " + game.GetAwayTeam() + ' ' + game.getAwayTeamRunsScored() + "-" + game.getHomeTeamRunsScored();
            String aScore = game.GetAwayTeam() + " ";
            String hScore = game.GetHomeTeam() +" ";
            for(int i = 0; i<game.getHomeInnings().size(); i++) {
                aScore += game.getAwayInnings().get(i).getRuns() + " ";
                hScore += game.getHomeInnings().get(i).getRuns() + " ";


            }
            awayTeamButton.setMessage(Component.literal(aScore));
            homeTeamButton.setMessage(Component.literal(hScore));
            titleButton.setMessage(Component.literal(msg));
        })).size(btnWidth * 2,btnHeight * 2).pos((width / 2) -(btnWidth) , ( (btnHeight)  ) ).build();

        this.addRenderableWidget(awayTeamButton);
        this.addRenderableWidget(homeTeamButton);
        this.addRenderableWidget(titleButton);

    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void mouseMoved(double x, double y) {
        super.mouseMoved(x, y);

    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);



    }
}
