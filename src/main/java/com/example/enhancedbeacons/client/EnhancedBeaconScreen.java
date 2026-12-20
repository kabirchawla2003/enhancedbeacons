package com.example.enhancedbeacons.client;

import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;
import com.example.enhancedbeacons.bonus.DomainAbility.Domain;
import com.example.enhancedbeacons.bonus.DomainAbility;
import com.example.enhancedbeacons.menu.EnhancedBeaconMenu;
import com.example.enhancedbeacons.network.SetChosenEffectsPayload;
import com.example.enhancedbeacons.network.SetEnhancedBeaconPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

public final class EnhancedBeaconScreen extends AbstractContainerScreen<EnhancedBeaconMenu> {
    private static final int TEXT = 0xFFF4F0FF, MUTED = 0xFFC0B8D4, GREEN = 0xFF88E7BD;
    private final int accent, trim, header, sidebar, panelColor;
    private final int tier;
    private final boolean starry;
    private final List<DomainAbility> abilities;
    private final int cap;
    private Holder<MobEffect> primary, secondary;
    private int primaryLevel, secondaryLevel;
    private Button primaryLevelButton, secondaryLevelButton;
    private enum Kind { PRIMARY, SECONDARY }
    private static final ResourceLocation BUTTON_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
    private static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
    private static final ResourceLocation BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button");
    private static final String[] ROMAN = {"I", "II", "III", "IV"};
    private static final int BUDGET = EnhancedBeaconBlockEntity.LEVEL_BUDGET;
    private static final int PANEL = 108, ROW = 21, PER_PAGE = 18;
    private final EnhancedBeaconBlockEntity beacon;
    private final List<Holder<MobEffect>> choices = new ArrayList<>();
    private final int[] levels = new int[EnhancedBeaconBlockEntity.CHOSEN_SLOTS];
    private final List<Holder<MobEffect>> candidates;
    private List<Holder<MobEffect>> filtered;
    private final List<Runnable> updates = new ArrayList<>();
    private Domain domain;
    private boolean editing;
    private EditBox search;
    private int page;

    public EnhancedBeaconScreen(EnhancedBeaconMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.beacon = (EnhancedBeaconBlockEntity) inventory.player.level().getBlockEntity(menu.getPos());
        tier = beacon.getTier();
        starry = tier == 4;
        cap = beacon.getMaxLevel();
        primary = beacon.getPrimary();
        secondary = beacon.getSecondary();
        primaryLevel = Math.clamp(beacon.getPrimaryLevel(), 1, cap);
        secondaryLevel = Math.clamp(beacon.getSecondaryLevel(), 1, cap);
        candidates = starry ? EnhancedBeaconBlockEntity.chosenCandidates() : List.of();
        filtered = candidates;
        abilities = java.util.Arrays.stream(DomainAbility.values()).filter(a -> a.supports(tier)).toList();
        int[] colors = switch (tier) {
            case 1 -> new int[]{0xFFFFD45C, 0xFF967336, 0xFF40301B, 0xFF2C231A, 0xFF332A20};
            case 2 -> new int[]{0xFF6BFFBD, 0xFF388971, 0xFF153E38, 0xFF102D2A, 0xFF18332F};
            case 3 -> new int[]{0xFFD09AFF, 0xFF895ABA, 0xFF392253, 0xFF271934, 0xFF30223F};
            default -> new int[]{0xFFFFD67A, 0xFF947447, 0xFF30233F, 0xFF211A30, 0xFF282135};
        };
        accent = colors[0];
        trim = colors[1];
        header = colors[2];
        sidebar = colors[3];
        panelColor = colors[4];
        imageWidth = 316;
        imageHeight = 232;
        for (int i = 0; i < levels.length; i++) {
            choices.add(beacon.getChosenEffect(i));
            levels[i] = Math.max(1, beacon.getChosenLevel(i));
        }
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("domains.enhancedbeacons." + key, args);
    }

    private static Component name(Domain domain) {
        return label(domain.name().toLowerCase(Locale.ROOT));
    }

