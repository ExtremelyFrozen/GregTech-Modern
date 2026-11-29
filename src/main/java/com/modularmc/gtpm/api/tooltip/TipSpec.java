package com.modularmc.gtpm.api.tooltip;

import com.modularmc.gtpm.GTPM;
import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.api.registry.registrate.GTRegistrate;
import com.modularmc.gtpm.api.registry.registrate.provider.GTLanguageProvider;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.CollectionUtils;
import com.modularmc.registrate.localization.LocalizationDeclaration;
import com.modularmc.registrate.providers.core.ProviderType;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.Arrays;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/** A reusable description of ordered tooltip lines, including lines evaluated for the hovered item or machine. */
@NullMarked
public final class TipSpec {

    public static final TipSpec EMPTY = new TipSpec(ObjectList.of());
    private static final Component EXPAND = new TipLine(Component.translatable("gtpm.tooltip.hold_shift"),
            TipRole.EXPAND);

    private final ObjectList<BiConsumer<Context, Output>> entries;

    private TipSpec(ObjectList<BiConsumer<Context, Output>> entries) {
        this.entries = entries;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static TipSpec of(Component... lines) {
        return builder().lines(TipRole.PLAIN, lines).build();
    }

    /** Reads numbered tooltip lines declared by resources, optionally falling back to the unnumbered key. */
    public static ObjectList<Component> resourceLines(String key, boolean fallbackToSingle) {
        var language = Language.getInstance();
        String prefix = key + '.';
        String line = prefix + '0';
        if (!language.has(line)) {
            return fallbackToSingle ? ObjectList.of(Component.translatable(key)) : ObjectList.of();
        }
        var lines = new ObjectArrayList<Component>();
        int index = 0;
        do {
            lines.add(Component.translatable(line));
            line = prefix + ++index;
        } while (language.has(line));
        return lines;
    }

    public static TipSpec localized(GTRegistrate owner, String name, BiConsumer<Builder, Text> define) {
        Builder builder = builder();
        define.accept(builder, new Text(owner, name));
        return builder.build();
    }

    /** Declares a standalone line shared by tooltip factories that supply different arguments. */
    public static Template localizedText(GTRegistrate owner, String name,
                                         Consumer<LocalizationDeclaration.Builder> configure) {
        return new Text(owner, name).template(configure);
    }

    public void append(ItemStack stack, List<Component> lines) {
        append(new Context(stack, null, GTUtil.isShiftDown()), lines);
    }

    public void append(Context context, List<Component> lines) {
        if (entries.isEmpty()) return;
        int firstLine = lines.size();
        Output output = new Output(lines);
        appendEntries(context, output);
        if (lines.size() > firstLine + 1) {
            // Leave rows already present in the caller's tooltip in place, including the item name.
            Arrays.mergeSort(firstLine, lines.size(),
                    (left, right) -> Integer.compare(slot(lines.get(left)).ordinal(), slot(lines.get(right)).ordinal()),
                    (left, right) -> {
                        Component line = lines.get(left);
                        lines.set(left, lines.get(right));
                        lines.set(right, line);
                    });
        }
        if (output.collapsed && !lines.contains(EXPAND)) lines.add(EXPAND);
    }

    private static TipSlot slot(Component line) {
        return line instanceof TipLine tip ? tip.slot() : TipSlot.FEATURES;
    }

    private void appendEntries(Context context, Output output) {
        for (var entry : entries) entry.accept(context, output);
    }

    /** The stack is available for both item hover and a placed machine's information panel. */
    public record Context(ItemStack stack, @Nullable MetaMachine machine, boolean expanded) {}

    /** Assigns keys in declaration order and registers bilingual text with the owning Registrate instance. */
    public static final class Text {

        private final GTRegistrate owner;
        private final String prefix;
        private int index;

        private Text(GTRegistrate owner, String name) {
            this.owner = owner;
            this.prefix = owner.getModid() + ".tooltip." + name + '.';
        }

        public MutableComponent line(Consumer<LocalizationDeclaration.Builder> configure, Object... arguments) {
            return template(configure).component(arguments);
        }

        public Template template(Consumer<LocalizationDeclaration.Builder> configure) {
            var builder = new LocalizationDeclaration.Builder();
            configure.accept(builder);
            var declaration = builder.build();
            String key = prefix + index++ + '.' + declaration.source().hashCode();
            if (GTPM.isDataGen()) {
                owner.addDataGenerator(ProviderType.LANG,
                        provider -> GTLanguageProvider.addLocalization(provider, owner, key, declaration));
            }
            return new Template(key);
        }
    }

    /** A translated line whose arguments are supplied when the hovered value is known. */
    public record Template(String key) {

        public MutableComponent component(Object... arguments) {
            return Component.translatable(key, arguments);
        }
    }

    public static final class Builder {

        private final ObjectArrayList<BiConsumer<Context, Output>> entries = new ObjectArrayList<>();

        public Builder line(TipRole role, Component text) {
            return line(role.slot(), role, text);
        }

        public Builder line(TipSlot slot, TipRole role, Component text) {
            TipLine line = new TipLine(text, role, null, slot);
            entries.add((context, output) -> output.lines.add(line));
            return this;
        }

        public Builder lines(TipRole role, Component... lines) {
            for (Component line : lines) line(role, line);
            return this;
        }

        public Builder dynamicLine(TipRole role, Function<Context, @Nullable Component> text) {
            return dynamicLine(role.slot(), role, text);
        }

        public Builder dynamicLine(TipSlot slot, TipRole role, Function<Context, @Nullable Component> text) {
            entries.add((context, output) -> {
                Component line = text.apply(context);
                if (line != null) output.lines.add(new TipLine(line, role, null, slot));
            });
            return this;
        }

        public Builder include(TipSpec spec) {
            if (spec != EMPTY) entries.add(spec::appendEntries);
            return this;
        }

        public Builder deferred(Function<Context, TipSpec> spec) {
            entries.add((context, output) -> spec.apply(context).appendEntries(context, output));
            return this;
        }

        public Builder group(Component heading, TipSpec body) {
            entries.add((context, output) -> {
                Output group = new Output(new ObjectArrayList<>());
                body.appendEntries(context, group);
                output.lines.add(new TipLine(heading, TipRole.HEADING));
                output.appendGroup(TipSlot.FEATURES, group);
            });
            return this;
        }

        public Builder details(TipSpec body) {
            if (body != EMPTY) {
                entries.add((context, output) -> {
                    Output group = new Output(new ObjectArrayList<>());
                    if (context.expanded()) {
                        body.appendEntries(context, group);
                        output.appendGroup(TipSlot.DETAILS, group);
                    } else if (!output.collapsed) {
                        body.appendEntries(new Context(context.stack(), context.machine(), true), group);
                        output.collapsed = !group.lines.isEmpty();
                    }
                });
            }
            return this;
        }

        public Builder dynamic(BiConsumer<Context, List<Component>> lines) {
            entries.add((context, output) -> lines.accept(context, output.lines));
            return this;
        }

        public TipSpec build() {
            return entries.isEmpty() ? EMPTY : new TipSpec(CollectionUtils.immutableList(entries));
        }
    }

    private static final class Output {

        private final List<Component> lines;
        private boolean collapsed;

        private Output(List<Component> lines) {
            this.lines = lines;
        }

        private void appendGroup(TipSlot slot, Output group) {
            for (Component line : group.lines) {
                if (line instanceof TipLine tip) {
                    lines.add(tip.slot() == slot ? tip : new TipLine(tip.text(), tip.role(), tip.meter(), slot));
                } else {
                    lines.add(new TipLine(line, TipRole.PLAIN, null, slot));
                }
            }
            collapsed |= group.collapsed;
        }
    }
}
