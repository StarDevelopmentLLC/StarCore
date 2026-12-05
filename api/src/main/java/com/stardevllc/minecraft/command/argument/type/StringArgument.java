package com.stardevllc.minecraft.command.argument.type;

import com.stardevllc.minecraft.command.CommandContext;
import com.stardevllc.minecraft.command.argument.Argument;

import java.util.List;

public record StringArgument(String id, String name, String description, boolean optional, List<String> completions) implements Argument<String> {
    
    public static StringArgument of(String id, String name, String description, boolean optional) {
        return new StringArgument(id, name, description, optional, List.of());
    }
    
    public static StringArgument of(String id, String name, String description) {
        return new StringArgument(id, name, description, false, List.of());
    }
    
    public static StringArgument of(String id, String name) {
        return new StringArgument(id, name, "", false, List.of());
    }
    
    @Override
    public String parse(String str) {
        return str;
    }
    
    @Override
    public Class<String> getValueType() {
        return String.class;
    }
    
    @Override
    public List<String> getCompletions(CommandContext context) {
        return completions;
    }
}