package com.modularmc.gtpm.integration.ae2.gui.element;

import com.modularmc.gtpm.api.gui.UITemplate;
import com.modularmc.gtpm.api.gui.element.GTLabelElement;
import com.modularmc.gtpm.api.gui.factory.MachineUIHolder;
import com.modularmc.gtpm.integration.ae2.machine.MEPatternBufferPartMachine;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.TextWrap;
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
    private static final int GRID_TOP = 14;
    private static final int EDITOR_X = WIDTH - INSET - MEPatternBufferNameEditorElement.WIDTH;

    @Getter
    private final List<AEPatternViewSlotElement> patternSlots;
    @Getter
    private final GTLabelElement networkStatusLabel;
    @Getter
    private final MEPatternBufferNameEditorElement nameEditor;

    /**
     * Builds the 9x3 pattern grid and displays the machine's synchronized network status.
     */
    public MEPatternBufferPageElement(MEPatternBufferPartMachine machine, Level level, MachineUIHolder holder) {
        UITemplate.setBounds(this, 0, 0, WIDTH, HEIGHT);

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

        nameEditor = new MEPatternBufferNameEditorElement(EDITOR_X, 2, machine);
        networkStatusLabel = new GTLabelElement(INSET, 2, statusWidth(), 10, networkStatus(machine)) {

            private boolean online = machine.isOnline();
            private boolean editing;

            @Override
            public void screenTick() {
                if (editing != nameEditor.isEditing()) {
                    editing = nameEditor.isEditing();
                    getLayout().width(statusWidth());
                }
                if (online != machine.isOnline()) {
                    online = machine.isOnline();
                    setValue(networkStatus(machine));
                    getStyle().tooltips(getValue());
                }
                super.screenTick();
            }
        };
        networkStatusLabel.setId("me_network_status");
        networkStatusLabel.setTextAlignHorizontal(Horizontal.LEFT)
                .setTextWrap(TextWrap.HIDE)
                .setTextAlignVertical(Vertical.CENTER);
        networkStatusLabel.getStyle().overflowVisible(false).tooltips(networkStatus(machine));
        addChildren(networkStatusLabel, nameEditor);
    }

    private int statusWidth() {
        int reserved = nameEditor.isEditing() ? MEPatternBufferNameEditorElement.WIDTH :
                MEPatternBufferNameEditorElement.BUTTON_SIZE;
        return WIDTH - 2 * INSET - reserved - 2;
    }

    private static Component networkStatus(MEPatternBufferPartMachine machine) {
        return Component.translatable(machine.isOnline() ?
                "gtpm.gui.me_network.online" : "gtpm.gui.me_network.offline");
    }
}