    @Override
    protected void init() {
        super.init();
        updates.clear();
        search = null;
        tab(31, Items.BEACON, label(starry ? "overview" : "powers"), null, false);
        if (starry) tab(52, Items.POTION, label("effects"), null, true);
        int tabY = starry ? 90 : 70;
        for (Domain entry : Domain.values()) {
            if (abilities.stream().noneMatch(a -> a.domain == entry)) continue;
            Item icon = switch (entry) {
                case INDUSTRY -> Items.PISTON;
                case VITALITY -> Items.WHEAT;
                case PRESERVATION -> Items.TOTEM_OF_UNDYING;
                case ENVIRONMENT -> Items.OAK_SAPLING;
                case LOGISTICS -> Items.CHEST;
                case TIME -> Items.CLOCK;
            };
            tab(tabY, icon, name(entry), entry, false);
            tabY += 20;
        }
        button(247, 210, 61, Component.translatable("gui.enhancedbeacons.close"), this::onClose);
        if (!starry && domain == null) initPowers();
        else if (editing) initEffects();
        else if (domain == null) initOverview();
        else initDomain();
        updates.forEach(Runnable::run);
    }

    private Button button(int x, int y, int w, Component text, Runnable action) {
        return addRenderableWidget(Button.builder(text, b -> action.run())
                .bounds(leftPos + x, topPos + y, w, 16).build());
    }

