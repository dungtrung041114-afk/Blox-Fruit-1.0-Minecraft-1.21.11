package dev.dondevil.core;
import java.util.*;
public final class Fruits {
    public enum Type { NATURAL, ELEMENTAL, BEAST }
    public enum Rarity { COMMON, UNCOMMON, RARE, LEGENDARY, MYTHICAL }
    public record Fruit(String id, Type type, Rarity rarity) {}
    public static final List<Fruit> ALL = List.of(
        new Fruit("rocket", Type.NATURAL, Rarity.COMMON),
        new Fruit("spin", Type.NATURAL, Rarity.COMMON),
        new Fruit("blade", Type.NATURAL, Rarity.COMMON),
        new Fruit("spring", Type.NATURAL, Rarity.COMMON),
        new Fruit("bomb", Type.NATURAL, Rarity.COMMON),
        new Fruit("spike", Type.NATURAL, Rarity.COMMON),
        new Fruit("diamond", Type.NATURAL, Rarity.UNCOMMON),
        new Fruit("rubber", Type.NATURAL, Rarity.RARE),
        new Fruit("ghost", Type.NATURAL, Rarity.RARE),
        new Fruit("quake", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("love", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("creation", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("spider", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("sound", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("portal", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("pain", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("gravity", Type.NATURAL, Rarity.MYTHICAL),
        new Fruit("shadow", Type.NATURAL, Rarity.MYTHICAL),
        new Fruit("venom", Type.NATURAL, Rarity.MYTHICAL),
        new Fruit("spirit", Type.NATURAL, Rarity.MYTHICAL),
        new Fruit("magnet", Type.NATURAL, Rarity.LEGENDARY),
        new Fruit("control", Type.NATURAL, Rarity.MYTHICAL),
        new Fruit("smoke", Type.ELEMENTAL, Rarity.COMMON),
        new Fruit("flame", Type.ELEMENTAL, Rarity.UNCOMMON),
        new Fruit("ice", Type.ELEMENTAL, Rarity.UNCOMMON),
        new Fruit("sand", Type.ELEMENTAL, Rarity.UNCOMMON),
        new Fruit("dark", Type.ELEMENTAL, Rarity.UNCOMMON),
        new Fruit("light", Type.ELEMENTAL, Rarity.RARE),
        new Fruit("magma", Type.ELEMENTAL, Rarity.RARE),
        new Fruit("lightning", Type.ELEMENTAL, Rarity.LEGENDARY),
        new Fruit("blizzard", Type.ELEMENTAL, Rarity.LEGENDARY),
        new Fruit("dough", Type.ELEMENTAL, Rarity.MYTHICAL),
        new Fruit("gas", Type.ELEMENTAL, Rarity.MYTHICAL),
        new Fruit("eagle", Type.BEAST, Rarity.UNCOMMON),
        new Fruit("buddha", Type.BEAST, Rarity.RARE),
        new Fruit("phoenix", Type.BEAST, Rarity.RARE),
        new Fruit("mammoth", Type.BEAST, Rarity.LEGENDARY),
        new Fruit("trex", Type.BEAST, Rarity.MYTHICAL),
        new Fruit("tiger", Type.BEAST, Rarity.MYTHICAL),
        new Fruit("yeti", Type.BEAST, Rarity.MYTHICAL),
        new Fruit("kitsune", Type.BEAST, Rarity.MYTHICAL),
        new Fruit("dragon", Type.BEAST, Rarity.MYTHICAL));
    public static Optional<Fruit> byId(String id) { return ALL.stream().filter(f -> f.id().equals(id)).findFirst(); }
}
