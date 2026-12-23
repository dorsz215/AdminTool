package com.dorsz.admintool;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A saved admin action: a display name and a command template.
 * The template may contain placeholders:
 * <ul>
 *   <li>{@code [argument:name]} and {@code [arg:name]} — required arguments</li>
 *   <li>{@code [optarg:name]} — optional argument, omitted when left empty</li>
 * </ul>
 * Plain words and numbers in the template (e.g. the {@code 1} in
 * {@code give [arg:gracz] [arg:item] 1 [optarg:json]}) stay unchanged.
 * Placeholders are filled in the order they appear in the template.
 */
public class AdminAction {
    private static final Pattern PLACEHOLDER_PATTERN =
            Pattern.compile("\\[(argument|arg|optarg):([^\\]]+)\\]");

    /** One placeholder in a template: its name and whether it is optional. */
    public record Argument(String name, boolean optional) {
    }

    public String name;
    public String template;

    // Needed for Gson.
    public AdminAction() {
    }

    public AdminAction(String name, String template) {
        this.name = name;
        this.template = template;
    }

    /** All placeholders in the template, in order of appearance. */
    public static List<Argument> arguments(String template) {
        List<Argument> args = new ArrayList<>();
        if (template == null) {
            return args;
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        while (matcher.find()) {
            args.add(new Argument(matcher.group(2).trim(), "optarg".equals(matcher.group(1))));
        }
        return args;
    }

    public List<Argument> arguments() {
        return arguments(template);
    }

    /** Names of all placeholders, in order of appearance. */
    public static List<String> argumentNames(String template) {
        List<String> names = new ArrayList<>();
        for (Argument arg : arguments(template)) {
            names.add(arg.name());
        }
        return names;
    }

    public List<String> argumentNames() {
        return argumentNames(template);
    }

    /**
     * Builds the final command by replacing each placeholder, in order,
     * with the given values. Values are inserted as typed (a value may
     * itself contain spaces, e.g. a ban reason). Empty optional arguments
     * are omitted, and any extra whitespace left behind is collapsed,
     * so e.g. {@code give [arg:gracz] [arg:item] 1 [optarg:json]} with an
     * empty json becomes {@code give <gracz> <item> 1}.
     */
    public String buildCommand(List<String> values) {
        if (template == null) {
            return "";
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuilder result = new StringBuilder();
        int index = 0;
        while (matcher.find()) {
            boolean optional = "optarg".equals(matcher.group(1));
            String replacement = index < values.size() ? values.get(index) : "";
            if (replacement == null) {
                replacement = "";
            }
            if (optional && replacement.isBlank()) {
                replacement = "";
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
            index++;
        }
        matcher.appendTail(result);
        // Collapse whitespace left by omitted optional arguments.
        return result.toString().trim().replaceAll("\\s+", " ");
    }
}
