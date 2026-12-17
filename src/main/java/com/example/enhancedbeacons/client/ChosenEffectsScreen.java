package com.example.enhancedbeacons.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;
import com.example.enhancedbeacons.network.SetChosenEffectsPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.BeaconMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class ChosenEffectsScreen extends Screen {
    private static final ResourceLocation BUTTON_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
    private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
    private static final ResourceLocation BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button");
    private static final int SLOTS = EnhancedBeaconBlockEntity.CHOSEN_SLOTS;
    private static final int MAX_LEVEL = EnhancedBeaconBlockEntity.CHOSEN_MAX_LEVEL;
    private static final int WIDTH = 252;
    private static final int HEIGHT = 262;
    private static final int COLUMNS = 8;
    private static final int ROWS = 3;
    private static final int PER_PAGE = COLUMNS * ROWS;
    private static final int CELL = 26;
    private static final int PAD = 10;
    private static final int SEARCH_Y = 26;
    private static final int GRID_Y = 56;
    private static final int NAV_Y = GRID_Y + ROWS * CELL + 4;
    private static final int SLOT_HEADER_Y = NAV_Y + 28;
    private static final int SLOT_Y = SLOT_HEADER_Y + 14;
    private static final int SLOT_ROW = 24;
    private static final int APPLY_Y = SLOT_Y + SLOTS * SLOT_ROW + 10;

    private final BlockPos pos;
    private final Screen parent;
    private final Holder<MobEffect>[] effects;
    private final int[] levels = new int[SLOTS];
    private final List<Holder<MobEffect>> candidates = EnhancedBeaconBlockEntity.chosenCandidates();
    private final List<Holder<MobEffect>> filtered = new ArrayList<>();
    private EditBox search;
    private String lastQuery = "";
    private int page;
    private int left;
    private int top;

    @SuppressWarnings("unchecked")
    public ChosenEffectsScreen(BlockPos pos, Screen parent, EnhancedBeaconBlockEntity beacon) {
        super(Component.translatable("gui.enhancedbeacons.chosen_title"));
        this.pos = pos;
        this.parent = parent;
        this.effects = (Holder<MobEffect>[]) new Holder[SLOTS];
        for (int slot = 0; slot < SLOTS; slot++) {
            this.effects[slot] = beacon.getChosenEffect(slot);
            this.levels[slot] = Math.max(1, beacon.getChosenLevel(slot));
        }
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDTH) / 2;
        this.top = (this.height - HEIGHT) / 2;
        if (this.search == null) {
            this.search = new EditBox(this.font, this.left + PAD, this.top + SEARCH_Y, WIDTH - PAD * 2, 18, Component.translatable("gui.enhancedbeacons.search"));
            this.search.setHint(Component.translatable("gui.enhancedbeacons.search"));
            this.search.setResponder(text -> {
                this.page = 0;
                refresh();
            });
        } else {
            this.search.setX(this.left + PAD);
            this.search.setY(this.top + SEARCH_Y);
        }
        this.addRenderableWidget(this.search);
        updateFilter();

        int start = this.page * PER_PAGE;
        for (int i = 0; i < PER_PAGE && start + i < this.filtered.size(); i++) {
            this.addRenderableWidget(new EffectCell(this.left + PAD + (i % COLUMNS) * CELL, this.top + GRID_Y + (i / COLUMNS) * CELL, this.filtered.get(start + i)));
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.prev"), button -> changePage(-1))
                .pos(this.left + PAD, this.top + NAV_Y).size(70, 20).build()).active = this.page > 0;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.next"), button -> changePage(1))
                .pos(this.left + WIDTH - PAD - 70, this.top + NAV_Y).size(70, 20).build()).active = this.page + 1 < pageCount();

        for (int slot = 0; slot < SLOTS; slot++) {
            int y = this.top + SLOT_Y + slot * SLOT_ROW;
            int index = slot;
            this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.clear"), button -> {
                this.effects[index] = null;
                refresh();
            }).pos(this.left + 128, y).size(56, 20).build());
            this.addRenderableWidget(Button.builder(levelLabel(this.levels[index]), button -> {
                this.levels[index] = this.levels[index] % MAX_LEVEL + 1;
                refresh();
            }).pos(this.left + 188, y).size(54, 20).build());
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.apply"), button -> apply())
                .pos(this.left + PAD, this.top + APPLY_Y).size(116, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.enhancedbeacons.back"), button -> this.onClose())
                .pos(this.left + WIDTH - PAD - 116, this.top + APPLY_Y).size(116, 20).build());
    }

    private void refresh() {
        this.clearWidgets();
        this.init();
    }

    private void updateFilter() {
        String query = this.search == null ? "" : this.search.getValue().toLowerCase(Locale.ROOT).trim();
        if (query.equals(this.lastQuery) && !this.filtered.isEmpty()) {
            return;
        }
        this.lastQuery = query;
        this.filtered.clear();
        for (Holder<MobEffect> holder : this.candidates) {
            if (query.isEmpty() || Component.translatable(holder.value().getDescriptionId()).getString().toLowerCase(Locale.ROOT).contains(query)) {
                this.filtered.add(holder);
            }
        }
        this.page = Math.min(this.page, pageCount() - 1);
    }

    private int pageCount() {
        return Math.max(1, (this.filtered.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private void changePage(int delta) {
        this.page = Math.max(0, Math.min(this.page + delta, pageCount() - 1));
        refresh();
    }

    private void toggle(Holder<MobEffect> effect) {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (effect.equals(this.effects[slot])) {
                this.effects[slot] = null;
                refresh();
                return;
            }
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (this.effects[slot] == null) {
                this.effects[slot] = effect;
                refresh();
                return;
            }
        }
    }

    private boolean isChosen(Holder<MobEffect> effect) {
        return Arrays.asList(this.effects).contains(effect);
    }

    private void apply() {
        int[] encoded = new int[SLOTS];
        for (int slot = 0; slot < SLOTS; slot++) {
            encoded[slot] = BeaconMenu.encodeEffect(this.effects[slot]);
        }
        PacketDistributor.sendToServer(new SetChosenEffectsPayload(this.pos, encoded, this.levels.clone()));
        this.onClose();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(this.parent);
    }

    private static Component levelLabel(int level) {
        return Component.translatable("gui.enhancedbeacons.level", level);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int x = (this.width - WIDTH) / 2;
        int y = (this.height - HEIGHT) / 2;
        guiGraphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xE0101018);
        guiGraphics.fill(x, y, x + WIDTH, y + 1, 0xFF6A4FA0);
        guiGraphics.fill(x, y + HEIGHT - 1, x + WIDTH, y + HEIGHT, 0xFF6A4FA0);
        guiGraphics.fill(x, y, x + 1, y + HEIGHT, 0xFF6A4FA0);
        guiGraphics.fill(x + WIDTH - 1, y, x + WIDTH, y + HEIGHT, 0xFF6A4FA0);
        guiGraphics.drawCenteredString(this.font, this.title, x + WIDTH / 2, y + 10 - 2, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, Component.translatable("gui.enhancedbeacons.page", this.page + 1, pageCount()), x + WIDTH / 2, y + NAV_Y + 6, 0xE0E0E0);
        guiGraphics.drawString(this.font, Component.translatable("gui.enhancedbeacons.chosen_header"), x + PAD, y + SLOT_HEADER_Y, 0xE0E0E0, false);
        for (int slot = 0; slot < SLOTS; slot++) {
            Holder<MobEffect> effect = this.effects[slot];
            Component name = effect == null ? Component.translatable("gui.enhancedbeacons.empty") : Component.translatable(effect.value().getDescriptionId());
            guiGraphics.drawString(this.font, this.font.plainSubstrByWidth(name.getString(), 110), x + PAD, y + SLOT_Y + slot * SLOT_ROW + 6, 0xE0E0E0, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class EffectCell extends AbstractButton {
        private final Holder<MobEffect> effect;

        EffectCell(int x, int y, Holder<MobEffect> effect) {
            super(x, y, 22, 22, Component.empty());
            this.effect = effect;
            this.setTooltip(Tooltip.create(Component.translatable(effect.value().getDescriptionId()), null));
        }

        @Override
        public void onPress() {
            toggle(this.effect);
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            ResourceLocation sprite = isChosen(this.effect) ? BUTTON_SELECTED_SPRITE : this.isHoveredOrFocused() ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE;
            guiGraphics.blitSprite(sprite, this.getX(), this.getY(), this.width, this.height);
            TextureAtlasSprite icon = Minecraft.getInstance().getMobEffectTextures().get(this.effect);
            guiGraphics.blit(this.getX() + 2, this.getY() + 2, 0, 18, 18, icon);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }
}
