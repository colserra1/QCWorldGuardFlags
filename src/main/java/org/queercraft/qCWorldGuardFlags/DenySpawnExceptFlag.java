package org.queercraft.qCWorldGuardFlags;

import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.FlagContext;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DenySpawnExceptFlag extends Flag<List<String>> {

    public DenySpawnExceptFlag(String name) {
        super(name);
    }

    @Override
    public List<String> parseInput(FlagContext context) {
        String input = context.getUserInput();
        return Arrays.stream(input.split("[, ]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> unmarshal(Object o) {
        if (o instanceof List<?>) {
            return ((List<?>) o).stream()
                    .map(Object::toString)
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());
        }
        return null;
    }

    @Override
    public Object marshal(List<String> values) {
        return String.join(",", values);
    }
}