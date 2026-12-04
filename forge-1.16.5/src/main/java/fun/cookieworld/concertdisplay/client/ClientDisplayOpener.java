package fun.cookieworld.concertdisplay.client;

import fun.cookieworld.concertdisplay.tile.DisplayTileEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;

public final class ClientDisplayOpener {
    private ClientDisplayOpener() {}
    public static void open(BlockPos pos, String text) { Minecraft.getInstance().displayGuiScreen(new DisplayScreen(pos, text)); }
}
