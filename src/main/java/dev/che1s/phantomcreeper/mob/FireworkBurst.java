package dev.che1s.phantomcreeper.mob;

import dev.che1s.phantomcreeper.config.PluginSettings;
import dev.che1s.phantomcreeper.scheduler.PlatformScheduler;
import dev.che1s.phantomcreeper.util.ExplosionMath;
import org.bukkit.*;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.*;

/** Render a shell of sparks. No rocket, world explosion, fire or block interaction. */
final class FireworkBurst {
    private FireworkBurst() {}

    static void detonate(World world, Location center, Creeper source, PluginSettings.Explosion settings) {
        final int sparks = 32;
        for (int i = 0; i < sparks; i++) {
            double y = 1.0 - 2.0 * (i + 0.5) / sparks;
            double ring = Math.sqrt(1.0 - y * y);
            double angle = i * 2.399963229728653;
            world.spawnParticle(Particle.FIREWORK, center, 0,
                    ring * Math.cos(angle), y, ring * Math.sin(angle), 0.28);
        }
        world.playSound(center, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0f, 1.0f);
        if (settings.damage() <= 0) return;
        var damage = DamageSource.builder(DamageType.EXPLOSION)
                .withDirectEntity(source).withCausingEntity(source).withDamageLocation(center).build();
        for (LivingEntity target : world.getNearbyLivingEntities(center, settings.radius())) {
            if (!PlatformScheduler.owns(target) || target instanceof ArmorStand || target == source
                    || target instanceof Player p && (p.getGameMode() == GameMode.CREATIVE
                    || p.getGameMode() == GameMode.SPECTATOR)) continue;
            double amount = ExplosionMath.damageAtDistance(settings.damage(), settings.radius(),
                    settings.damageFalloff(), target.getLocation().distance(center));
            if (amount > 0) target.damage(amount, damage);
        }
    }
}
