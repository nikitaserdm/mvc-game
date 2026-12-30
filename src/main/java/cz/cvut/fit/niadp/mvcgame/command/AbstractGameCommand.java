package cz.cvut.fit.niadp.mvcgame.command;

import cz.cvut.fit.niadp.mvcgame.proxy.IGameModel;

public abstract class AbstractGameCommand {
    protected IGameModel model;
    protected Object memento;

    protected abstract void execute();

    public AbstractGameCommand doExecute(){
        // commands that cannot be undone do not need a snapshot
        if (isUndoable())
            memento = model.createMemento();
        execute();
        return this;
    }

    public void unExecute(){
        model.setMemento(memento);
    }

    // not undoable commands are not put on the undo stack
    public boolean isUndoable(){
        return true;
    }
}
