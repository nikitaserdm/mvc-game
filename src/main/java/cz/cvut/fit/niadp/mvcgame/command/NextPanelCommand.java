package cz.cvut.fit.niadp.mvcgame.command;

import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;

public class NextPanelCommand extends AbstractGameCommand {

    public NextPanelCommand(IGameModel model){
        this.model = model;
    }

    @Override
    protected void execute() {
        model.nextPanel();
    }

    @Override
    public boolean isUndoable() {
        return false;
    }
}
