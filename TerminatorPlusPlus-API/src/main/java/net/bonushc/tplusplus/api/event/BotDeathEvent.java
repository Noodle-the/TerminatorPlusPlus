package net.bonushc.tplusplus.api.event;

import org.bukkit.event.entity.EntityDeathEvent;

import net.bonushc.tplusplus.api.Terminator;

public class BotDeathEvent extends EntityDeathEvent {

    private final Terminator bot;

    public BotDeathEvent(EntityDeathEvent event, Terminator bot) {
        super(event.getEntity(), event.getDamageSource(), event.getDrops(), event.getDroppedExp());
        this.bot = bot;
    }

    public Terminator getBot() {
        return bot;
    }
}
