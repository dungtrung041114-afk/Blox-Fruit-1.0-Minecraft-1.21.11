import dev.dondevil.core.*;
public class CoreTest {
    static int n;
    static void ok(boolean b) { n++; if (!b) throw new AssertionError("check " + n); }
    public static void main(String[] a) {
        ok(Fruits.ALL.size() == 42);
        ok(Fruits.ALL.stream().map(Fruits.Fruit::id).distinct().count() == 42);
        for (var t : new int[][]{{0,22},{1,11},{2,9}}) ok(Fruits.ALL.stream().filter(f -> f.type().ordinal() == t[0]).count() == t[1]);
        var d = PlayerData.EMPTY;
        ok(d.check(0, 10, 0) == PlayerData.Result.NO_FRUIT);
        d = d.withFruit("flame");
        ok(d.mastery() == 1);
        ok(d.check(0, 10, 0) == PlayerData.Result.OK);
        ok(d.check(1, 10, 0) == PlayerData.Result.LOCKED);
        ok(d.check(9, 10, 0) == PlayerData.Result.BAD_SLOT);
        ok(d.check(0, 101, 0) == PlayerData.Result.NO_ENERGY);
        var used = d.spend(0, 30, 100);
        ok(used.energy() == 70);
        ok(used.check(0, 10, 99) == PlayerData.Result.COOLDOWN);
        ok(used.check(0, 10, 100) == PlayerData.Result.OK);
        d = d.withMastery(150);
        ok(d.mastery() == 150 && d.check(4, 10, 0) == PlayerData.Result.OK);
        ok(d.withFruit("ice").mastery() == 1);
        ok(d.withFruit("ice").withFruit("flame").mastery() == 150);
        ok(d.withMastery(9999).mastery() == 600);
        ok(d.withEnergy(500).energy() == 100 && d.withEnergy(-5).energy() == 0);
        ok(PlayerData.EMPTY.withFruit("flame").gainXp(40).mastery() > 1);
        for (var f : new String[]{"flame", "spike"}) for (int i = 0; i < 5; i++) ok(Skills.get(f, i).isPresent());
        ok(Skills.get("unknown", 0).isEmpty() && Skills.get("flame", 5).isEmpty());
        ok(Kits.ALL.size() == 40 && Kits.ALL.values().stream().map(Kits.Kit::moves).distinct().count() == 40);
        for (var f : Fruits.ALL) for (int i = 0; i < 5; i++) ok(Skills.get(f.id(), i).isPresent());
        for (var k : Kits.ALL.values()) {
            ok(k.moves().size() == 5);
            for (var m : k.moves()) ok("BCNAZSDTLFUHKPMV".indexOf(m.shape()) >= 0 && m.range() > 0);
        }
        ok(Looks.ALL.size() == 42 && Fruits.ALL.stream().allMatch(f -> Looks.ALL.containsKey(f.id())));
        ok(Looks.ALL.values().stream().map(l -> l.pattern() + ":" + l.arms()).distinct().count() == 42);
        System.out.println("PASS " + n + " checks");
    }
}
