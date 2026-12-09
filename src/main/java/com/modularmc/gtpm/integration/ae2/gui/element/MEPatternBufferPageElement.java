package com.modularmc.gtpm.integration.ae2.gui.element;

import com.modularmc.gtpm.api.gui.GuiTextures;
import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.integration.ae2.machine.MEPatternBufferPartMachine;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed-pixel LDLib2 body for one ME Pattern Buffer menu opening.
 */
public final class MEPatternBufferPageElement extends UIElement {

    public static final int WIDTH = 178;
    public static final int HEIGHT = 70;
    private static final int INSET = 8;
    private static final int HEADER_TOP = 2;
    private static final int GRID_TOP = 14;

    @Getter
    private final List<AEPatternViewSlotElement> patternSlots;
    @Getter
    private final GTLabelElement networkStatusLabel;
    @Getter
    private final MEPatternBufferNameEditorElement nameEditor;

    /**
     * Builds the 9x3 pattern grid and opening-local rename state around synchronized machine data.
     */
    public MEPatternBufferPageElement(MEPatternBufferPartMachine machine, Level level, MachineUIHolder holder) {
        UITemplate.setBounds(this, 0, 0, WIDTH, HEIGHT);
        style(style -> style.backgroundTexture(GuiTextures.BACKGROUND_INVERSE));

        int patternSlotCount = machine.getPatternInventory().getSlots();
        List<AEPatternViewSlotElement> slots = new ArrayList<>(patternSlotCount);
        for (int index = 0; index < patternSlotCount; index++) {
            int patternIndex = index;
            AEPatternViewSlotElement slot = new AEPatternViewSlotElement(
                    machine.getPatternInventory(), patternIndex, level, () -> machine.onPatternChange(patternIndex));
            UITemplate.setBounds(slot, INSET + index % 9 * 18, GRID_TOP + index / 9 * 18, 18, 18);
            slots.add(slot);
            addChild(slot);
        }
        patternSlots = List.copyOf(slots);

        int headerWidth = WIDTH - 2 * INSET;
        int headingHeight = MEPatternBufferNameEditorElement.HEIGHT;
        networkStatusLabel = new GTLabelElement(INSET, HEADER_TOP, headerWidth - headingHeight - 4, headingHeight,
                networkStatus(machine)) {

            @Override
            public void screenTick() {
                Component status = networkStatus(machine);
                setValue(status);
                getStyle().tooltips(status);
                super.screenTick();
            }
        };
        networkStatusLabel.setId("me_network_status");
        networkStatusLabel.setTextAlignHorizontal(Horizontal.LEFT)
                .setTextAlignVertical(Vertical.CENTER);
        networkStatusLabel.getStyle().overflowVisible(false);
        addChild(networkStatusLabel);

        nameEditor = new MEPatternBufferNameEditorElement(INSET, HEADER_TOP, headerWidth, machine);
        addChild(nameEditor);
    }

    @Override
    public void screenTick() {
        networkStatusLabel.setVisible(!nameEditor.isEditing());
        super.screenTick();
    }

    private static Component networkStatus(MEPatternBufferPartMachine machine) {
        return Component.translatable(machine.isOnline() ?
                "gtpm.gui.me_network.online" : "gtpm.gui.me_network.offline");
    }
}
