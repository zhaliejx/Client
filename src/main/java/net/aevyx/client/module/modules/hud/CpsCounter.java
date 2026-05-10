package net.aevyx.client.module.modules.hud;

import net.aevyx.client.AevyxClient;
import net.aevyx.client.event.Events;
import net.aevyx.client.module.Category;
import net.aevyx.client.module.Module;
import net.aevyx.client.module.setting.Setting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * CPS Counter — displays left and/or right click-per-second rate.
 * Uses a rolling 1-second window for accuracy.
 */
public class CpsCounter extends Module {

    public final Setting<Boolean> showLeft;
    public final Setting<Boolean> showRight;

    private final Deque<Long> leftClicks  = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();

    public int hudX = 5;
    public int hudY = 17;

    public CpsCounter() {
        super("CPS Counter", "Displays clicks per second for L/R mouse.", Category.HUD);

        showLeft  = addSetting(Setting.ofBool("Left CPS",  "Show left click CPS.",  true));
        showRight = addSetting(Setting.ofBool("Right CPS", "Show right click CPS.", true));

        setEnabled(true);
    }

    @Override
    public void onEnable() {
        AevyxClient.getInstance().getEventBus()
                .subscribe(Events.MouseClickEvent.class, this::onMouseClick);
    }

    @Override
    public void onDisable() {
        AevyxClient.getInstance().getEventBus()
                .unsubscribeAll(Events.MouseClickEvent.class);
    }

    private void onMouseClick(Events.MouseClickEvent e) {
        if (e.action != GLFW.GLFW_PRESS) return;
        long now = System.currentTimeMillis();
        if (e.button == GLFW.GLFW_MOUSE_BUTTON_LEFT)  leftClicks.addLast(now);
        if (e.button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) rightClicks.addLast(now);
    }

    @Override
    public void onTick() {
        // Prune clicks older than 1 second
        long cutoff = System.currentTimeMillis() - 1000L;
        pruneQueue(leftClicks,  cutoff);
        pruneQueue(rightClicks, cutoff);
    }

    private void pruneQueue(Deque<Long> q, long cutoff) {
        Iterator<Long> it = q.iterator();
        while (it.hasNext()) {
            if (it.next() < cutoff) it.remove(); else break;
        }
    }

    public int getLeftCps()  { return leftClicks.size();  }
    public int getRightCps() { return rightClicks.size(); }

    public String getDisplayText() {
        StringBuilder sb = new StringBuilder();
        if (showLeft.getValue())  sb.append("L: ").append(getLeftCps());
        if (showLeft.getValue() && showRight.getValue()) sb.append("  ");
        if (showRight.getValue()) sb.append("R: ").append(getRightCps());
        sb.append(" CPS");
        return sb.toString();
    }
}
