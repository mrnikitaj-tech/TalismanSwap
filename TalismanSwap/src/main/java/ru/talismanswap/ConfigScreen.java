package ru.talismanswap;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    private final Config config = TalismanSwapClient.config;

    private ButtonWidget keyButton;
    private TextFieldWidget firstField;
    private TextFieldWidget secondField;
    private boolean listening;

    public ConfigScreen() {
        super(Text.literal("Talisman Swap"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 110;
        int top = height / 2 - 85;
        listening = false;

        keyButton = addDrawableChild(ButtonWidget.builder(keyText(), button -> {
            listening = true;
            setFocused(null);
            button.setMessage(Text.literal("> Нажмите клавишу <"));
        }).dimensions(left, top + 20, 220, 20).build());

        addDrawableChild(ButtonWidget.builder(modeText(), button -> {
            config.mode = config.mode.next();
            button.setMessage(modeText());
        }).dimensions(left, top + 44, 220, 20).build());

        firstField = nameField(left, top + 84, config.firstName);
        firstField.setChangedListener(value -> config.firstName = value);
        handButton(left + 164, top + 84, firstField);

        secondField = nameField(left, top + 120, config.secondName);
        secondField.setChangedListener(value -> config.secondName = value);
        handButton(left + 164, top + 120, secondField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> close())
                .dimensions(left, top + 152, 220, 20).build());
    }

    private TextFieldWidget nameField(int x, int y, String value) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, 160, 20, Text.literal("Название"));
        field.setMaxLength(128);
        field.setText(value);
        return addDrawableChild(field);
    }

    /** Берёт название из основной руки - удобно для названий с необычными шрифтами. */
    private void handButton(int x, int y, TextFieldWidget field) {
        addDrawableChild(ButtonWidget.builder(Text.literal("Из руки"), button -> {
            if (client == null || client.player == null) return;
            ItemStack stack = client.player.getMainHandStack();
            field.setText(stack.isEmpty() ? "" : Swapper.clean(stack.getName().getString()));
        }).dimensions(x, y, 56, 20).build());
    }

    private Text keyText() {
        return Text.literal("Клавиша свапа: ").append(TalismanSwapClient.swapKey.getBoundKeyLocalizedText());
    }

    private Text modeText() {
        return Text.literal("Режим: " + config.mode.title);
    }

    private void bind(InputUtil.Key key) {
        TalismanSwapClient.swapKey.setBoundKey(key);
        KeyBinding.updateKeysByCode();
        if (client != null) client.options.write();
        listening = false;
        keyButton.setMessage(keyText());
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (listening) {
            InputUtil.Key key = InputUtil.fromKeyCode(input);
            // Esc снимает назначение
            bind(key.getTranslationKey().equals("key.keyboard.escape") ? InputUtil.UNKNOWN_KEY : key);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (listening) {
            bind(InputUtil.Type.MOUSE.createFromCode(click.button()));
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int top = height / 2 - 85;
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Название предмета 1 (пусто = любой)"), width / 2, top + 72, 0xFFAAAAAA);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Название предмета 2 (пусто = любой)"), width / 2, top + 108, 0xFFAAAAAA);
    }

    @Override
    public void removed() {
        config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
