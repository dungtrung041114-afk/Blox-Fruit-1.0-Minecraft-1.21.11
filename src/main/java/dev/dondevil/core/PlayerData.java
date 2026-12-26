package dev.dondevil.core;
import java.util.*;
/** Immutable player state. Pure Java so the rules can be tested without Minecraft. */
public record PlayerData(String fruit, int energy, Map<String, Integer> masteryXp, Map<String, Long> cooldownUntil) {
    public static final int MAX_ENERGY = 100, MAX_MASTERY = 600;
    public static final PlayerData EMPTY = new PlayerData("", MAX_ENERGY, Map.of(), Map.of());
    public enum Result { OK, NO_FRUIT, BAD_SLOT, LOCKED, COOLDOWN, NO_ENERGY }
    private static final int[] UNLOCK = {1, 25, 50, 100, 150};

    public PlayerData withFruit(String id) { return new PlayerData(id, energy, masteryXp, cooldownUntil); }
    public PlayerData withEnergy(int e) { return new PlayerData(fruit, Math.max(0, Math.min(MAX_ENERGY, e)), masteryXp, cooldownUntil); }
    public static int xpForLevel(int level) { return (level - 1) * (level + 18); }
    public int mastery() {
        int xp = masteryXp.getOrDefault(fruit, 0), level = 1;
        while (level < MAX_MASTERY && xp >= xpForLevel(level + 1)) level++;
        return level;
    }
    public PlayerData withMastery(int level) {
        if (fruit.isEmpty()) return this;
        var map = new HashMap<>(masteryXp);
        map.put(fruit, xpForLevel(Math.max(1, Math.min(MAX_MASTERY, level))));
        return new PlayerData(fruit, energy, Map.copyOf(map), cooldownUntil);
    }
    public PlayerData gainXp(int amount) {
        if (fruit.isEmpty() || amount <= 0) return this;
        var map = new HashMap<>(masteryXp);
        map.put(fruit, Math.min(xpForLevel(MAX_MASTERY), map.getOrDefault(fruit, 0) + amount));
        return new PlayerData(fruit, energy, Map.copyOf(map), cooldownUntil);
    }
    public Result check(int slot, int cost, long now) {
        if (fruit.isEmpty()) return Result.NO_FRUIT;
        if (slot < 0 || slot >= UNLOCK.length) return Result.BAD_SLOT;
        if (mastery() < UNLOCK[slot]) return Result.LOCKED;
        if (cooldownUntil.getOrDefault(fruit + ":" + slot, 0L) > now) return Result.COOLDOWN;
        return energy < cost ? Result.NO_ENERGY : Result.OK;
    }
    /** Call only after check() returned OK. */
    public PlayerData spend(int slot, int cost, long readyAt) {
        var map = new HashMap<>(cooldownUntil);
        map.put(fruit + ":" + slot, readyAt);
        return new PlayerData(fruit, energy - cost, masteryXp, Map.copyOf(map));
    }
}
