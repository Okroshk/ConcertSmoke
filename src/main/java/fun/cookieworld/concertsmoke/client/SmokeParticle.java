package fun.cookieworld.concertsmoke.client;

import fun.cookieworld.concertsmoke.SmokeMode;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** One soft puff of smoke. Movement depends on the machine mode. */
public class SmokeParticle extends TextureSheetParticle {
    private final SmokeMode mode;
    private final float startSize;
    private final float endSize;
    private final float peakAlpha;
    private final float spin;
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
    private boolean supported = false;

    SmokeParticle(ClientLevel level, SpriteSet sprites, SmokeMode mode,
                  double x, double y, double z, double vx, double vy, double vz, int color) {
        super(level, x, y, z);
        this.mode = mode;
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.hasPhysics = false; // collisions are handled below, vanilla ones would freeze the fog on the floor
        pickSprite(sprites);

        float shade = 0.92F + random.nextFloat() * 0.08F;
        setColor((color >> 16 & 255) / 255F * shade, (color >> 8 & 255) / 255F * shade, (color & 255) / 255F * shade);

        switch (mode) {
            case FLOOR_FOG -> {
                lifetime = 120 + random.nextInt(60);
                startSize = 0.45F;
                endSize = 1.15F + random.nextFloat() * 0.35F;
                peakAlpha = 0.55F;
            }
            case CANNON -> {
                lifetime = 35 + random.nextInt(25);
                startSize = 0.25F;
                endSize = 1.2F + random.nextFloat() * 0.5F;
                peakAlpha = 0.75F;
            }
            default -> {
                lifetime = 140 + random.nextInt(80);
                startSize = 1.0F;
                endSize = 2.2F + random.nextFloat() * 0.8F;
                peakAlpha = 0.38F;
            }
        }
        quadSize = startSize;
        alpha = 0F;
        roll = random.nextFloat() * Mth.TWO_PI;
        oRoll = roll;
        spin = (random.nextFloat() - 0.5F) * 0.02F;
        setSize(0.2F, 0.2F);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        oRoll = roll;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        float progress = (float) age / lifetime;
        roll += spin;
        quadSize = Mth.lerp(Mth.sqrt(progress), startSize, endSize);
        alpha = peakAlpha * Math.min(1F, progress / 0.12F) * Math.min(1F, (1F - progress) / 0.35F);

        if (mode == SmokeMode.FLOOR_FOG) {
            if (age % 3 == 1) {
                supported = isSolid(x, y - 0.4, z);
            }
            yd = supported ? 0 : Math.max(yd - 0.004, -0.08);
            xd = xd * 0.97 + (random.nextDouble() - 0.5) * 0.003;
            zd = zd * 0.97 + (random.nextDouble() - 0.5) * 0.003;
        } else if (mode == SmokeMode.CANNON) {
            yd = yd * 0.93 + 0.002;
            xd = xd * 0.95 + (random.nextDouble() - 0.5) * 0.008;
            zd = zd * 0.95 + (random.nextDouble() - 0.5) * 0.008;
        } else {
            xd = xd * 0.985 + (random.nextDouble() - 0.5) * 0.002;
            yd = yd * 0.97;
            zd = zd * 0.985 + (random.nextDouble() - 0.5) * 0.002;
        }

        // Smoke slides along walls and ceilings instead of passing through them.
        if (isSolid(x + xd, y, z)) xd = 0;
        if (isSolid(x, y, z + zd)) zd = 0;
        if (yd > 0 && isSolid(x, y + yd, z)) yd = 0;
        setPos(x + xd, y + yd, z + zd);
    }

    private boolean isSolid(double px, double py, double pz) {
        probe.set(Mth.floor(px), Mth.floor(py), Mth.floor(pz));
        return !level.getBlockState(probe).getCollisionShape(level, probe).isEmpty();
    }

    @Override
    protected int getLightColor(float partialTick) {
        int light = super.getLightColor(partialTick);
        // A minimum brightness keeps stage smoke visible at night.
        return LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
