package dev.nexus.client;

import dev.nexus.client.admin.AdminTools;
import dev.nexus.client.gui.ClickGui;
import dev.nexus.client.module.ModuleRegistry;
import dev.nexus.client.module.SettingsManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import dev.nexus.client.module.impl.HudModule;
import dev.nexus.client.module.impl.SpeedModule;
import dev.nexus.client.module.impl.FlightModule;
import dev.nexus.client.module.impl.LongJumpModule;
import dev.nexus.client.module.impl.AirJumpModule;
import dev.nexus.client.module.impl.DolphinModule;
import dev.nexus.client.module.impl.NoFallModule;
import dev.nexus.client.module.impl.HighJumpModule;
import dev.nexus.client.module.impl.SprintModule;
import dev.nexus.client.module.impl.EdgeJumpModule;
import dev.nexus.client.module.impl.ParkourModule;
import dev.nexus.client.module.impl.FastFallModule;
import dev.nexus.client.module.impl.SwimSpeedModule;
import dev.nexus.client.module.impl.ReverseStepModule;
import dev.nexus.client.module.impl.BunnyHopModule;
import dev.nexus.client.module.impl.StrafeModule;
import dev.nexus.client.module.impl.AutoJumpModule;
import dev.nexus.client.module.impl.CreativeFlightModule;
import dev.nexus.client.module.impl.StepModule;
import dev.nexus.client.module.impl.ElytraBoostModule;
import dev.nexus.client.module.impl.WaterWalkModule;
import dev.nexus.client.module.impl.SpiderModule;
import dev.nexus.client.module.impl.WallClimbModule;
import dev.nexus.client.module.impl.AntiKnockbackModule;
import dev.nexus.client.module.impl.ShieldBreakerModule;
import dev.nexus.client.module.impl.BoatFlyModule;
import dev.nexus.client.module.impl.EntityFlyModule;
import dev.nexus.client.module.impl.NoSlowModule;
import dev.nexus.client.module.impl.FullbrightModule;
import dev.nexus.client.module.impl.ZoomModule;
import dev.nexus.client.module.impl.NoViewBobbingModule;
import dev.nexus.client.module.impl.FovLockModule;
import dev.nexus.client.module.impl.CoordinatesHudModule;
import dev.nexus.client.module.impl.FpsCounterModule;
import dev.nexus.client.module.impl.HealthHudModule;
import dev.nexus.client.module.impl.SpeedHudModule;
import dev.nexus.client.module.impl.ArmorHudModule;
import dev.nexus.client.module.impl.ItemDurabilityHudModule;
import dev.nexus.client.module.impl.PotionEffectsHudModule;
import dev.nexus.client.module.impl.AttackCooldownHudModule;
import dev.nexus.client.module.impl.HeldItemsHudModule;
import dev.nexus.client.module.impl.WorldInfoHudModule;
import dev.nexus.client.module.impl.ChunkCoordinatesHudModule;
import dev.nexus.client.module.impl.EntityEspModule;
import dev.nexus.client.module.impl.TracersModule;
import dev.nexus.client.module.impl.VelocityHudModule;
import dev.nexus.client.module.impl.RotationHudModule;
import dev.nexus.client.module.impl.TargetHudModule;
import dev.nexus.client.module.impl.TotemCounterHudModule;
import dev.nexus.client.module.impl.CombatStatusHudModule;
import dev.nexus.client.module.impl.DirectionHudModule;
import dev.nexus.client.module.impl.WorldClockHudModule;
import dev.nexus.client.module.impl.BiomeHudModule;
import dev.nexus.client.module.impl.LightLevelHudModule;
import dev.nexus.client.module.impl.PortalCoordinatesHudModule;
import dev.nexus.client.module.impl.FoodHudModule;
import dev.nexus.client.module.impl.BlockTargetHudModule;
import dev.nexus.client.module.impl.ArmorWarningHudModule;
import dev.nexus.client.module.impl.ExperienceHudModule;
import dev.nexus.client.module.impl.ReachHudModule;
import dev.nexus.client.module.impl.DayCounterHudModule;
import dev.nexus.client.module.impl.LowDurabilityHudModule;
import dev.nexus.client.module.impl.SessionTimerHudModule;
import dev.nexus.client.module.impl.RealClockHudModule;
import dev.nexus.client.module.impl.ItemCooldownHudModule;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NexusClient implements ClientModInitializer {
    public static final String MOD_ID = "nexus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ModuleRegistry modules;

    @Override
    public void onInitializeClient() {
        modules = new ModuleRegistry();
        modules.register(new HudModule());
        modules.register(new CombatStatusHudModule());
        modules.register(new DirectionHudModule());
        modules.register(new WorldClockHudModule());
        modules.register(new BiomeHudModule());
        modules.register(new LightLevelHudModule());
        modules.register(new PortalCoordinatesHudModule());
        modules.register(new FoodHudModule());
        modules.register(new BlockTargetHudModule());
        modules.register(new ArmorWarningHudModule());
        modules.register(new ExperienceHudModule());
        modules.register(new ReachHudModule());
        modules.register(new DayCounterHudModule());
        modules.register(new LowDurabilityHudModule());
        modules.register(new SessionTimerHudModule());
        modules.register(new RealClockHudModule());
        modules.register(new ItemCooldownHudModule());
        modules.register(new FullbrightModule());
        modules.register(new ZoomModule());
        modules.register(new NoViewBobbingModule());
        modules.register(new FovLockModule());
        modules.register(new CoordinatesHudModule());
        modules.register(new FpsCounterModule());
        modules.register(new HealthHudModule());
        modules.register(new SpeedHudModule());
        modules.register(new ArmorHudModule());
        modules.register(new ItemDurabilityHudModule());
        modules.register(new PotionEffectsHudModule());
        modules.register(new AttackCooldownHudModule());
        modules.register(new HeldItemsHudModule());
        modules.register(new WorldInfoHudModule());
        modules.register(new ChunkCoordinatesHudModule());
        modules.register(new EntityEspModule());
        modules.register(new TracersModule());
        modules.register(new VelocityHudModule());
        modules.register(new RotationHudModule());
        modules.register(new TargetHudModule());
        modules.register(new TotemCounterHudModule());
        modules.register(new SprintModule());
        modules.register(new EdgeJumpModule());
        modules.register(new ParkourModule());
        modules.register(new FastFallModule());
        modules.register(new SwimSpeedModule());
        modules.register(new ReverseStepModule());
        modules.register(new BunnyHopModule());
        modules.register(new StrafeModule());
        modules.register(new AutoJumpModule());
        modules.register(new CreativeFlightModule());
        modules.register(new StepModule());
        modules.register(new ElytraBoostModule());
        modules.register(new WaterWalkModule());
        modules.register(new SpiderModule());
        modules.register(new WallClimbModule());
        modules.register(new AntiKnockbackModule());
        modules.register(new ShieldBreakerModule());
        modules.register(new BoatFlyModule());
        modules.register(new EntityFlyModule());
        modules.register(new NoSlowModule());
        modules.register(new SpeedModule());
        modules.register(new FlightModule());
        modules.register(new LongJumpModule());
        modules.register(new AirJumpModule());
        modules.register(new DolphinModule());
        modules.register(new NoFallModule());
        modules.register(new HighJumpModule());
        SettingsManager.load(modules);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> SettingsManager.save(modules));
        AdminTools.initialize();
        ClickGui.initialize();

        LOGGER.info("NEXUS {} initialized ({} modules registered).",
                "0.5.7", modules.all().size());
    }

    public static ModuleRegistry modules() {
        if (modules == null) {
            throw new IllegalStateException("NEXUS has not initialized yet.");
        }
        return modules;
    }
}
