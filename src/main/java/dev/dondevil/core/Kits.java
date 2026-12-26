package dev.dondevil.core;
import java.util.*;
/** Skill data for fruits built from shared components. Flame and spike have their own code. */
public final class Kits {
    public record Move(char shape, double range, float damage, String effect) {}
    public record Kit(String particle, String passive, List<Move> moves) {}
    public static final Map<String, Kit> ALL = new HashMap<>();
    private static void add(String row) {
        var p = row.split("\\|");
        var moves = new ArrayList<Move>();
        for (int i = 3; i < p.length; i++) {
            var m = p[i].split(",");
            moves.add(new Move(m[0].charAt(0), Double.parseDouble(m[1]), Float.parseFloat(m[2]), m[3]));
        }
        ALL.put(p[0], new Kit(p[1], p[2], List.copyOf(moves)));
    }
    static {
        add("rocket|FIREWORK|slowfall|B,20,6,knock|C,7,6,knock|V,24,5,fire|M,30,16,launch|D,2.2,4,-");
        add("spin|GUST|slowfall|C,4,6,knock|C,10,4,knock|S,4,3,knock|Z,4,4,levit|F,1.4,0,-");
        add("blade|SWEEP_ATTACK|resist|C,4,8,-|B,18,8,-|N,4,8,-|M,24,18,-|D,2.0,8,-");
        add("spring|POOF|jump|B,8,7,knock|D,2.0,7,knock|K,12,5,launch|N,7,12,launch|L,1.4,0,-");
        add("bomb|EXPLOSION|resist|A,20,7,knock|Z,3,8,launch|B,16,9,knock|N,8,16,knock|L,1.2,6,knock");
        add("diamond|END_ROD|resist|C,3,9,knock|V,16,5,-|U,10,0,resist|A,20,16,launch|D,1.8,8,knock");
        add("rubber|ITEM_SLIME|jump|B,12,6,knock|C,5,10,-|U,6,0,resist|M,16,17,knock|P,24,0,-");
        add("ghost|SOUL|speed|B,20,6,weak|V,16,5,glow|U,8,0,invis|V,24,9,wither|F,1.2,0,-");
        add("quake|CRIT|strength|C,5,9,knock|N,6,8,launch|C,12,10,stun|N,12,18,launch|L,1.3,8,knock");
        add("love|HEART|regen|B,18,5,weak|C,8,3,slow|Z,4,2,weak|H,8,10,-|F,1.3,0,-");
        add("creation|HAPPY_VILLAGER|resist|C,4,8,-|U,8,0,resist|Z,3,5,glow|S,6,5,knock|L,1.5,0,-");
        add("spider|WHITE_ASH|jump|B,20,4,slow|A,16,3,stun|Z,4,4,slow|C,10,15,slow|P,32,0,-");
        add("sound|NOTE|speed|B,24,6,knock|A,20,8,weak|U,10,0,strength|N,12,14,stun|D,2.0,3,-");
        add("portal|REVERSE_PORTAL|speed|A,24,6,-|T,24,0,-|K,16,6,levit|Z,5,4,slow|T,40,0,-");
        add("pain|SONIC_BOOM|resist|B,14,7,knock|C,5,5,knock|U,6,0,resist|N,9,18,knock|D,1.9,3,knock");
        add("gravity|PORTAL|slowfall|A,24,7,slow|Z,5,2,slow|A,16,6,levit|M,36,20,stun|F,1.0,0,-");
        add("shadow|SQUID_INK|speed|B,20,7,blind|V,14,6,wither|Z,4,4,blind|S,6,5,wither|T,16,0,-");
        add("venom|SNEEZE|resist|B,18,4,poison|Z,3,3,poison|A,20,5,poison|S,7,5,poison|D,1.8,3,poison");
        add("spirit|SCULK_SOUL|regen|V,18,6,-|H,8,6,-|N,6,9,weak|V,24,12,wither|F,1.3,0,-");
        add("magnet|ENCHANTED_HIT|strength|V,18,5,-|P,20,0,-|U,10,0,resist|A,20,17,pull|P,36,0,-");
        add("control|REVERSE_PORTAL|resist|S,7,2,glow|A,12,4,levit|K,12,6,stun|V,16,14,slow|T,14,0,-");
        add("smoke|LARGE_SMOKE|speed|B,16,6,blind|Z,5,1,blind|A,20,7,levit|S,9,4,blind|F,1.2,0,-");
        add("ice|SNOWFLAKE|resist|B,22,6,freeze|C,7,6,freeze|A,20,9,freeze|Z,8,4,freeze|D,1.8,3,freeze");
        add("sand|ASH|speed|C,8,5,blind|Z,3,2,stun|A,18,7,levit|S,10,4,blind|F,1.2,0,-");
        add("dark|SQUID_INK|resist|B,16,8,wither|P,18,0,-|K,8,7,stun|Z,6,5,pull|T,18,0,-");
        add("light|END_ROD|speed|B,40,7,glow|C,4,9,-|V,30,6,glow|M,32,18,blind|T,32,0,-");
        add("magma|LAVA|fireres|B,16,8,fire|Z,3,5,fire|A,20,11,fire|M,28,22,fire|D,1.6,6,fire");
        add("lightning|ELECTRIC_SPARK|speed|B,28,7,stun|K,14,6,stun|M,28,13,stun|Z,8,6,stun|T,28,0,-");
        add("blizzard|ITEM_SNOWBALL|resist|C,10,4,freeze|A,18,5,levit|S,5,2,freeze|Z,10,5,freeze|F,1.4,0,-");
        add("dough|POOF|resist|B,14,8,knock|B,16,4,stun|C,7,11,-|V,14,15,knock|D,1.6,6,knock");
        add("gas|SNEEZE|speed|C,9,5,weak|Z,4,3,weak|A,18,10,knock|S,8,5,poison|F,1.3,0,-");
        add("eagle|CLOUD|slowfall|C,3,8,-|V,20,5,-|C,10,4,knock|U,15,0,speed|F,1.8,0,-");
        add("buddha|TOTEM_OF_UNDYING|strength|C,6,9,knock|N,7,8,knock|U,8,0,resist|U,20,0,strength|D,1.6,8,knock");
        add("phoenix|SOUL_FIRE_FLAME|regen|B,22,6,fire|H,8,12,-|S,4,3,fire|H,12,20,-|F,1.6,0,-");
        add("mammoth|POOF|resist|C,4,9,knock|N,7,9,stun|D,2.2,10,launch|U,20,0,strength|D,1.6,7,knock");
        add("trex|CRIT|strength|C,4,9,-|B,5,13,wither|N,9,7,weak|U,20,0,strength|L,1.3,11,knock");
        add("tiger|SWEEP_ATTACK|speed|C,4,7,-|S,3,4,-|D,1.7,9,launch|U,20,0,strength|U,10,0,speed");
        add("yeti|SNOWFLAKE|resist|C,4,8,freeze|M,20,11,freeze|N,7,8,slow|U,20,0,resist|L,1.4,9,freeze");
        add("kitsune|SOUL_FIRE_FLAME|speed|B,22,6,fire|D,2.0,8,fire|V,20,7,fire|U,20,0,speed|D,2.6,3,fire");
        add("dragon|FLAME|fireres|C,12,9,fire|C,5,11,knock|N,10,9,stun|U,20,0,strength|F,2.0,0,-");
    }
}
