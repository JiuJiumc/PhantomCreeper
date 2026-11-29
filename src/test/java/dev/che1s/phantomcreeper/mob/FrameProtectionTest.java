package dev.che1s.phantomcreeper.mob;

import dev.che1s.phantomcreeper.config.PluginSettings;
import dev.che1s.phantomcreeper.lang.Language;
import dev.che1s.phantomcreeper.listener.CreatureListener;
import dev.che1s.phantomcreeper.model.ModelAttachment;
import dev.che1s.phantomcreeper.model.PhantomModel;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Creeper;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FrameProtectionTest {
    @Test void checksFrameTypeExplosionSourceAndProtectionSwitch() {
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            when(scheduler.runTaskTimer(any(), any(Runnable.class), anyLong(), anyLong()))
                    .thenAnswer(call -> mock(BukkitTask.class));
            bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            JavaPlugin plugin = mock(JavaPlugin.class);
            org.bukkit.Server server = mock(org.bukkit.Server.class);
            when(plugin.getServer()).thenReturn(server);
            when(server.getPluginManager()).thenReturn(mock(org.bukkit.plugin.PluginManager.class));
            when(plugin.getName()).thenReturn("PhantomCreeper");
            when(plugin.getLogger()).thenReturn(java.util.logging.Logger.getAnonymousLogger());
            var manager = new PhantomCreeperManager(plugin, () -> null, mock(Language.class), mock(PhantomModel.class));
            var listener = new CreatureListener(manager, null, null);
            var source = mock(Creeper.class);
            var id = UUID.randomUUID();
            when(source.getUniqueId()).thenReturn(id);
            var explosion = mock(PluginSettings.Explosion.class);
            when(explosion.protectItemFrames()).thenReturn(true);
            for (var frame : new org.bukkit.entity.ItemFrame[]{mock(org.bukkit.entity.ItemFrame.class), mock(org.bukkit.entity.GlowItemFrame.class)}) {
                var cause = org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.EXPLOSION;
                var event = new org.bukkit.event.hanging.HangingBreakByEntityEvent(frame, source, cause);
                listener.onFrameBreak(event);
                assertFalse(event.isCancelled());
                manager.withExplosionContext(id, explosion, new Location(null,0,0,0), () -> {
                    listener.onFrameBreak(event);
                    assertTrue(event.isCancelled());
                    var other = new org.bukkit.event.hanging.HangingBreakByEntityEvent(frame, mock(Creeper.class), cause);
                    listener.onFrameBreak(other);
                    assertFalse(other.isCancelled());
                    var hit = new org.bukkit.event.hanging.HangingBreakByEntityEvent(frame, source,
                            org.bukkit.event.hanging.HangingBreakEvent.RemoveCause.ENTITY);
                    listener.onFrameBreak(hit);
                    assertFalse(hit.isCancelled());
                    var damage = mock(org.bukkit.event.entity.EntityDamageEvent.class);
                    var ds = mock(org.bukkit.damage.DamageSource.class);
                    when(damage.getDamageSource()).thenReturn(ds);
                    when(ds.getDirectEntity()).thenReturn(source);
                    when(damage.getEntity()).thenReturn(frame);
                    when(damage.getCause()).thenReturn(org.bukkit.event.entity.EntityDamageEvent.DamageCause.ENTITY_EXPLOSION);
                    listener.onExplosionDamage(damage);
                    verify(damage).setCancelled(true);
                });
                assertFalse(manager.protectsFrameFrom(source));
            }
            when(explosion.protectItemFrames()).thenReturn(false);
            manager.withExplosionContext(id, explosion, new Location(null,0,0,0), () -> assertFalse(manager.protectsFrameFrom(source)));
        }
    }
}
