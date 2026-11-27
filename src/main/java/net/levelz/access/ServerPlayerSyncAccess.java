package net.levelz.access;

public interface ServerPlayerSyncAccess {

    void addLevelExperience(int experience);

    void levelUp(int levels, boolean deductExperience);

}
