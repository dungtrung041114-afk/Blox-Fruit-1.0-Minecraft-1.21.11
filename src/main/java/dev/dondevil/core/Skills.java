package dev.dondevil.core;
import java.util.*;
public final class Skills {
    public record Spec(int cost, int cooldownTicks) {}
    private static final Map<String, List<Spec>> ALL = Map.of(
        "flame", List.of(new Spec(10, 40), new Spec(20, 100), new Spec(25, 140), new Spec(45, 400), new Spec(10, 60)),
        "spike", List.of(new Spec(10, 40), new Spec(20, 100), new Spec(25, 300), new Spec(45, 400), new Spec(10, 80)));
    public static Optional<Spec> get(String fruit, int slot) {
        var list = ALL.get(Kits.ALL.containsKey(fruit) ? "flame" : fruit);
        return list == null || slot < 0 || slot >= list.size() ? Optional.empty() : Optional.of(list.get(slot));
    }
}
