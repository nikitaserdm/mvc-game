package cz.cvut.fit.niadp.mvcgame.model.gameObjects.panels;

import cz.cvut.fit.niadp.mvcgame.config.MvcGameKeys;
import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.model.gameObjects.AbstractPanel;

import java.util.List;

public class ControlsPanel extends AbstractPanel {

    public ControlsPanel(Position position) {
        super(position);
    }

    @Override
    public List<String> getLines() {
        return List.of(
                MvcGameKeys.UP_KEY + " / " + MvcGameKeys.DOWN_KEY + " - move cannon",
                MvcGameKeys.SPACE_KEY + " - shoot",
                MvcGameKeys.AIM_UP_KEY + " / " + MvcGameKeys.AIM_DOWN_KEY + " - aim up / down",
                MvcGameKeys.POWER_UP_KEY + " / " + MvcGameKeys.POWER_DOWN_KEY + " - power up / down",
                MvcGameKeys.TOGGLE_MOVING_STRATEGY_KEY + " - moving strategy",
                MvcGameKeys.TOGGLE_SHOOTING_MODE_KEY + " - shooting mode",
                MvcGameKeys.STORE_GAME_SNAPSHOT_KEY + " - save snapshot",
                MvcGameKeys.RESTORE_GAME_SNAPSHOT_KEY + " - load snapshot",
                MvcGameKeys.UNDO_LAST_COMMAND_KEY + " - undo last action",
                MvcGameKeys.RESTART_LEVEL_KEY + " - restart level",
                MvcGameKeys.TOGGLE_PANEL_KEY + " - next panel",
                MvcGameKeys.ESCAPE_KEY + " - exit"
        );
    }
}
