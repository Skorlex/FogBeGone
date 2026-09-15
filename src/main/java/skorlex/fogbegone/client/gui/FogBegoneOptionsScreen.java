package skorlex.fogbegone.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import skorlex.fogbegone.config.ConfigManager;
import skorlex.fogbegone.util.ModOptions;

import java.util.function.Consumer;

public class FogBegoneOptionsScreen extends OptionsSubScreen {

    private Button resetButton;
    private Tooltip resetNormalTooltip;
    private Tooltip resetShiftTooltip;

    public FogBegoneOptionsScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, Component.translatable("fogbegone.options.title"));
    }

    private boolean isShiftDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
    }

    @Override
    protected void addOptions() {
        this.list.addSmall(
                ModOptions.UNDERWATER_FOG_OPACITY,
                ModOptions.LAVA_FOG_OPACITY
        );

        this.list.addSmall(
                ModOptions.RENDER_DARKNESS_FOG,
                ModOptions.RENDER_BLINDNESS_FOG
        );

        Button atmosphericButton = Button.builder(Component.translatable("fogbegone.button.atmospheric"), (btn) -> {
            this.minecraft.gui.setScreen(new AtmosphericFogsScreen(this, this.options));
        }).build();

        this.list.addSmall(java.util.List.of(atmosphericButton));
    }

    @Override
    protected void addFooter() {
        this.resetNormalTooltip = Tooltip.create(Component.translatable("fogbegone.tooltip.reset.normal"));
        this.resetShiftTooltip = Tooltip.create(Component.translatable("fogbegone.tooltip.reset.shift").withStyle(ChatFormatting.RED));

        Button enabledButton = Button.builder(
                        Component.literal("Mod Enabled: " + (ConfigManager.isModEnabled ? "ON" : "OFF")),
                        (button) -> {
                            ConfigManager.isModEnabled = !ConfigManager.isModEnabled;
                            ConfigManager.save();
                            button.setMessage(Component.literal("Mod Enabled: " + (ConfigManager.isModEnabled ? "ON" : "OFF")));
                            this.updateWidgetsActiveState();
                        }
                )
                .tooltip(Tooltip.create(Component.translatable("fogbegone.tooltip.enabled")))
                .build();

        this.resetButton = Button.builder(
                        Component.literal("Reset Defaults"),
                        (button) -> {
                            if (this.isShiftDown()) {
                                ConfigManager.resetToDefaults();
                                this.minecraft.gui.setScreen(new FogBegoneOptionsScreen(this.lastScreen, this.options));
                            }
                        }
                )
                .tooltip(this.resetNormalTooltip)
                .build();

        Button doneButton = Button.builder(
                CommonComponents.GUI_DONE,
                (button) -> this.onClose()
        ).build();

        this.layout.addToFooter(new LayoutElement() {
            private int x, y;

            @Override
            public void setX(int x) { this.x = x; }

            @Override
            public void setY(int y) {
                this.y = y;

                int screenWidth = FogBegoneOptionsScreen.this.width;
                int margin = 20;
                int gap = 8;

                int btnWidth = Math.min(150, (screenWidth - (margin * 2) - (gap * 2)) / 3);

                enabledButton.setWidth(btnWidth);
                FogBegoneOptionsScreen.this.resetButton.setWidth(btnWidth);
                doneButton.setWidth(btnWidth);

                enabledButton.setPosition(margin, y);
                FogBegoneOptionsScreen.this.resetButton.setPosition(margin + btnWidth + gap, y);
                doneButton.setPosition(screenWidth - margin - btnWidth, y);
            }

            @Override
            public int getX() { return this.x; }

            @Override
            public int getY() { return this.y; }

            @Override
            public int getWidth() { return FogBegoneOptionsScreen.this.width; }

            @Override
            public int getHeight() { return 20; }

            @Override
            public void visitWidgets(Consumer<AbstractWidget> consumer) {
                consumer.accept(enabledButton);
                consumer.accept(FogBegoneOptionsScreen.this.resetButton);
                consumer.accept(doneButton);
            }
        });
    }

    @Override
    protected void init() {
        super.init();
        this.updateWidgetsActiveState();
    }

    private void updateWidgetsActiveState() {
        if (this.list != null) {
            // Using 'Object' bypasses the protected access restriction of the internal AbstractEntry class
            for (Object entryObj : this.list.children()) {
                if (entryObj instanceof ContainerEventHandler container) {
                    for (Object childObj : container.children()) {
                        if (childObj instanceof AbstractWidget widget) {
                            widget.active = ConfigManager.isModEnabled;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.resetButton != null) {
            if (this.isShiftDown()) {
                this.resetButton.setTooltip(this.resetShiftTooltip);
            } else {
                this.resetButton.setTooltip(this.resetNormalTooltip);
            }
        }
    }
}