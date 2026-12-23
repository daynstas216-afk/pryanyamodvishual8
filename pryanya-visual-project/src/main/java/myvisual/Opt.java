package myvisual;

import static myvisual.Module.*;

public class Opt {
    public final Module owner;
    public final String name;
    public final String[] names;
    public final float min, max;
    public float val;

    Opt(Module owner, String name, float min, float max, float val, String... names) {
        this.owner = owner; this.name = name; this.min = min; this.max = max; this.val = val; this.names = names;
    }

    public static final Opt ESP_STYLE = new Opt(ESP, "Вид", 0, 4, 3, "Кольцо", "Орбиты", "Ромб", "Маркер", "Призраки"),
            ESP_SIZE = new Opt(ESP, "Размер", 0.5f, 2, 1),
            WING_STYLE = new Opt(WINGS, "Вид", 0, 2, 0, "Ангел", "Демон", "Бабочка"),
            WING_SIZE = new Opt(WINGS, "Размер", 0.5f, 1.8f, 1),
            CIRCLE_SIZE = new Opt(CIRCLE, "Размер", 0.5f, 2, 1),
            HX = new Opt(HAND, "Вбок", -0.5f, 0.5f, 0),
            HY = new Opt(HAND, "Высота", -0.5f, 0.5f, 0),
            HZ = new Opt(HAND, "Дальность", -0.5f, 0.5f, 0),
            HS = new Opt(HAND, "Размер", 0.4f, 1.6f, 1),
            SWING_STYLE = new Opt(SWING, "Вид", 0, 2, 0, "Вращение", "Рубящий", "Толчок");

    public static final Opt[] ALL = {ESP_STYLE, ESP_SIZE, WING_STYLE, WING_SIZE, CIRCLE_SIZE, HX, HY, HZ, HS, SWING_STYLE};
}
