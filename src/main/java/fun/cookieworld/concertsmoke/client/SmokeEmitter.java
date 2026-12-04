package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.SmokeMachineBlockEntity;
import fun.cookieworld.concertsmoke.SmokeMode;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** Spawns smoke on the client, so running machines cause no per-particle network traffic. */
public final class SmokeEmitter {
    /** Shared limit for all machines together. */
    private static final int MAX_PARTICLES = 1500;
    private static final double MAX_DISTANCE_SQR = 80 * 80;
    private static final List<SmokeParticle> ALIVE = new ArrayList<>();
    private static ClientLevel lastLevel;
    private static SpriteSet sprites;

    private SmokeEmitter() {
    }

    static ParticleProvider<SimpleParticleType> createProvider(SpriteSet set) {
        sprites = set;
        // Used by the /particle command; machines create their particles directly.
        return (type, level, x, y, z, vx, vy, vz) ->
                new SmokeParticle(level, set, SmokeMode.CLOUD, x, y, z, vx, vy, vz, 0xFFFFFF);
    }

    static void cleanUp() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            ALIVE.clear();
            lastLevel = level;
        } else {
            ALIVE.removeIf(particle -> !particle.isAlive());
        }
    }

    static void tick(SmokeMachineBlockEntity machine) {
        if (!machine.running()) {
            machine.emitterAge = 0;
            return;
        }
        if (!(machine.getLevel() instanceof ClientLevel level) || sprites == null) {
            return;
        }
        int age = machine.emitterAge++;
        Minecraft minecraft = Minecraft.getInstance();
        BlockPos pos = machine.getBlockPos();
        if (minecraft.gameRenderer.getMainCamera().getPosition().distanceToSqr(pos.getCenter()) > MAX_DISTANCE_SQR) {
            return;
        }

        double quality = switch (minecraft.options.particles().get().name()) {
            case "MINIMAL" -> 0.25;
            case "DECREASED" -> 0.55;
            default -> 1.0;
        };
        // Thin out smoothly as the shared limit fills up, so every machine keeps getting a share.
        double budget = Mth.clamp(2.0 * (1.0 - (double) ALIVE.size() / MAX_PARTICLES), 0.0, 1.0);
        double amount = machine.density() / 100.0 * quality * budget;

        RandomSource random = level.random;
        SmokeMode mode = machine.mode();
        double rate = switch (mode) {
            case FLOOR_FOG -> 4.0;
            // Cannon fires in bursts: 0.75 s of smoke, 1.25 s pause.
            case CANNON -> age % 40 < 15 ? 10.0 : 0.0;
            case CLOUD -> 1.5;
        };
        double expected = rate * amount;
        int count = (int) expected + (random.nextDouble() < expected - (int) expected ? 1 : 0);

        double cx = pos.getX() + 0.5;
        double cy = pos.getY();
        double cz = pos.getZ() + 0.5;
        for (int i = 0; i < count && ALIVE.size() < MAX_PARTICLES; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            SmokeParticle particle = switch (mode) {
                case FLOOR_FOG -> {
                    double speed = 0.05 + random.nextDouble() * 0.12;
                    yield new SmokeParticle(level, sprites, mode,
                            cx + cos * 0.85, cy + 0.4, cz + sin * 0.85,
                            cos * speed, 0, sin * speed, machine.color());
                }
                case CANNON -> new SmokeParticle(level, sprites, mode,
                        cx + cos * 0.15, cy + 1.2, cz + sin * 0.15,
                        cos * random.nextDouble() * 0.04, 0.45 + random.nextDouble() * 0.35,
                        sin * random.nextDouble() * 0.04, machine.color());
                case CLOUD -> {
                    double radius = Math.sqrt(random.nextDouble()) * 6.0;
                    yield new SmokeParticle(level, sprites, mode,
                            cx + cos * radius, cy + 1.2 + random.nextDouble() * 3.0, cz + sin * radius,
                            cos * 0.012, random.nextDouble() * 0.008, sin * 0.012, machine.color());
                }
            };
            ALIVE.add(particle);
            minecraft.particleEngine.add(particle);
        }
    }
}
