package net.torosamy.torosamyEssential.game;

import net.torosamy.torosamyEssential.utils.ConfigUtil;

public enum RockPaperScissorsOption {
    ROCK,
    PAPER,
    SCISSORS;

    public enum Result {
        WIN,
        LOSE,
        TIE;
    }

    public Result result(RockPaperScissorsOption other) {
        if (this == other) {
            return Result.TIE;
        }

        return switch (this) {
            case ROCK -> (other == SCISSORS) ? Result.WIN : Result.LOSE;
            case PAPER -> (other == ROCK) ? Result.WIN : Result.LOSE;
            case SCISSORS -> (other == PAPER) ? Result.WIN : Result.LOSE;
        };
    }


    public String getDisplayName() {
        if (this == ROCK) {
            return ConfigUtil.langConfig.rock;
        }

        if (this == PAPER) {
            return ConfigUtil.langConfig.paper;
        }

        return ConfigUtil.langConfig.scissors;
    }
}