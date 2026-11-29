package com.modularmc.gtpm.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.properties.Property;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GTStringUtils {

    /**
     * Returns a string with the result of the provided expression.
     * This function is intended for use with user input.
     * For example:
     * <ul>
     * <li>{@code {"12", "+", "34"}} -> {@code "46"}</li>
     * <li>{@code {"sqrt", "16"}} -> {@code "4"}</li>
     * <li>{@code {"round", "4.5"}} -> {@code "5"}</li>
     * <li>{@code {"literally any string"}} -> {@code "literally any string"}</li>
     * <li>{@code {"~", "0"}} -> {@code "-1"} // signed bitwise inversion</li>
     * </ul>
     * Currently the operations are: {@code {"+", "-", "*", "/", "%", ">>", "<<", "~", "round", "ceil", "floor",
     * "sqrt"}}
     *
     * @param args the arguments, including operands and operation to calculate
     * @return the result of the calculation, {@code "Invalid number!"} or {@code "Invalid expression!"}
     */
    @NotNull
    public static String calc(@NotNull List<String> args) {
        // yes I know this is terrible code, but I want to be able to do math in placeholders
        // not going to do anything crazy like including lua or python here
        if (args.size() == 3) {
            try {
                long a = Long.parseLong(args.get(0));
                long b = Long.parseLong(args.get(2));
                return switch (args.get(1)) {
                    case "+" -> String.valueOf(a + b);
                    case "-" -> String.valueOf(a - b);
                    case "*" -> String.valueOf(a * b);
                    case "/" -> String.valueOf(a / b);
                    case "%" -> String.valueOf(a % b);
                    case "<<" -> String.valueOf(a << b);
                    case ">>" -> String.valueOf(a >> b);
                    default -> "No such operation: '%s'".formatted(args.get(1));
                };
            } catch (NumberFormatException e) {
                try {
                    double a = Double.parseDouble(args.get(0));
                    double b = Double.parseDouble(args.get(2));
                    return switch (args.get(1)) {
                        case "/" -> String.valueOf(a / b);
                        case "+" -> String.valueOf(a + b);
                        case "-" -> String.valueOf(a - b);
                        case "*" -> String.valueOf(a * b);
                        default -> "Invalid number: '%s' or operation '%s'".formatted(e.getMessage(), args.get(1));
                    };
                } catch (NumberFormatException ex) {
                    return "Invalid number '%s'!".formatted(ex.getMessage());
                }
            }
        } else if (args.size() == 2) {
            try {
                long a = Long.parseLong(args.get(1));
                return switch (args.get(0)) {
                    case "~" -> String.valueOf(~a);
                    case "sqrt" -> String.valueOf(Math.sqrt(a));
                    default -> "No such operation: '%s'".formatted(args.get(0));
                };
            } catch (NumberFormatException e) {
                try {
                    double a = Double.parseDouble(args.get(1));
                    return switch (args.get(0)) {
                        case "round" -> String.valueOf(Math.round(a));
                        case "ceil" -> String.valueOf(Math.ceil(a));
                        case "floor" -> String.valueOf(Math.floor(a));
                        case "sqrt" -> String.valueOf(Math.sqrt(a));
                        default -> "Invalid number '%s' or operation '%s'!".formatted(e.getMessage(), args.get(0));
                    };
                } catch (NumberFormatException e2) {
                    return "Invalid number '%s'!".formatted(e2.getMessage());
                }
            }
        } else if (args.size() == 1) return args.get(0);
        return "Invalid expression!";
    }

    public static String replace(String s, String regex, List<String> replacements) {
        List<String> out = new ArrayList<>();
        out.add(s);
        replacements.forEach(replacement -> out.set(0, out.get(0).replaceFirst(regex, replacement)));
        return out.get(0);
    }

    public static Component toComponent(ListTag arr) {
        return toComponent(List.of(arr.toArray(new String[0])));
    }

    public static Component toComponent(List<String> arr) {
        MutableComponent component = Component.literal("[");
        if (arr.size() <= 5) {
            for (int i = 0; i < arr.size(); i++) {
                component.append(Component.literal('"' + arr.get(i) + '"').withStyle(ChatFormatting.DARK_AQUA));
                if (i != arr.size() - 1) component.append(", ");
            }
        } else {
            for (int i = 0; i < 2; i++) {
                component.append(Component.literal('"' + arr.get(i) + '"').withStyle(ChatFormatting.DARK_AQUA));
                component.append(", ");
            }
            component.append("..., ");
            for (int i = arr.size() - 2; i < arr.size(); i++) {
                component.append(Component.literal('"' + arr.get(i) + '"').withStyle(ChatFormatting.DARK_AQUA));
                if (i != arr.size() - 1) component.append(", ");
            }
        }
        component.append("]");
        return component;
    }

    public static Component toCompactedComponent(List<String> list) {
        MutableComponent component = Component.literal("[");
        if (list.size() <= 5) {
            for (int i = 0; i < list.size(); i++) {
                component.append(Component.literal('"' + list.get(i) + '"').withStyle(ChatFormatting.DARK_AQUA));
                if (i != list.size() - 1) {
                    component.append(ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR);
                }
            }
        } else {
            for (int i = 0; i < 2; i++) {
                component.append(Component.literal('"' + list.get(i) + '"').withStyle(ChatFormatting.DARK_AQUA));
                component.append(ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR);
            }
            component.append(CommonComponents.ELLIPSIS).append(ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR);
            for (int i = list.size() - 2; i < list.size(); i++) {
                component.append(Component.literal('"' + list.get(i) + '"').withStyle(ChatFormatting.DARK_AQUA));
                if (i != list.size() - 1) {
                    component.append(ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR);
                }
            }
        }
        component.append("]");
        return component;
    }

    public static String getPropertyValueString(Map.Entry<Property<?>, Comparable<?>> entry) {
        Property<?> property = entry.getKey();
        Comparable<?> value = entry.getValue();

        String valueString = Util.getPropertyName(property, value);
        if (Boolean.TRUE.equals(value)) {
            valueString = ChatFormatting.GREEN + valueString;
        } else if (Boolean.FALSE.equals(value)) {
            valueString = ChatFormatting.RED + valueString;
        }

        return property.getName() + ": " + valueString;
    }
}
