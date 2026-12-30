package cz.cvut.fit.niadp.mvcgame.command;

import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;

public class RestartLevelCommand extends AbstractGameCommand {

    public RestartLevelCommand(IGameModel model){
        this.model = model;
    }

    @Override
    protected void execute() {
        model.restartLevel();
    }

    // a restart replaces the whole state, a small memento cannot undo it
    @Override
    public boolean isUndoable() {
        return false;
    }
}