    private void tab(int y, Item item, Component text, Domain entry, boolean effects) {
        boolean selected = domain == entry && editing == effects;
        ItemStack icon = new ItemStack(item);
        addRenderableWidget(new AbstractButton(leftPos + 5, topPos + y, 94, 19, text) {
            @Override public void onPress() {
                if (selected) return;
                domain = entry;
                editing = effects;
                page = 0;
                filtered = candidates;
                rebuildWidgets();
            }

            @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
                int x = getX(), top = getY();
                if (selected || isHoveredOrFocused()) {
                    g.fill(x, top, x + width, top + height, selected ? header : panelColor);
                    g.fill(x, top, x + 2, top + height, selected ? accent : MUTED);
                }
                g.renderItem(icon, x + 4, top + 1);
                g.drawString(font, text, x + 23, top + 5, selected ? accent : TEXT, false);
            }

            @Override protected void updateWidgetNarration(NarrationElementOutput out) {
                defaultButtonNarrationText(out);
            }
        });
    }

    private Component hint(DomainAbility ability) {
        return label(!starry && ability == DomainAbility.REPAIR_AURA ? "hotbar.hint" : ability.id + ".hint");
    }

    private void initPowers() {
        var effects = EnhancedBeaconBlockEntity.guiEffects();
        for (Kind kind : Kind.values()) {
            int y = kind == Kind.PRIMARY ? 51 : 151;
            for (int i = 0; i < effects.size(); i++) {
                addRenderableWidget(new EffectButton(leftPos + PANEL + 6 + i * 25, topPos + y, effects.get(i), kind));
            }
            Button level = button(264, y + 2, 40, Component.empty(), () -> cycleLevel(kind));
            if (kind == Kind.PRIMARY) primaryLevelButton = level;
            else secondaryLevelButton = level;
            button(253, y + 25, 51, Component.translatable("gui.enhancedbeacons.clear"), () -> clear(kind));
        }
        refreshLevelButtons();
    }

    private void drawPowers(GuiGraphics g) {
        g.drawString(font, Component.translatable("gui.enhancedbeacons.primary"), PANEL + 6, 38, accent, false);
        g.drawString(font, Component.translatable("gui.enhancedbeacons.secondary"), PANEL + 6, 139, accent, false);
        g.drawString(font, Component.translatable("gui.enhancedbeacons.budget", totalLevels(), BUDGET), PANEL + 6, 111, TEXT, false);
        for (Kind kind : Kind.values()) {
            if (current(kind) != null) {
                String text = current(kind).value().getDisplayName().getString();
                g.drawString(font, font.plainSubstrByWidth(text, 134), PANEL + 6, kind == Kind.PRIMARY ? 80 : 180, TEXT, false);
            }
        }
    }

    private void initOverview() {
        Button bind = button(PANEL + 6, 83, 187, Component.empty(), () -> send(0));
        bind.setTooltip(Tooltip.create(label("binding_hint")));
        updates.add(() -> {
            bind.active = menu.bindingState() == 1 || beacon.isActive();
            bind.setMessage(label(switch (menu.bindingState()) {
                case 1 -> "unbind";
                case 2 -> "rebind";
                default -> "bind";
            }));
        });
        button(PANEL + 6, 178, 187, label("edit"), () -> {
            editing = true;
            filtered = candidates;
            page = 0;
            rebuildWidgets();
        });
    }

    private void send(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    private void initDomain() {
        int y = 55;
        for (DomainAbility ability : abilities) {
            if (ability.domain != domain) continue;
            Button toggle = button(277, y, 30, Component.empty(), () -> send(EnhancedBeaconMenu.buttonId(ability, 0)));
            toggle.setTooltip(Tooltip.create(hint(ability)));
            updates.add(() -> {
                toggle.active = menu.available(ability);
                toggle.setMessage(label(!toggle.active ? "na" : beacon.selected(ability) ? "on" : "off"));
            });
            if (starry && ability.adjustable()) {
                Button minus = button(231, y, 13, Component.literal("-"), () -> send(EnhancedBeaconMenu.buttonId(ability, 1)));
                Button plus = button(261, y, 13, Component.literal("+"), () -> send(EnhancedBeaconMenu.buttonId(ability, 2)));
                updates.add(() -> {
                    boolean active = toggle.active && beacon.selected(ability);
                    minus.active = active && beacon.strengthOf(ability.bonus) > EnhancedBeaconBlockEntity.MIN_STRENGTH;
                    plus.active = active && beacon.strengthOf(ability.bonus) < EnhancedBeaconBlockEntity.MAX_STRENGTH;
                });
            }
            y += ROW;
        }
    }

    @Override protected void containerTick() {
        super.containerTick();
        updates.forEach(Runnable::run);
    }

    private void initEffects() {
        search = addRenderableWidget(new EditBox(font, leftPos + PANEL + 1, topPos + 32, 145, 15, label("search")));
        search.setHint(label("search"));
        search.setResponder(value -> {
            String query = value.strip().toLowerCase(Locale.ROOT);
            filtered = candidates.stream().filter(effect -> effect.value().getDisplayName().getString()
                    .toLowerCase(Locale.ROOT).contains(query)).toList();
            page = 0;
            updates.forEach(Runnable::run);
        });
        Button prev = button(258, 31, 22, Component.literal("<"), () -> changePage(-1));
        Button next = button(284, 31, 22, Component.literal(">"), () -> changePage(1));
        updates.add(() -> {
            prev.active = page > 0;
            next.active = (page + 1) * PER_PAGE < filtered.size();
        });
        for (int i = 0; i < PER_PAGE; i++) {
            EffectCell cell = addRenderableWidget(new EffectCell(i));
            updates.add(cell::refresh);
        }
        for (int i = 0; i < levels.length; i++) {
            int index = i;
            int y = 111 + i * 19;
            Button strength = button(235, y, 50, Component.empty(), () -> {
                levels[index] = levels[index] % EnhancedBeaconBlockEntity.CHOSEN_MAX_LEVEL + 1;
                saveEffects();
            });
            Button clear = button(288, y, 19, Component.literal("x"), () -> {
                choices.set(index, null);
                saveEffects();
            });
            clear.setTooltip(Tooltip.create(Component.translatable("gui.enhancedbeacons.clear")));
            updates.add(() -> {
                strength.active = clear.active = choices.get(index) != null;
                strength.setMessage(Component.translatable("gui.enhancedbeacons.level", levels[index]));
            });
        }
    }

    private void saveEffects() {
        int[] encoded = choices.stream().mapToInt(BeaconMenu::encodeEffect).toArray();
        PacketDistributor.sendToServer(new SetChosenEffectsPayload(menu.getPos(), encoded, levels.clone()));
        updates.forEach(Runnable::run);
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        if (search != null && search.isFocused() && key != 256) {
            return search.keyPressed(key, scan, modifiers) || search.canConsumeInput();
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void changePage(int delta) {
        page += delta;
        updates.forEach(Runnable::run);
    }

    private final class EffectCell extends AbstractButton {
        private final int index;
        private Holder<MobEffect> effect;

        EffectCell(int index) {
            super(EnhancedBeaconScreen.this.leftPos + PANEL + index % 9 * 22,
                    EnhancedBeaconScreen.this.topPos + 51 + index / 9 * 22, 20, 20, Component.empty());
            this.index = index;
        }

        void refresh() {
            int slot = page * PER_PAGE + index;
            Holder<MobEffect> current = slot < filtered.size() ? filtered.get(slot) : null;
            visible = current != null;
            active = visible && (choices.contains(null) || choices.contains(current));
            if (current != effect) {
                effect = current;
                if (visible) {
                    setMessage(effect.value().getDisplayName());
                    setTooltip(Tooltip.create(getMessage()));
                }
            }
        }

        @Override public void onPress() {
            int selected = choices.indexOf(effect);
            int slot = selected >= 0 ? selected : choices.indexOf(null);
            if (slot < 0) return;
            choices.set(slot, selected >= 0 ? null : effect);
            saveEffects();
        }

        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
            int x = getX(), y = getY();
            g.fill(x, y, x + 20, y + 20, choices.contains(effect) ? accent : isHoveredOrFocused() ? MUTED : 0xFF473956);
            g.fill(x + 1, y + 1, x + 19, y + 19, 0xFF1C182A);
            g.blit(x + 1, y + 1, 0, 18, 18, minecraft.getMobEffectTextures().get(effect));
            if (!active) g.fill(x, y, x + 20, y + 20, 0x88000000);
        }

        @Override protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    @Override protected void renderBg(GuiGraphics g, float tick, int mx, int my) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, trim);
        g.fill(x + 1, y + 1, x + 315, y + 231, 0xFF151320);
        g.fill(x + 2, y + 2, x + 314, y + 26, header);
        g.fill(x + 2, y + 27, x + 102, y + 230, sidebar);
        g.fill(x + 103, y + 207, x + 314, y + 208, 0xFF453651);
        g.renderItem(new ItemStack(beacon.getBlockState().getBlock()), x + 7, y + 6);
        if (!editing && domain == null) {
            g.fill(x + PANEL, y + 32, x + 307, y + 130, panelColor);
            g.fill(x + PANEL, y + 135, x + 307, y + 201, panelColor);
        } else if (domain != null) {
            int row = y + 55;
            for (DomainAbility ability : abilities) {
                if (ability.domain != domain) continue;
                g.fill(x + PANEL, row - 2, x + 309, row + 18, panelColor);
                row += ROW;
            }
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 28, 10, accent, false);
        Component status = beacon.isActive() ? label("range", (int) beacon.getRange()) : starry ? label("inactive") : label("layers", beacon.getLevels());
        g.drawString(font, status, 307 - font.width(status), 10, beacon.isActive() ? GREEN : 0xFFFF9988, false);
        g.drawString(font, label("domains"), 10, starry ? 78 : 57, MUTED, false);
        g.drawString(font, label("saved"), PANEL, 214, MUTED, false);
        if (editing) {
            g.drawString(font, label("slots", page + 1, Math.max(1, (filtered.size() + PER_PAGE - 1) / PER_PAGE)), PANEL, 98, accent, false);
            if (filtered.isEmpty()) g.drawString(font, label("none"), PANEL, 67, MUTED, false);
            for (int i = 0; i < levels.length; i++) {
                Holder<MobEffect> effect = choices.get(i);
                Component text = effect == null ? label("empty", i + 1) : effect.value().getDisplayName();
                g.drawString(font, font.plainSubstrByWidth(text.getString(), 125), PANEL, 115 + i * 19,
                        effect == null ? MUTED : TEXT, false);
            }
        } else if (domain == null) {
            if (starry) {
                overview(g);
                if (mx >= leftPos + PANEL && mx < leftPos + 307 && my >= topPos + 103 && my < topPos + 130) {
                    setTooltipForNextRenderPass(hint(DomainAbility.SECOND_LIFE));
                }
            } else drawPowers(g);
        } else {
            g.drawString(font, name(domain), PANEL, 36, accent, false);
            if (starry) g.drawString(font, label("strength"), 230, 36, MUTED, false);
            int y = 55;
            for (DomainAbility ability : abilities) {
                if (ability.domain != domain) continue;
                boolean enabled = menu.available(ability) && beacon.selected(ability);
                g.fill(PANEL, y, PANEL + 2, y + 16, enabled ? GREEN : 0xFF655E71);
                g.drawString(font, ability == DomainAbility.PET_HEALING ? label(ability.id).copy().withStyle(net.minecraft.ChatFormatting.BOLD) : label(ability.id), PANEL + 6, y + 4, enabled ? TEXT : MUTED, false);
                if (starry && ability.adjustable()) {
                    g.drawCenteredString(font, String.valueOf(beacon.strengthOf(ability.bonus)), 252, y + 4, accent);
                }
                if (mx >= leftPos + PANEL && mx < leftPos + 230 && my >= topPos + y - 2 && my < topPos + y + 18) {
                    setTooltipForNextRenderPass(hint(ability));
                }
                y += ROW;
            }
        }
    }

    private void overview(GuiGraphics g) {
        boolean bound = menu.bindingState() == 1;
        g.drawString(font, label("binding"), PANEL + 6, 39, accent, false);
        Component state = label(bound ? "bound" : menu.bindingState() == 2 ? "elsewhere" : "unbound");
        g.drawString(font, state, 301 - font.width(state), 39, bound ? GREEN : MUTED, false);
        g.drawWordWrap(font, label("binding_hint"), PANEL + 6, 54, 187, TEXT);
        g.drawString(font, label("second_life"), PANEL + 6, 110, TEXT, false);
        Component life = !beacon.selected(DomainAbility.SECOND_LIFE) ? label("off")
                : !bound || !beacon.isActive() ? label("inactive")
                : menu.cooldownSeconds() > 0 ? label("cooldown", menu.cooldownSeconds()) : label("ready");
        g.drawString(font, life, 301 - font.width(life), 110, accent, false);
        g.drawString(font, label("effects"), PANEL + 6, 141, accent, false);
        for (int i = 0; i < choices.size(); i++) {
            int x = PANEL + 6 + i * 38;
            g.fill(x, 153, x + 34, 174, 0xFF16111F);
            Holder<MobEffect> effect = choices.get(i);
            if (effect != null) {
                g.blit(x + 2, 154, 0, 18, 18, minecraft.getMobEffectTextures().get(effect));
                g.drawString(font, String.valueOf(levels[i]), x + 23, 160, accent, false);
            }
        }
    }
    private void refreshLevelButtons() {
        if (this.primaryLevelButton != null) {
            this.primaryLevelButton.setMessage(levelLabel(this.primaryLevel));
        }
        if (this.secondaryLevelButton != null) {
            this.secondaryLevelButton.setMessage(levelLabel(this.secondaryLevel));
        }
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
        apply();
    }

    private void clear(Kind kind) {
        setLevel(kind, 1);
        if (kind == Kind.PRIMARY) this.primary = null;
        else this.secondary = null;
        refreshLevelButtons();
        apply();
    }

    private void apply() {
        PacketDistributor.sendToServer(new SetEnhancedBeaconPayload(menu.getPos(),
                BeaconMenu.encodeEffect(primary), primaryLevel, BeaconMenu.encodeEffect(secondary), secondaryLevel, new int[0]));
    }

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
        int added = current(kind) == null ? level(kind) : 0;
        if (totalLevels() + added > BUDGET) return;
        if (kind == Kind.PRIMARY) this.primary = effect;
        else this.secondary = effect;
        refreshLevelButtons();
        apply();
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

}
