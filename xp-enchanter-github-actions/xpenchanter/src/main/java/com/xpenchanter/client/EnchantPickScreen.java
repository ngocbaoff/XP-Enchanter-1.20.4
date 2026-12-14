package com.xpenchanter.client;

import com.xpenchanter.XpEnchanter;
import com.xpenchanter.network.ApplyEnchantPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Opened with Ctrl+M: pick an enchantment valid for the held item and set its level (0..400000). */
public class EnchantPickScreen extends Screen {

    private static final int LIST_W = 220;
    private static final int ROW_H = 22;

    private final List<Enchantment> available = new ArrayList<>();
    private Enchantment selected;
    private String levelText = "1";
    private int page = 0;
    private EditBox levelBox;

    public EnchantPickScreen() {
        super(Component.translatable("gui.xpenchanter.title"));
    }

    @Override
    protected void init() {
        if (levelBox != null) {
            levelText = levelBox.getValue();
        }
        ItemStack stack = Minecraft.getInstance().player.getMainHandItem();
        available.clear();
        for (Enchantment e : ForgeRegistries.ENCHANTMENTS.getValues()) {
            if (e.canEnchant(stack)) {
                available.add(e);
            }
        }
        available.sort(Comparator.comparing(e -> Component.translatable(e.getDescriptionId()).getString()));

        int left = this.width / 2 - 190;
        int top = 36;
        int perPage = Math.max(1, Math.min(12, (this.height - top - 50) / ROW_H));
        int pages = Math.max(1, (available.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        // Enchantment list
        int start = page * perPage;
        for (int i = start; i < Math.min(available.size(), start + perPage); i++) {
            Enchantment e = available.get(i);
            int cur = EnchantmentHelper.getEnchantments(stack).getOrDefault(e, 0);
            Component label = Component.literal(e == selected ? "> " : "")
                    .append(Component.translatable(e.getDescriptionId()))
                    .append(cur > 0 ? Component.literal("  [" + cur + "]") : Component.empty());
            this.addRenderableWidget(Button.builder(label, b -> {
                selected = e;
                this.rebuildWidgets();
            }).bounds(left, top + (i - start) * ROW_H, LIST_W, 20).build());
        }

        // Paging
        int navY = top + perPage * ROW_H + 4;
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page = Math.max(0, page - 1);
            this.rebuildWidgets();
        }).bounds(left, navY, 40, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page = Math.min(pages - 1, page + 1);
            this.rebuildWidgets();
        }).bounds(left + LIST_W - 40, navY, 40, 20).build());

        // Right panel: level + actions
        int rx = left + LIST_W + 20;
        levelBox = new EditBox(this.font, rx, top + 14, 120, 20, Component.empty());
        levelBox.setMaxLength(6);
        levelBox.setFilter(s -> s.matches("\\d{0,6}"));
        levelBox.setValue(levelText);
        this.addRenderableWidget(levelBox);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.xpenchanter.max"),
                b -> levelBox.setValue(String.valueOf(XpEnchanter.MAX_LEVEL)))
                .bounds(rx, top + 38, 58, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("1"),
                b -> levelBox.setValue("1"))
                .bounds(rx + 62, top + 38, 58, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.xpenchanter.apply"),
                b -> send(parseLevel()))
                .bounds(rx, top + 66, 120, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.xpenchanter.remove"),
                b -> send(0))
                .bounds(rx, top + 90, 120, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"),
                b -> this.onClose())
                .bounds(rx, top + 124, 120, 20).build());
    }

    private int parseLevel() {
        String s = levelBox.getValue();
        if (s.isEmpty()) return 1;
        try {
            return Math.max(1, Math.min(XpEnchanter.MAX_LEVEL, Integer.parseInt(s)));
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    private void send(int level) {
        if (selected == null) return;
        ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(selected);
        if (id == null) return;
        XpEnchanter.CHANNEL.sendToServer(new ApplyEnchantPacket(id, level));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        g.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
        int rx = this.width / 2 - 190 + LIST_W + 20;
        g.drawString(this.font, Component.translatable("gui.xpenchanter.level", XpEnchanter.MAX_LEVEL),
                rx, 36, 0xA0A0A0);
        g.drawString(this.font, Component.translatable("gui.xpenchanter.cost"), rx, 36 + 154, 0x55FF55);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
