package com.mrcrayfish.guns.client;

/**
 * Defaults of the original client config (plus the common values the client reads).
 * shortcut: fixed values, replace with a real config when Config is ported.
 */
public final class ClientSettings
{
    public static final double impactSoundDistance = 32.0;
    public static final boolean playSoundWhenHeadshot = true;
    public static final String headshotSound = "minecraft:entity.player.attack.knockback";
    public static final boolean playSoundWhenCritical = true;
    public static final String criticalSound = "minecraft:entity.player.attack.crit";
    public static final boolean oldAnimations = false;
    public static final String crosshair = "default";
    public static final boolean cooldownIndicator = true;
    public static final boolean weaponSway = true;
    public static final double swaySensitivity = 0.3;
    public static final SwayType swayType = SwayType.DRAG;
    public static final boolean cameraRollEffect = true;
    public static final double cameraRollAngle = 1.5;
    public static final boolean restrictCameraRollToWeapons = true;
    public static final boolean sprintAnimation = true;
    public static final double bobbingIntensity = 1.0;
    public static final int bulletHoleLifeMin = 150;
    public static final int bulletHoleLifeMax = 200;
    public static final double bulletHoleFadeThreshold = 0.98;
    public static final boolean enableBlood = false;
    public static final double impactParticleDistance = 32.0;
    public static final double aimDownSightSensitivity = 0.75;
    public static final boolean flipControls = false;
    public static final int alphaOverlay = 255;
    public static final int alphaFadeThreshold = 40;
    public static final double soundPercentage = 0.05;
    public static final int soundFadeThreshold = 90;
    public static final double ringVolume = 1.0;
    public static final double gunShotMaxDistance = 100;
    public static final double reloadMaxDistance = 24;
    public static final boolean enableCameraRecoil = true;

    private ClientSettings() {}
}
