package com.mrcrayfish.guns.client.network;

import com.mrcrayfish.guns.common.NetworkGunManager;
import com.mrcrayfish.guns.network.message.*;

/**
 * Bridge between the messages and the client source set. Must stay free of net.minecraft.client
 * imports; the client entrypoint installs the real handler.
 */
public class ClientPlayHandler
{
    public interface Handler
    {
        void handleMessageGunSound(S2CMessageGunSound message);

        void handleMessageBlood(S2CMessageBlood message);

        void handleMessageBulletTrail(S2CMessageBulletTrail message);

        void handleExplosionStunGrenade(S2CMessageStunGrenade message);

        void handleProjectileHitBlock(S2CMessageProjectileHitBlock message);

        void handleProjectileHitEntity(S2CMessageProjectileHitEntity message);

        void handleRemoveProjectile(S2CMessageRemoveProjectile message);

        void handleUpdateGuns(S2CMessageUpdateGuns message);
    }

    private static Handler handler;

    public static void setHandler(Handler handler)
    {
        ClientPlayHandler.handler = handler;
    }

    public static void handleMessageGunSound(S2CMessageGunSound message)
    {
        handler.handleMessageGunSound(message);
    }

    public static void handleMessageBlood(S2CMessageBlood message)
    {
        handler.handleMessageBlood(message);
    }

    public static void handleMessageBulletTrail(S2CMessageBulletTrail message)
    {
        handler.handleMessageBulletTrail(message);
    }

    public static void handleExplosionStunGrenade(S2CMessageStunGrenade message)
    {
        handler.handleExplosionStunGrenade(message);
    }

    public static void handleProjectileHitBlock(S2CMessageProjectileHitBlock message)
    {
        handler.handleProjectileHitBlock(message);
    }

    public static void handleProjectileHitEntity(S2CMessageProjectileHitEntity message)
    {
        handler.handleProjectileHitEntity(message);
    }

    public static void handleRemoveProjectile(S2CMessageRemoveProjectile message)
    {
        handler.handleRemoveProjectile(message);
    }

    public static void handleUpdateGuns(S2CMessageUpdateGuns message)
    {
        NetworkGunManager.updateRegisteredGuns(message);
        handler.handleUpdateGuns(message);
    }
}
