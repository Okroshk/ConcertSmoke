package fun.cookieworld.concertdisplay;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.MathHelper;

/** Everything a screen shows. Saved to NBT and sent over the network. */
public class ScreenData {
    public static final int MAX_TEXT = 64;
    public static final String[] FONTS = {"zhirnost", "spectral"};

    public String text = "";
    public int color = 0xFF30B0;
    public boolean rainbow = false;
    public int font = 0;
    public int size = 100;
    public int brightness = 100;
    public boolean running = true;

    public ScreenData copy() {
        ScreenData d = new ScreenData();
        d.load(save(new CompoundNBT()));
        return d;
    }

    private void clamp() {
        if (text.length() > MAX_TEXT) {
            text = text.substring(0, MAX_TEXT);
        }
        color &= 0xFFFFFF;
        font = MathHelper.clamp(font, 0, FONTS.length - 1);
        size = MathHelper.clamp(size, 20, 100);
        brightness = MathHelper.clamp(brightness, 10, 100);
    }

    public CompoundNBT save(CompoundNBT tag) {
        tag.putString("Text", text);
        tag.putInt("Color", color);
        tag.putBoolean("Rainbow", rainbow);
        tag.putInt("Font", font);
        tag.putInt("Size", size);
        tag.putInt("Brightness", brightness);
        tag.putBoolean("Running", running);
        return tag;
    }

    public void load(CompoundNBT tag) {
        text = tag.getString("Text");
        color = tag.contains("Color") ? tag.getInt("Color") : 0xFF30B0;
        rainbow = tag.getBoolean("Rainbow");
        font = tag.getInt("Font");
        size = tag.contains("Size") ? tag.getInt("Size") : 100;
        brightness = tag.contains("Brightness") ? tag.getInt("Brightness") : 100;
        running = !tag.contains("Running") || tag.getBoolean("Running");
        clamp();
    }

    void write(PacketBuffer buf) {
        buf.writeUtf(text, MAX_TEXT);
        buf.writeInt(color);
        buf.writeBoolean(rainbow);
        buf.writeVarInt(font);
        buf.writeVarInt(size);
        buf.writeVarInt(brightness);
        buf.writeBoolean(running);
    }

    static ScreenData read(PacketBuffer buf) {
        ScreenData d = new ScreenData();
        d.text = buf.readUtf(MAX_TEXT);
        d.color = buf.readInt();
        d.rainbow = buf.readBoolean();
        d.font = buf.readVarInt();
        d.size = buf.readVarInt();
        d.brightness = buf.readVarInt();
        d.running = buf.readBoolean();
        d.clamp();
        return d;
    }
}
