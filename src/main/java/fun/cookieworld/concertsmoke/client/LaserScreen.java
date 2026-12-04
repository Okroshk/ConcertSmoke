package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.ConcertSmoke;
import fun.cookieworld.concertsmoke.LaserContainer;
import fun.cookieworld.concertsmoke.LaserMode;
import fun.cookieworld.concertsmoke.LaserSettings;
import fun.cookieworld.concertsmoke.LaserTile;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class LaserScreen extends MachineScreen<LaserContainer> {
    private final Button[] modeButtons = new Button[LaserMode.values().length];
    private LaserMode mode = LaserMode.FAN;
    private int color = 0x30FF60;
    private int beams = 7;
    private int range = 24;
    private int speed = 35;
    private int aim = 0;
    private int thickness = 3;
    private boolean loaded = false;

    public LaserScreen(LaserContainer menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        TileEntity tile = minecraft.level.getBlockEntity(menu.pos());
        if (!loaded && tile instanceof LaserTile) {
            LaserTile laser = (LaserTile) tile;
            mode = laser.mode();
            color = laser.color();
            beams = laser.beams();
            range = laser.range();
            speed = laser.speed();
            aim = laser.aim();
            thickness = laser.thickness();
            loaded = true;
        }
        for (LaserMode value : LaserMode.values()) {
            modeButtons[value.ordinal()] = addButton(new Button(leftPos + 10 + value.ordinal() * 67, topPos + 20, 66, 20,
                    new TranslationTextComponent(value.translationKey()), button -> {
                mode = value;
                dirty = true;
                updateModeButtons();
            }));
        }
        updateModeButtons();
        addSlider(42, 1, LaserTile.MAX_BEAMS, beams, v -> beams = v,
                v -> new TranslationTextComponent("gui.concertsmoke.laser.beams", v));
        addSlider(64, LaserTile.MIN_RANGE, LaserTile.MAX_RANGE, range, v -> range = v,
                v -> new TranslationTextComponent("gui.concertsmoke.laser.range", v));
        addSlider(86, 0, 100, speed, v -> speed = v,
                v -> new TranslationTextComponent("gui.concertsmoke.laser.speed", v));
        addSlider(108, 1, LaserTile.MAX_THICKNESS, thickness, v -> thickness = v,
                v -> new TranslationTextComponent("gui.concertsmoke.laser.thickness", v));
        addButton(new Button(leftPos + 10, topPos + 130, 200, 20, aimLabel(), button -> {
            aim = (aim + 1) % (LaserTile.AIM_ALL + 1);
            dirty = true;
            button.setMessage(aimLabel());
        }));
        addPresets(154, preset -> color = preset);
        addStartStop();
    }

    private ITextComponent aimLabel() {
        return new TranslationTextComponent("gui.concertsmoke.laser.aim." + aim);
    }

    private void updateModeButtons() {
        for (LaserMode value : LaserMode.values()) {
            modeButtons[value.ordinal()].active = value != mode;
        }
    }

    @Override
    protected void send(int action) {
        ConcertSmoke.CHANNEL.sendToServer(
                new LaserSettings(menu.pos(), mode.ordinal(), color, beams, range, speed, aim, thickness, action));
        dirty = false;
    }

    @Override
    protected int color() {
        return color;
    }

    @Override
    protected int previewY() {
        return 177;
    }
}
