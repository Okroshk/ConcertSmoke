package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.SmokeMachineTile;
import fun.cookieworld.concertsmoke.SmokeMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;

public final class SmokeEmitter {
    private static final int MAX_PARTICLES = 1500;
    private static final double MAX_DISTANCE_SQR = 80 * 80;
    private static final List<SmokeParticle> ALIVE = new ArrayList<>();
    private static ClientWorld lastLevel;
    private static IAnimatedSprite sprites;

    static IParticleFactory<BasicParticleType> createFactory(IAnimatedSprite set) {
        sprites = set;
        return (type, level, x, y, z, vx, vy, vz) ->
                new SmokeParticle(level, set, SmokeMode.CLOUD, x, y, z, vx, vy, vz, 0xFFFFFF);
    }

    static void cleanUp() {
        ClientWorld level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            ALIVE.clear();
            lastLevel = level;
        } else {
            ALIVE.removeIf(particle -> !particle.isAlive());
        }
    }

    static void tick(SmokeMachineTile machine) {
        if (!machine.running() || !(machine.getLevel() instanceof ClientWorld) || sprites == null) {
            return;
        }
        ClientWorld level = (ClientWorld) machine.getLevel();
        Minecraft minecraft = Minecraft.getInstance();
        BlockPos pos = machine.getBlockPos();
        double cx = pos.getX() + 0.5;
        double cy = pos.getY();
        double cz = pos.getZ() + 0.5;
        Vector3d camera = minecraft.gameRenderer.getMainCamera().getPosition();
        if (camera.distanceToSqr(cx, cy, cz) > MAX_DISTANCE_SQR) {
            return;
        }

        String setting = minecraft.options.particles.name();
        double quality = setting.equals("MINIMAL") ? 0.25 : setting.equals("DECREASED") ? 0.55 : 1.0;
        double budget = MathHelper.clamp(2.0 * (1.0 - (double) ALIVE.size() / MAX_PARTICLES), 0.0, 1.0);
        double amount = machine.density() / 100.0 * quality * budget;

        Random random = level.random;
        SmokeMode mode = machine.mode();
        double rate;
        if (mode == SmokeMode.FLOOR_FOG) {
            rate = 4.0;
        } else if (mode == SmokeMode.CANNON) {
            // Bursts follow the world clock, so all cannons fire at the same moment.
            rate = level.getGameTime() % 40 < 15 ? 10.0 : 0.0;
        } else {
            rate = 1.5;
        }
        double expected = rate * amount;
        int count = (int) expected + (random.nextDouble() < expected - (int) expected ? 1 : 0);

        for (int i = 0; i < count && ALIVE.size() < MAX_PARTICLES; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            SmokeParticle particle;
            if (mode == SmokeMode.FLOOR_FOG) {
                double speed = 0.05 + random.nextDouble() * 0.12;
                particle = new SmokeParticle(level, sprites, mode, cx + cos * 0.85, cy + 0.4, cz + sin * 0.85,
                        cos * speed, 0, sin * speed, machine.color());
            } else if (mode == SmokeMode.CANNON) {
                particle = new SmokeParticle(level, sprites, mode, cx + cos * 0.15, cy + 1.2, cz + sin * 0.15,
                        cos * random.nextDouble() * 0.04, 0.45 + random.nextDouble() * 0.35,
                        sin * random.nextDouble() * 0.04, machine.color());
            } else {
                double radius = Math.sqrt(random.nextDouble()) * 6.0;
                particle = new SmokeParticle(level, sprites, mode,
                        cx + cos * radius, cy + 1.2 + random.nextDouble() * 3.0, cz + sin * radius,
                        cos * 0.012, random.nextDouble() * 0.008, sin * 0.012, machine.color());
            }
            ALIVE.add(particle);
            minecraft.particleEngine.add(particle);
        }
    }
}
