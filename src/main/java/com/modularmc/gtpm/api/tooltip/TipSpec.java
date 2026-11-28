package com.modularmc.gtpm.api.tooltip;

import com.modularmc.gtpm.api.machine.MetaMachine;
import com.modularmc.gtpm.utils.GTUtil;

import com.modularmc.mmclutils.utils.CollectionUtils;
import com.modularmc.registrate.AbstractRegistrate;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.TranslationKey;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** A reusable description of ordered tooltip lines, including lines evaluated for the hovered item or machine. */
@NullMarked
public final class TipSpec {

    public static final TipSpec EMPTY = new TipSpec(List.of());
    private static final Component EXPAND = new TipLine(Component.translatable("gtpm.tooltip.hold_shift"), TipRole.EXPAND);

    private final List<BiConsumer<Context, Output>> entries;

    private TipSpec(List<BiConsumer<Context, Output>> entries) {
        this.entries = entries;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static TipSpec of(Component... lines) {
        return builder().lines(TipRole.PLAIN, lines).build();
    }

    public static TipSpec localized(AbstractRegistrate<?> owner, String name, BiConsumer<Builder, Text> define) {
        Builder builder = builder();
        define.accept(builder, new Text(owner, name));
        return builder.build();
    }

    public void append(ItemStack stack, List<Component> lines) {
        append(new Context(stack, null, GTUtil.isShiftDown()), lines);
    }

    public void append(Context context, List<Component> lines) {
        if (entries.isEmpty()) return;
        Output output = new Output(lines);
        appendEntries(context, output);
        if (output.collapsed && !lines.contains(EXPAND)) lines.add(EXPAND);
    }

    private void appendEntries(Context context, Output output) {
        for (var entry : entries) entry.accept(context, output);
    }

    /** The stack is available for both item hover and a placed machine's information panel. */
    public record Context(ItemStack stack, @Nullable MetaMachine machine, boolean expanded) {}

    /** Assigns keys in declaration order and registers bilingual text with the owning Registrate instance. */
    public static final class Text {

        private final AbstractRegistrate<?> owner;
        private final String prefix;
        private int index;

        private Text(AbstractRegistrate<?> owner, String name) {
            this.owner = owner;
            this.prefix = owner.getModid() + ".tooltip." + name + '.';
        }

        public MutableComponent line(String english, String chinese, Object... arguments) {
            return template(english, chinese).component(arguments);
        }

        public Template template(String english, String chinese) {
            String key = prefix + index++ + '.' + english.hashCode();
            owner.addLocalization(new TranslationKey(owner.getModid(), key),
                    declaration -> declaration.source(english).translation(MinecraftLocale.ZH_CN, chinese));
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
            TipLine line = new TipLine(text, role);
            entries.add((context, output) -> output.lines.add(line));
            return this;
        }

        public Builder lines(TipRole role, Component... lines) {
            for (Component line : lines) line(role, line);
            return this;
        }

        public Builder dynamicLine(TipRole role, Function<Context, @Nullable Component> text) {
            entries.add((context, output) -> {
                Component line = text.apply(context);
                if (line != null) output.lines.add(new TipLine(line, role));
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
            return line(TipRole.HEADING, heading).include(body);
        }

        public Builder details(TipSpec body) {
            if (body != EMPTY) {
                entries.add((context, output) -> {
                    if (context.expanded()) body.appendEntries(context, output);
                    else output.collapsed = true;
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
    }
}
