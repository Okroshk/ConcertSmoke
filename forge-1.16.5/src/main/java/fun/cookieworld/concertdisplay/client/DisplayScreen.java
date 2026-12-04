package fun.cookieworld.concertdisplay.client;

import fun.cookieworld.concertdisplay.network.DisplayNetwork;
import fun.cookieworld.concertdisplay.network.SetDisplayTextPacket;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import com.mojang.blaze3d.matrix.MatrixStack;

public class DisplayScreen extends Screen {
    private final BlockPos pos;
    private final String currentText;
    private TextFieldWidget textField;
    public DisplayScreen(BlockPos pos, String currentText) { super(new StringTextComponent("Настройка LED-дисплея")); this.pos = pos; this.currentText = currentText; }
    @Override protected void init() {
        textField = new TextFieldWidget(font, width / 2 - 120, height / 2 - 12, 240, 20, new StringTextComponent("Текст дисплея"));
        textField.setMaxStringLength(64); textField.setText(currentText); children.add(textField); setFocused(textField); textField.setFocus(true);
        addButton(new Button(width / 2 - 60, height / 2 + 20, 120, 20, new StringTextComponent("Сохранить"), b -> save()));
    }
    private void save() { DisplayNetwork.CHANNEL.sendToServer(new SetDisplayTextPacket(pos, textField.getText())); minecraft.displayGuiScreen(null); }
    @Override public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrix); drawCenteredString(matrix, font, "Введите текст для концертного экрана", width / 2, height / 2 - 42, 0xFFFFFF);
        textField.render(matrix, mouseX, mouseY, partialTicks); super.render(matrix, mouseX, mouseY, partialTicks);
    }
    @Override public boolean keyPressed(int key, int scan, int mods) { if (key == 256) { onClose(); return true; } return textField.keyPressed(key, scan, mods) || textField.canWrite() && super.keyPressed(key, scan, mods); }
    @Override public boolean charTyped(char c, int mods) { return textField.charTyped(c, mods) || super.charTyped(c, mods); }
    @Override public boolean isPauseScreen() { return false; }
}
