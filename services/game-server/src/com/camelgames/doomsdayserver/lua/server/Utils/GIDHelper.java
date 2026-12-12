package com.camelgames.doomsdayserver.lua.server.Utils;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

public strictfp class GIDHelper {

    public final static int Right24 = 1 << 24;
    public final static int Right16 = 1 << 16;
    public final static int Right8 = 1 << 8;

    public static int GetGIDCategory(int gid) {
        return gid / Right24;
    }

    public static int GetGIDSubCategory(int gid) {
        return (gid / Right16) % Right8;
    }


    public static enum TypeCategory implements GameEnum {
        Building(1),
        Soldier(2),
        Effect(3),
        Property(4),
        Tech(5),
        Skill(6),
        Hero(13),
        Buff(14),;
        static {
            IdEnum.check(TypeCategory.class);
        }

        private final int id;

        private TypeCategory(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SkillType implements GameEnum {
        Pet(0),

        SoldierActive(1),
        SoldierPassive(2),;
        static {
            IdEnum.check(SkillType.class);
        }

        private final int id;

        private SkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }


    public static boolean IsSoldierActiveSkill(int gid) {
        return GetGIDCategory(gid) == TypeCategory.Skill.id && GetGIDSubCategory(gid) == SkillType.SoldierActive.id;
    }

    public static boolean IsSoldierPassiveSkill(int gid) {
        return GIDHelper.GetGIDCategory(gid) == TypeCategory.Skill.id && GIDHelper.GetGIDSubCategory(gid) == SkillType.SoldierPassive.id;
    }

}
