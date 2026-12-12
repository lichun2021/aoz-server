package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.configs.ViewPackagePaymentItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.CycleGroupActivityConfMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ExchangeActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.LotteryActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.TurntableActivityMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarItem;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewDelete extends MessageBase {
    @MessageField(name = "buil")
    public List<Long> buildings;

    @MessageField(name = "trps")
    public List<Long> troops;

    @MessageField(name = "r_trps")
    public List<Long> rallyTroops;

    @MessageField(name = "tasks")
    public List<Integer> tasks;

    @MessageField(name = "mails")
    public List<Long> mails;

    @MessageField(name = "abs")
    public List<Long> allianceBattles;

    @MessageField(name = "items")
    public List<Long> items;
    
    @MessageField(name = "valley_items")
    public List<ViewValleyWarItem> valleyItems;
    
    @MessageField(name = "tk_items")
    public List<ViewTkWarItem> tkItems;

    @MessageField(name = "grp_acts")
    public List<Integer> groupActConfs;

    @MessageField(name = "wat")
    public List<Long> watcher;

    @MessageField(name = "cityb")
    public List<Long> cityBuffs;

    @MessageField(name = "materials")
    public List<Long> materials;

    @MessageField(name = "equips")
    public List<Long> equips;

    @MessageField(name = "a_r")
    public List<Long> allianceRelations;

    @MessageField(name = "pack_p")
    public List<Integer> pacakgePaymentConfs;

    @MessageField(name = "tags")
    public List<Long> tags;

    @MessageField(name = "topics")
    public List<Long> topics;

    @MessageField(name = "topics_c")
    public List<Long> topicComments;

    @MessageField(name = "king_info")
    public Integer kingInfo;

    @MessageField(name = "act_ex")
    public List<Long> actExhibition;

    @MessageField(name = "act_exch")
    public List<Long> actExchange;

    @MessageField(name = "act_lott")
    public List<Long> actLottery;

    @MessageField(name = "act_turn")
    public List<Long> actTurntable;

    @MessageField(name = "wars")
    public List<Long> crossWars;
    
    @MessageField(name = "pet_skill")
    public List<Long> petSkills;

    @MessageField(name = "badges_items")
    public List<Long> badgeItems;

    @MessageField(name = "heros")
    public List<Long> heros;
    
    @MessageField(name = "hero_skills")
    public List<Integer> heroSkills;
    
    @MessageField(name = "diamonds")
    public List<Long> diamonds;
    
    @MessageField(name = "deco")
    public List<ViewDecorateItem> decorateItems;


    List get(Class clazz) {
        if (clazz == ViewBuilding.class) {
            if (buildings == null)
                buildings = Lists.newArrayList();
            return buildings;
        } else if (clazz == ViewTroop.class) {
            if (troops == null)
                troops = Lists.newArrayList();
            return troops;
        } else if (clazz == ViewTask.class) {
            if (tasks == null)
                tasks = Lists.newArrayList();
            return tasks;
        } else if (clazz == ViewMail.class) {
            if (mails == null)
                mails = Lists.newArrayList();
            return mails;
        } else if (clazz == ViewAllianceBattleTroop.class) {
            if (allianceBattles == null)
                allianceBattles = Lists.newArrayList();
            return allianceBattles;
        } else if (clazz == ViewItem.class) {
            if (items == null)
                items = Lists.newArrayList();
            return items;
        }else if (clazz == ViewValleyWarItem.class) {
            if (valleyItems == null)
            	valleyItems = Lists.newArrayList();
            return valleyItems;
        }else if (clazz == ViewTkWarItem.class) {
            if (tkItems == null)
            	tkItems = Lists.newArrayList();
            return tkItems;
        } else if (clazz == CycleGroupActivityConfMessage.class) {
            if (groupActConfs == null)
                groupActConfs = Lists.newArrayList();
            return groupActConfs;
        } else if (clazz == ViewCityBuff.class) {
            if (cityBuffs == null)
                cityBuffs = Lists.newArrayList();
            return cityBuffs;
        } else if (clazz == ViewRallyTroop.class) {
            if (rallyTroops == null)
                rallyTroops = Lists.newArrayList();
            return rallyTroops;
        } else if (clazz == ViewWatcher.class) {
            if (watcher == null)
                watcher = Lists.newArrayList();
            return watcher;
        } else if (clazz == ViewMaterial.class) {
            if (materials == null)
                materials = Lists.newArrayList();
            return materials;
        } else if (clazz == ViewEquip.class) {
            if (equips == null)
                equips = Lists.newArrayList();
            return equips;
        } else if (clazz == ViewPackagePaymentItem.class) {
            if (pacakgePaymentConfs == null)
                pacakgePaymentConfs = Lists.newArrayList();
            return pacakgePaymentConfs;
        } else if (clazz == ViewUserTag.class) {
            if (tags == null)
                tags = Lists.newArrayList();
            return tags;
        } else if (clazz == ViewTopicComment.class) {
            if (topicComments == null)
                topicComments = Lists.newArrayList();
            return topicComments;
        } else if (clazz == ViewTopic.class) {
            if (this.topics == null)
                this.topics = Lists.newArrayList();
            return topics;
        } else if (clazz == ActivityExhibitionItem.class) {
            if (this.actExhibition == null) {
                this.actExhibition = Lists.newArrayList();
            }
            return actExhibition;
        } else if (clazz == ExchangeActivityMessage.class) {
            if (actExchange == null) {
                actExchange = Lists.newArrayList();
            }
            return actExchange;
        } else if (clazz == LotteryActivityMessage.class) {
            if (actLottery == null) {
                actLottery = Lists.newArrayList();
            }
            return actLottery;
        } else if (clazz == TurntableActivityMessage.class) {
            if (actTurntable == null) {
                actTurntable = Lists.newArrayList();
            }
            return actTurntable;
        } else if (clazz == ViewCrossWarDeclareSimple.class) {
            if (crossWars == null) {
                crossWars = Lists.newArrayList();
            }
            return crossWars;
        }else if (clazz == ViewPetSkill.class) {
            if (petSkills == null) {
                petSkills = Lists.newArrayList();
            }
            return petSkills;
        } else if (clazz == ViewBadgeItem.class) {
            if (badgeItems == null) {
                badgeItems = Lists.newArrayList();
            }
            return badgeItems;
        } else if (clazz == ViewHero.class) {
            if (heros == null) {
                heros = Lists.newArrayList();
            }
            return heros;
        } else if(clazz == ViewHeroSkill.class){
            if (heroSkills == null) {
                heroSkills = Lists.newArrayList();
            }
            return heroSkills;
        }else if(clazz == ViewDiamond.class){
            if (diamonds == null) {
                diamonds = Lists.newArrayList();
            }
            return diamonds;
        } else if (clazz == ViewDecorateItem.class) {
            if (decorateItems == null) {
                decorateItems = Lists.newArrayList();
            }
            return decorateItems;
        } else {
            return null;
        }
    }

    public void add(Class viewClass, Object uniqueKey) {
        get(viewClass).add(uniqueKey);
    }

    public boolean contains(Class viewClass, Object uniqueKey) {
        List list = get(viewClass);
        if (list == null) {
            return false;
        }
        for (int i = 0; i < list.size(); i++) {
            Object key = (Object) list.get(i);
            if (uniqueKey.equals(key)) {
                return true;
            }
        }
        return false;
    }

    public void remove(Class viewClass, Object uniqueKey) {
        List list = get(viewClass);
        for (int i = 0; i < list.size(); i++) {
            Object key = (Object) list.get(i);
            if (key.equals(uniqueKey)) {
                list.remove(uniqueKey);
                break;
            }
        }
    }

}
