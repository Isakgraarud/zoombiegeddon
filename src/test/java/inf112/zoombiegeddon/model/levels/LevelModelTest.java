package inf112.zoombiegeddon.model.levels;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.World;
import inf112.zoombiegeddon.model.entity.IEntity;
import inf112.zoombiegeddon.model.entity.IPlayer;
import inf112.zoombiegeddon.model.entity.PhysicsComponent;
import inf112.zoombiegeddon.model.entity.enemies.IEnemy;
import inf112.zoombiegeddon.model.world.luckyblock.LuckyBlockLayerFactory;
import inf112.zoombiegeddon.model.world.physics.WorldPhysics;
import inf112.zoombiegeddon.model.world.triggers.TriggerZone;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LevelModelTest {

    @Test
    void getAllEntitiesReturnsPlayerAndEnemies() throws Exception {
        LevelModel model = newLevelModelWithoutConstructor();

        IPlayer player = mock(IPlayer.class);
        IEnemy enemy1 = mock(IEnemy.class);
        IEnemy enemy2 = mock(IEnemy.class);

        List<IEnemy> enemies = new ArrayList<>();
        enemies.add(enemy1);
        enemies.add(enemy2);

        setField(model, "player", player);
        setField(model, "enemies", enemies);

        List<IEntity> result = model.getAllEntities();

        assertEquals(3, result.size());
        assertSame(player, result.get(0));
        assertSame(enemy1, result.get(1));
        assertSame(enemy2, result.get(2));
    }

    @Test
    void getAllEntitiesReturnsOnlyEnemiesWhenPlayerIsNull() throws Exception {
        LevelModel model = newLevelModelWithoutConstructor();

        IEnemy enemy1 = mock(IEnemy.class);
        IEnemy enemy2 = mock(IEnemy.class);

        List<IEnemy> enemies = new ArrayList<>();
        enemies.add(enemy1);
        enemies.add(enemy2);

        setField(model, "player", null);
        setField(model, "enemies", enemies);

        List<IEntity> result = model.getAllEntities();

        assertEquals(2, result.size());
        assertSame(enemy1, result.get(0));
        assertSame(enemy2, result.get(1));
    }

    @Test
    void updateAdvancesTimeUpdatesPlayerAndStoresTriggerText() throws Exception {
        LevelModel model = newLevelModelWithoutConstructor();

        WorldPhysics physics = mock(WorldPhysics.class);
        IPlayer player = mock(IPlayer.class);
        TriggerZone triggerZone = mock(TriggerZone.class);

        when(player.getPosition()).thenReturn(new Vector2(10f, 20f));
        when(player.getWidth()).thenReturn(4f);
        when(player.getHeight()).thenReturn(6f);
        when(triggerZone.update(any(Rectangle.class), eq(player))).thenReturn("hello");

        setField(model, "physics", physics);
        setField(model, "player", player);
        setField(model, "triggerZone", triggerZone);
        setField(model, "enemies", new ArrayList<IEnemy>());
        setField(model, "levelTime", 0f);

        model.update(0.5f);

        verify(physics).update(0.5f);
        verify(player).update(0.5f);
        verify(triggerZone).update(any(Rectangle.class), eq(player));

        assertEquals(0.5f, model.getLevelTime(), 0.0001f);
        assertEquals("hello", model.getCurrentText());
    }

    @Test
    void updateRemovesDeadEnemiesAndDestroysTheirBodies() throws Exception {
        LevelModel model = newLevelModelWithoutConstructor();

        WorldPhysics physics = mock(WorldPhysics.class);
        World world = mock(World.class);
        when(physics.getWorld()).thenReturn(world);

        IEnemy aliveEnemy = mock(IEnemy.class);
        IEnemy deadEnemy = mock(IEnemy.class);
        PhysicsComponent deadPhysics = mock(PhysicsComponent.class);
        Body deadBody = mock(Body.class);

        when(aliveEnemy.isDead()).thenReturn(false);
        when(deadEnemy.isDead()).thenReturn(true);
        when(deadEnemy.getPhysics()).thenReturn(deadPhysics);
        when(deadPhysics.getBody()).thenReturn(deadBody);

        List<IEnemy> enemies = new ArrayList<>();
        enemies.add(aliveEnemy);
        enemies.add(deadEnemy);

        setField(model, "physics", physics);
        setField(model, "player", null);
        setField(model, "triggerZone", null);
        setField(model, "enemies", enemies);
        setField(model, "levelTime", 0f);

        model.update(1.0f);

        verify(aliveEnemy).update(1.0f);
        verify(deadEnemy).update(1.0f);
        verify(world).destroyBody(deadBody);

        assertEquals(1, model.getEnemies().size());
        assertSame(aliveEnemy, model.getEnemies().get(0));
        assertEquals(1.0f, model.getLevelTime(), 0.0001f);
    }

    @Test
    void gettersReturnInjectedFields() throws Exception {
        LevelModel model = newLevelModelWithoutConstructor();

        WorldPhysics physics = mock(WorldPhysics.class);
        IPlayer player = mock(IPlayer.class);
        TriggerZone triggerZone = mock(TriggerZone.class);
        LuckyBlockLayerFactory luckyBlockFactory = mock(LuckyBlockLayerFactory.class);
        List<IEnemy> enemies = new ArrayList<>();
        String currentText = "test text";
        float levelTime = 12.5f;

        setField(model, "physics", physics);
        setField(model, "player", player);
        setField(model, "triggerZone", triggerZone);
        setField(model, "luckyBlockLayerFactory", luckyBlockFactory);
        setField(model, "enemies", enemies);
        setField(model, "currentText", currentText);
        setField(model, "levelTime", levelTime);

        assertSame(physics, model.getPhysics());
        assertSame(player, model.getPlayer());
        assertSame(triggerZone, model.getTriggerZone());
        assertSame(luckyBlockFactory, model.getLuckyBlockFactory());
        assertSame(enemies, model.getEnemies());
        assertEquals(currentText, model.getCurrentText());
        assertEquals(levelTime, model.getLevelTime(), 0.0001f);
    }

    private static LevelModel newLevelModelWithoutConstructor() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
        return (LevelModel) unsafe.allocateInstance(LevelModel.class);
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = LevelModel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}