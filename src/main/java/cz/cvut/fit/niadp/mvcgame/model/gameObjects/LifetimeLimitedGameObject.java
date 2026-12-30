package cz.cvut.fit.niadp.mvcgame.model.gameObjects;

import cz.cvut.fit.niadp.mvcgame.model.Position;
import cz.cvut.fit.niadp.mvcgame.sprite.Size;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public abstract class LifetimeLimitedGameObject extends GameObject {

    private LocalDateTime bornAt;

    protected LifetimeLimitedGameObject(Position initPosition, Size size) {
        super(initPosition, size);
        bornAt = LocalDateTime.now();
    }
    public long getAge() {
        return ChronoUnit.MILLIS.between(bornAt, LocalDateTime.now());
    }
    // used when an object is restored from a snapshot, the age continues from the saved value
    public void setAge(long ageMillis) {
        bornAt = LocalDateTime.now().minus(ageMillis, ChronoUnit.MILLIS);
    }

}
