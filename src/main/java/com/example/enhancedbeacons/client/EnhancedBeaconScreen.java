package com.example.enhancedbeacons.client;

import java.util.List;
import java.util.Objects;

import javax.annotation.Nullable;

import com.example.enhancedbeacons.bonus.TierBonus;
import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;
import com.example.enhancedbeacons.menu.EnhancedBeaconMenu;
import com.example.enhancedbeacons.network.SetEnhancedBeaconPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class EnhancedBeaconScreen extends AbstractContainerScreen<EnhancedBeaconMenu> {
    private static final ResourceLocation BUTTON_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
    private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
    private static final ResourceLocation BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button");
    private static final String[] ROMAN = {"I", "II", "III", "IV"};
    private static final int SPACING = 26;
    private static final int BUDGET = EnhancedBeaconBlockEntity.LEVEL_BUDGET;
    private static final int PRIMARY_ROW = 34;
    private static final int SECONDARY_ROW = 94;
    private static final int PASSIVE_ROW = 160;
    private static final int BONUS_COLUMNS = 8;
    private static final int BONUS_ROW_HEIGHT = 24;

    private enum Kind { PRIMARY, SECONDARY }

    private final int cap;
    @Nullable private Holder<MobEffect> primary;
    @Nullable private Holder<MobEffect> secondary;
    private int primaryLevel;
    private int secondaryLevel;
    private Button primaryLevelButton;
    private Button secondaryLevelButton;

    public EnhancedBeaconScreen(EnhancedBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 230;
        this.imageHeight = 264;
        EnhancedBeaconBlockEntity beacon = beacon();
        this.cap = beacon == null ? 1 : beacon.getMaxLevel();
        if (beacon != null) {
            this.primary = beacon.getPrimary();
            this.secondary = beacon.getSecondary();
            this.primaryLevel = clampLevel(beacon.getPrimaryLevel());
            this.secondaryLevel = clampLevel(beacon.getSecondaryLevel());
        } else {
            this.primaryLevel = 1;
            this.secondaryLevel = 1;
        }
    }

    private int clampLevel(int level) {
        return Math.max(1, Math.min(level, this.cap));
    }

    @Nullable
    private EnhancedBeaconBlockEntity beacon() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.level.getBlockEntity(this.menu.getPos()) instanceof EnhancedBeaconBlockEntity beacon) {
            return beacon;
        }
        return null;
    }

    @Override
    protected void init() {
        super.init();
        List<Holder<MobEffect>> vanilla = BeaconBlockEntity.BEACON_EFFECTS.stream().flatMap(List::stream).toList();
        for (int i = 0; i < vanilla.size(); i++) {
            this.addRenderableWidget(new EffectButton(this.leftPos + 8 + i * SPACING, this.topPos + PRIMARY_ROW, vanilla.get(i), Kind.PRIMARY));
            this.addRenderableWidget(new EffectButton(this.leftPos + 8 + i * SPACING, this.topPos + SECONDARY_ROW, vanilla.get(i), Kind.SECONDARY));
        }

        this.primaryLevelButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> cycleLevel(Kind.PRIMARY))
                .pos(this.leftPos + 170, this.topPos + PRIMARY_ROW).size(52, 20).build());
        this.secondaryLevelButton = this.addRenderableWidget(Button.builder(Component.empty(), button -> cycleLevel(Kind.SECONDARY))
                .pos(this.leftPos + 170, this.topPos + SECONDARY_ROW).size(52, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.clear"), button -> clear(Kind.PRIMARY))
                .pos(this.leftPos + 170, this.topPos + PRIMARY_ROW + 24).size(52, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.clear"), button -> clear(Kind.SECONDARY))
                .pos(this.leftPos + 170, this.topPos + SECONDARY_ROW + 24).size(52, 20).build());

        EnhancedBeaconBlockEntity beacon = beacon();
        List<TierBonus> bonuses = beacon == null ? List.of() : beacon.getBonuses();
        for (int i = 0; i < bonuses.size(); i++) {
            int column = i % BONUS_COLUMNS;
            int row = i / BONUS_COLUMNS;
            this.addRenderableWidget(new BonusButton(this.leftPos + 8 + column * SPACING,
                    this.topPos + PASSIVE_ROW + row * BONUS_ROW_HEIGHT, bonuses.get(i)));
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.apply"), button -> this.apply())
                .pos(this.leftPos + 8, this.topPos + 240).size(100, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.close"), button -> this.onClose())
                .pos(this.leftPos + 122, this.topPos + 240).size(100, 20).build());
        refreshLevelButtons();
    }

    private void refreshLevelButtons() {
        this.primaryLevelButton.setMessage(levelLabel(this.primaryLevel));
        this.secondaryLevelButton.setMessage(levelLabel(this.secondaryLevel));
    }

    private static Component levelLabel(int level) {
        return Component.translatable("gui.enhancedbeacons.level", ROMAN[Math.max(0, Math.min(level - 1, ROMAN.length - 1))]);
    }

    private int totalLevels() {
        return (this.primary != null ? this.primaryLevel : 0) + (this.secondary != null ? this.secondaryLevel : 0);
    }

    private int level(Kind kind) {
        return kind == Kind.PRIMARY ? this.primaryLevel : this.secondaryLevel;
    }

    private void setLevel(Kind kind, int level) {
        if (kind == Kind.PRIMARY) this.primaryLevel = level;
        else this.secondaryLevel = level;
    }

    private void cycleLevel(Kind kind) {
        if (current(kind) == null) return;
        int old = level(kind);
        int total = totalLevels();
        for (int i = 1; i <= this.cap; i++) {
            int candidate = (old - 1 + i) % this.cap + 1;
            if (total - old + candidate <= BUDGET) {
                setLevel(kind, candidate);
                break;
            }
        }
        refreshLevelButtons();
    }

    private void clear(Kind kind) {
        if (kind == Kind.PRIMARY) this.primary = null;
        else this.secondary = null;
        refreshLevelButtons();
    }

    private void apply() {
        PacketDistributor.sendToServer(new SetEnhancedBeaconPayload(this.menu.getPos(),
                BeaconMenu.encodeEffect(this.primary), this.primaryLevel,
                BeaconMenu.encodeEffect(this.secondary), this.secondaryLevel));
        this.onClose();
    }

    @Nullable
    private Holder<MobEffect> current(Kind kind) {
        return kind == Kind.PRIMARY ? this.primary : this.secondary;
    }

    private void select(Kind kind, Holder<MobEffect> effect) {
        if (Objects.equals(current(kind), effect)) {
            clear(kind);
            return;
        }
        Kind other = kind == Kind.PRIMARY ? Kind.SECONDARY : Kind.PRIMARY;
        if (Objects.equals(current(other), effect)) return;
        int added = current(kind) == null ? 1 : 0;
        if (totalLevels() + added > BUDGET) return;
        if (kind == Kind.PRIMARY) this.primary = effect;
        else this.secondary = effect;
        refreshLevelButtons();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int border = 0xFF6A4FA0;
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xE0101018);
        guiGraphics.fill(x, y, x + this.imageWidth, y + 1, border);
        guiGraphics.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, border);
        guiGraphics.fill(x, y, x + 1, y + this.imageHeight, border);
        guiGraphics.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, border);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawCenteredString(this.font, this.title, this.imageWidth / 2, 8, 0xFFFFFF);
        guiGraphics.drawString(this.font, Component.translatable("gui.enhancedbeacons.primary"), 8, 24, 0xE0E0E0, false);
        guiGraphics.drawString(this.font, Component.translatable("gui.enhancedbeacons.secondary"), 8, 84, 0xE0E0E0, false);
        guiGraphics.drawString(this.font, Component.translatable("gui.enhancedbeacons.passives"), 8, 148, 0xE0E0E0, false);
        guiGraphics.drawString(this.font, Component.translatable("gui.enhancedbeacons.budget", totalLevels(), BUDGET), 8, 210, 0xFFFFFF, false);

        EnhancedBeaconBlockEntity beacon = beacon();
        if (beacon != null) {
            boolean active = beacon.isActive();
            Component status = active
                    ? Component.translatable("gui.enhancedbeacons.status_active", beacon.getLevels(), (int) beacon.getRange())
                    : Component.translatable("gui.enhancedbeacons.status_incomplete", beacon.getLevels(), EnhancedBeaconBlockEntity.FULL_LAYERS);
            guiGraphics.drawString(this.font, status, 8, 222, active ? 0xA0FFA0 : 0xFF8080, false);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private class EffectButton extends AbstractButton {
        private final Holder<MobEffect> effect;
        private final Kind kind;

        EffectButton(int x, int y, Holder<MobEffect> effect, Kind kind) {
            super(x, y, 22, 22, Component.empty());
            this.effect = effect;
            this.kind = kind;
            this.setTooltip(Tooltip.create(Component.translatable(effect.value().getDescriptionId()), null));
        }

        @Override
        public void onPress() {
            select(this.kind, this.effect);
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            ResourceLocation sprite = Objects.equals(current(this.kind), this.effect) ? BUTTON_SELECTED_SPRITE
                    : this.isHoveredOrFocused() ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE;
            guiGraphics.blitSprite(sprite, this.getX(), this.getY(), this.width, this.height);
            TextureAtlasSprite icon = Minecraft.getInstance().getMobEffectTextures().get(this.effect);
            guiGraphics.blit(this.getX() + 2, this.getY() + 2, 0, 18, 18, icon);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }

    private class BonusButton extends AbstractButton {
        private final TierBonus bonus;

        BonusButton(int x, int y, TierBonus bonus) {
            super(x, y, 22, 22, Component.empty());
            this.bonus = bonus;
            this.setTooltip(Tooltip.create(bonus.displayName(), null));
        }

        @Override
        public void onPress() {
            // Tier bonuses are fixed by the beacon tier.
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            ResourceLocation sprite = this.isHoveredOrFocused() ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE;
            guiGraphics.blitSprite(sprite, this.getX(), this.getY(), this.width, this.height);
            int size = this.bonus.iconSize();
            int offset = (22 - size) / 2;
            guiGraphics.blit(this.bonus.icon(), this.getX() + offset, this.getY() + offset, 0, 0, size, size, size, size);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }
}
